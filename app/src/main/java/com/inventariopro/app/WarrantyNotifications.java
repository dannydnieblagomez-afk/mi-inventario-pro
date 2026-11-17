package com.inventariopro.app;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class WarrantyNotifications {
    static final String CHANNEL_ID = "garantias_vencimiento";

    static void requestExactAlarmAccess(Activity activity) {
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager alarm = (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE);
            if (!alarm.canScheduleExactAlarms()) {
                new AlertDialog.Builder(activity)
                    .setTitle("Avisos de garantía a las 5:00 p. m.")
                    .setMessage("Para recibir los avisos puntualmente a las 5:00 p. m., permite las alarmas exactas en la siguiente pantalla.")
                    .setPositiveButton("Continuar", (d,w) -> {
                        Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + activity.getPackageName()));
                        activity.startActivity(intent);
                    })
                    .setNegativeButton("Ahora no", null)
                    .show();
            }
        }
    }

    static long horaAviso(String fechaVencimiento) throws Exception {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        Date fecha = formato.parse(fechaVencimiento);
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fecha);
        calendario.set(Calendar.HOUR_OF_DAY,17);
        calendario.set(Calendar.MINUTE,0);
        calendario.set(Calendar.SECOND,0);
        calendario.set(Calendar.MILLISECOND,0);
        return calendario.getTimeInMillis();
    }

    static PendingIntent pendingIntent(Context context, long ventaId, String producto, String cliente) {
        Intent intent = new Intent(context, WarrantyAlarmReceiver.class);
        intent.putExtra("venta_id", ventaId);
        intent.putExtra("producto", producto);
        intent.putExtra("cliente", cliente == null ? "" : cliente);
        return PendingIntent.getBroadcast(context, (int)ventaId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void scheduleForSale(Context context, long ventaId, String producto,
                                       String cliente, String vencimiento) {
        try {
            long hora = horaAviso(vencimiento);
            if (hora <= System.currentTimeMillis()) return;
            AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            PendingIntent pending = pendingIntent(context,ventaId,producto,cliente);
            if (Build.VERSION.SDK_INT >= 31 && alarm.canScheduleExactAlarms()) {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,hora,pending);
            } else if (Build.VERSION.SDK_INT >= 23) {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,hora,pending);
            } else {
                alarm.setExact(AlarmManager.RTC_WAKEUP,hora,pending);
            }
        } catch (Exception ignored) {
        }
    }

    public static void cancelForSale(Context context, long ventaId) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pending = pendingIntent(context,ventaId,"","");
        alarm.cancel(pending);
        pending.cancel();
    }

    public static void scheduleAll(Context context) {
        java.io.File archivo = context.getDatabasePath("inventario.db");
        if (!archivo.exists()) return;
        SQLiteDatabase base = null;
        Cursor c = null;
        try {
            base = SQLiteDatabase.openDatabase(archivo.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);
            c = base.rawQuery("SELECT id,producto,cliente,fecha_vencimiento FROM ventas",null);
            while (c.moveToNext()) {
                scheduleForSale(context,c.getLong(0),c.getString(1),c.getString(2),c.getString(3));
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
            if (base != null) base.close();
        }
    }
}
