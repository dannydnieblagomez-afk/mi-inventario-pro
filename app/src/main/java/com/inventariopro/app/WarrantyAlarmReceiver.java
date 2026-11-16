package com.inventariopro.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public class WarrantyAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;

        String producto = intent.getStringExtra("producto");
        String cliente = intent.getStringExtra("cliente");
        long ventaId = intent.getLongExtra("venta_id",0);
        String nombreCliente = (cliente == null || cliente.trim().isEmpty())
            ? "Cliente no especificado" : cliente;

        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                WarrantyNotifications.CHANNEL_ID,"Vencimiento de garantías",
                NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Avisos a las 5:00 p. m. cuando vence una garantía");
            manager.createNotificationChannel(channel);
        }

        Intent abrir = new Intent(context,MainActivity.class);
        abrir.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent accion = PendingIntent.getActivity(context,(int)ventaId,abrir,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String texto = "Producto: " + producto + ". Cliente: " + nombreCliente;
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context,WarrantyNotifications.CHANNEL_ID)
            : new Notification.Builder(context);
        Notification aviso = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Hoy vence una garantía")
            .setContentText(texto)
            .setStyle(new Notification.BigTextStyle().bigText(texto))
            .setContentIntent(accion)
            .setAutoCancel(true)
            .setPriority(Notification.PRIORITY_HIGH)
            .build();
        manager.notify((int)ventaId,aviso);
    }
}
