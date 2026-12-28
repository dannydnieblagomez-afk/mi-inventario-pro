package com.inventariopro.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MainActivity extends Activity {

    LinearLayout principal;
    DBHelper db;
    boolean enInicio = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new DBHelper(this);
        db.getWritableDatabase();
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 901);
        }
        WarrantyNotifications.requestExactAlarmAccess(this);
        WarrantyNotifications.scheduleAll(this);
        mostrarInicio();
    }

    @Override
    public void onBackPressed() {
        if (!enInicio) {
            mostrarInicio();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null) WarrantyNotifications.scheduleAll(this);
    }

    void mostrarInicio() {
        enInicio=true;
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(11,17,32)); // Premium dark BG
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        principal=new LinearLayout(this); principal.setOrientation(1); principal.setPadding(dp(18),dp(16),dp(18),dp(18));
        scroll.addView(principal); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        LinearLayout header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(dp(3),dp(7),dp(3),dp(18));
        ImageView logo=new ImageView(this); logo.setImageResource(android.R.drawable.ic_menu_sort_by_size); logo.setColorFilter(Color.rgb(59,130,246));
        header.addView(logo,new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout brand=new LinearLayout(this); brand.setOrientation(1); brand.setPadding(dp(12),0,0,0);
        TextView title=new TextView(this); title.setText("Mi Finanzas"); title.setTextSize(25); title.setTypeface(null,Typeface.BOLD); title.setTextColor(Color.WHITE); brand.addView(title);
        TextView sub=new TextView(this); sub.setText("Control total de tus finanzas"); sub.setTextSize(12); sub.setTextColor(Color.rgb(148,163,184)); brand.addView(sub);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1f)); principal.addView(header);
        double invUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(stock*costo_usd),0) FROM productos WHERE activo=1");
        double ventasUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='USD'");
        double comprasUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='USD'");
        double ganUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='USD'");
        double invCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(stock*costo_cup),0) FROM productos WHERE activo=1");
        double ventasCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='CUP'");
        double comprasCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='CUP'");
        double ganCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='CUP'");
        LinearLayout balance=new LinearLayout(this); balance.setOrientation(1); balance.setPadding(dp(18),dp(16),dp(18),dp(16));
        balance.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),20,Color.rgb(51,65,85))); balance.setElevation(dp(4));
        TextView bl=new TextView(this); bl.setText("Balance general"); bl.setTextSize(14); bl.setTypeface(null,Typeface.BOLD); bl.setTextColor(Color.rgb(148,163,184)); balance.addView(bl);
        TextView bu=new TextView(this); bu.setText("USD  "+dinero(ganUsd)); bu.setTextSize(26); bu.setTypeface(null,Typeface.BOLD); bu.setTextColor(Color.WHITE); bu.setPadding(0,dp(4),0,0); balance.addView(bu);
        TextView bc=new TextView(this); bc.setText("CUP  "+dinero(ganCup)+"   鈥�   Ganancia acumulada"); bc.setTextSize(12); bc.setTextColor(Color.rgb(16,185,129)); balance.addView(bc);
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2); bp.setMargins(0,0,0,dp(20)); principal.addView(balance,bp);
        TextView section=new TextView(this); section.setText("Tus herramientas"); section.setTextSize(18); section.setTypeface(null,Typeface.BOLD); section.setTextColor(Color.WHITE); section.setPadding(0,0,0,dp(7)); principal.addView(section);
        String[] names={"Inventario","Registrar compra","Historial compras","Registrar venta","Historial ventas","Garant铆as","Rentabilidad","Notas","Respaldos","Fondos de ahorro"};
        int[] icons={android.R.drawable.ic_menu_view,android.R.drawable.ic_menu_add,android.R.drawable.ic_menu_recent_history,android.R.drawable.ic_menu_send,android.R.drawable.ic_menu_agenda,android.R.drawable.ic_menu_info_details,android.R.drawable.ic_menu_sort_by_size,android.R.drawable.ic_menu_edit,android.R.drawable.ic_menu_save,android.R.drawable.ic_menu_myplaces};
        Runnable[] actions={this::mostrarInventario,this::mostrarCompras,this::mostrarHistorialCompras,this::mostrarVentas,this::mostrarHistorialVentas,this::mostrarGarantias,this::mostrarRentabilidad,this::mostrarNotas,this::mostrarExportarRespaldar,this::mostrarAhorros};
        for(int i=0;i<names.length;i+=3){ LinearLayout row=new LinearLayout(this); row.setOrientation(0); for(int j=i;j<Math.min(i+3,names.length);j++) agregarTarjeta(row,names[j],icons[j],actions[j]); while(row.getChildCount()<3) row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(110),1f)); principal.addView(row); }
        LinearLayout stats=new LinearLayout(this); stats.setOrientation(1); stats.setPadding(dp(14),dp(10),dp(14),dp(10)); stats.setBackground(fondoTarjetaTecnologica());
        agregarDatoPanel(stats,"Valor del inventario","USD "+dinero(invUsd)+"   |   CUP "+dinero(invCup));
        agregarDatoPanel(stats,"Ventas registradas","USD "+dinero(ventasUsd)+"   |   CUP "+dinero(ventasCup));
        agregarDatoPanel(stats,"Compras registradas","USD "+dinero(comprasUsd)+"   |   CUP "+dinero(comprasCup));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.setMargins(0,dp(12),0,dp(8)); principal.addView(stats,sp);
        LinearLayout nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(4),dp(8),dp(4),dp(8)); nav.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),17,Color.rgb(51,65,85)));
        String[] navNames={"Inicio","Estad铆sticas","Respaldo","M谩s"}; int[] navIcons={android.R.drawable.ic_menu_view,android.R.drawable.ic_menu_sort_by_size,android.R.drawable.ic_menu_save,android.R.drawable.ic_menu_more};
        for(int i=0;i<4;i++){ final int n=i; LinearLayout item=new LinearLayout(this); item.setGravity(Gravity.CENTER); item.setOrientation(1); ImageView iv=new ImageView(this); iv.setImageResource(navIcons[i]); iv.setColorFilter(i==0?Color.rgb(59,130,246):Color.rgb(148,163,184)); item.addView(iv,new LinearLayout.LayoutParams(dp(22),dp(22))); TextView tx=new TextView(this); tx.setText(navNames[i]); tx.setTextSize(10); tx.setTextColor(i==0?Color.rgb(59,130,246):Color.rgb(148,163,184)); item.addView(tx); item.setOnClickListener(v->{if(n==0)mostrarInicio();else if(n==1)mostrarRentabilidad();else if(n==2)mostrarExportarRespaldar();else new AlertDialog.Builder(this).setItems(new String[]{"Garant铆as","Notas","Fondos de ahorro"},(d,w)->{if(w==0)mostrarGarantias();else if(w==1)mostrarNotas();else mostrarAhorros();}).show();}); nav.addView(item,new LinearLayout.LayoutParams(0,-2,1f)); }
        root.addView(nav,new LinearLayout.LayoutParams(-1,-2)); setContentView(root);
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    android.graphics.drawable.GradientDrawable fondoTarjetaColor(int color,int radio,int borde){ android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radio)); d.setStroke(dp(1),borde); return d; }

    void agregarDatoPanel(LinearLayout panel,String etiqueta,String valor) {
        TextView t=new TextView(this);
        t.setText(etiqueta+"\\n"+valor);
        t.setTextSize(14);
        t.setTextColor(Color.rgb(225,234,248));
        t.setPadding(5,8,5,8);
        t.setBackground(fondoTarjetaTecnologica());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,4,0,4);
        panel.addView(t,p);
    }

    android.graphics.drawable.GradientDrawable fondoHeroAzul() {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(11,17,32),Color.rgb(30,41,59)});
        d.setCornerRadius(dp(22));
        d.setStroke(dp(1),Color.rgb(51,65,85));
        return d;
    }




    android.graphics.drawable.GradientDrawable fondoTarjetaTecnologica() {
        return fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85));
    }

    void agregarTarjeta(LinearLayout contenedor,String texto,int recursoIcono,Runnable accion) {
        LinearLayout tarjeta=new LinearLayout(this); tarjeta.setOrientation(1); tarjeta.setGravity(Gravity.CENTER);
        tarjeta.setPadding(dp(5),dp(10),dp(5),dp(9));
        tarjeta.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),17,Color.rgb(51,65,85)));
        tarjeta.setElevation(dp(3));
        ImageView icono=new ImageView(this); icono.setImageResource(recursoIcono); icono.setColorFilter(Color.rgb(59,130,246));
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(29),dp(29)); ip.setMargins(0,0,0,dp(7)); tarjeta.addView(icono,ip);
        TextView label=new TextView(this); label.setText(texto); label.setTextSize(11); label.setTypeface(null,Typeface.BOLD); label.setTextColor(Color.WHITE); label.setGravity(Gravity.CENTER); tarjeta.addView(label,new LinearLayout.LayoutParams(-1,-2));
        tarjeta.setOnClickListener(v->accion.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(110),1f); p.setMargins(dp(4),dp(5),dp(4),dp(5)); contenedor.addView(tarjeta,p);
    }

    void agregarBoton(String texto, Runnable accion) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextSize(16);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setPadding(20,16,20,16);
        b.setMinHeight(58);
        b.setBackground(fondoAzulGradiente());
        b.setElevation(4);
        b.setOnClickListener(v -> accion.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0,7,0,7);
        principal.addView(b,p);
    }

    android.graphics.drawable.GradientDrawable fondoAzulGradiente() {
        android.graphics.drawable.GradientDrawable fondo=new android.graphics.drawable.GradientDrawable();
        fondo.setColor(Color.rgb(59,130,246)); // Premium blue
        fondo.setCornerRadius(14*getResources().getDisplayMetrics().density);
        return fondo;
    }

    android.graphics.drawable.GradientDrawable fondoRedondeado(int color) {
        android.graphics.drawable.GradientDrawable fondo=new android.graphics.drawable.GradientDrawable();
        fondo.setColor(color);
        fondo.setCornerRadius(14*getResources().getDisplayMetrics().density);
        return fondo;
    }

    // Tema Premium Dark uniforme para todas las pantallas y formularios (alto contraste).
    void aplicarTema(View vista) {
        float densidad=getResources().getDisplayMetrics().density;
        if(vista instanceof ScrollView) vista.setBackgroundColor(Color.rgb(11,17,32));
        if(vista instanceof LinearLayout && vista.getBackground()==null)
            vista.setBackgroundColor(Color.rgb(11,17,32));
        if(vista instanceof Button) {
            Button boton=(Button)vista; boton.setAllCaps(false); boton.setTextSize(14);
            boton.setTypeface(null,Typeface.BOLD); boton.setPadding(dp(18),dp(12),dp(18),dp(12));
            boton.setMinHeight(dp(48));
            String texto=boton.getText()==null?"":boton.getText().toString().toLowerCase(java.util.Locale.ROOT);
            boolean peligro=texto.contains("eliminar")||texto.contains("devoluci贸n")||texto.contains("borrar");
            android.graphics.drawable.GradientDrawable bg=fondoRedondeado(peligro?Color.rgb(239,68,68):Color.rgb(59,130,246));
            bg.setCornerRadius(14*densidad);
            bg.setStroke((int)densidad,peligro?Color.rgb(248,113,113):Color.rgb(96,165,250));
            boton.setBackground(bg); boton.setTextColor(Color.WHITE); boton.setElevation(dp(2));
        } else if(vista instanceof EditText) {
            EditText e=(EditText)vista; e.setTextColor(Color.WHITE); e.setHintTextColor(Color.rgb(148,163,184));
            e.setTextSize(15); e.setPadding(dp(14),dp(13),dp(14),dp(13));
            android.graphics.drawable.GradientDrawable bg=fondoRedondeado(Color.rgb(30,41,59));
            bg.setCornerRadius(dp(12)); bg.setStroke((int)densidad,Color.rgb(51,65,85)); e.setBackground(bg);
        } else if(vista instanceof Spinner) {
            android.graphics.drawable.GradientDrawable bg=fondoRedondeado(Color.rgb(30,41,59));
            bg.setCornerRadius(dp(12)); bg.setStroke((int)densidad,Color.rgb(51,65,85));
            vista.setBackground(bg); vista.setPadding(dp(8),dp(7),dp(8),dp(7));
        } else if(vista instanceof TextView) {
            TextView t=(TextView)vista;
            String contenido=t.getText()==null?"":t.getText().toString();
            t.setTextColor(Color.rgb(226,232,240)); // soft white for good contrast
            if(contenido.equals(contenido.toUpperCase(java.util.Locale.ROOT)) && contenido.length()>3 && contenido.length()<42) {
                t.setTextColor(Color.rgb(96,165,250)); t.setTypeface(null,Typeface.BOLD); t.setLetterSpacing(0.02f);
            }
            if(contenido.contains("\n")) {
                t.setPadding(dp(15),dp(14),dp(15),dp(14));
                t.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85)));
                t.setElevation(dp(1));
            }
        }
        if(vista instanceof android.view.ViewGroup) {
            android.view.ViewGroup g=(android.view.ViewGroup)vista;
            for(int i=0;i<g.getChildCount();i++) aplicarTema(g.getChildAt(i));
        }
    }

    void mostrarCompras() {
        LinearLayout campos=new LinearLayout(this);
        campos.setOrientation(1);
        campos.setPadding(22,16,22,16);

        EditText nombre=campo("Nombre o descripci贸n del producto");
        EditText cantidad=campo("Cantidad comprada");
        EditText compraUsd=campo("Precio unitario de compra en USD");
        EditText compraCup=campo("Precio unitario de compra en CUP");
        EditText ventaUsd=campo("Precio unitario de venta en USD");
        EditText ventaCup=campo("Precio unitario de venta en CUP");

        agregarEtiquetaFormulario(campos,"DATOS DEL PRODUCTO");
        campos.addView(nombre);
        campos.addView(cantidad);
        agregarEtiquetaFormulario(campos,"PRECIOS DE COMPRA");
        campos.addView(compraUsd);
        campos.addView(compraCup);
        agregarEtiquetaFormulario(campos,"PRECIOS DE VENTA");
        campos.addView(ventaUsd);
        campos.addView(ventaCup);

        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("Registrar compra")
            .setView(campos)
            .setPositiveButton("Guardar",null)
            .setNegativeButton("Cancelar",null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(-1).setOnClickListener(v -> {
            String desc=nombre.getText().toString().trim();
            int q;
            double cu,cc,vu,vc;
            if(desc.isEmpty()){nombre.setError("Escribe el nombre o descripci贸n");return;}
            try {
                q=Integer.parseInt(cantidad.getText().toString().trim());
                cu=numero(compraUsd); cc=numero(compraCup);
                vu=numero(ventaUsd); vc=numero(ventaCup);
                boolean usdCompleto=cu>0&&vu>0;
                boolean cupCompleto=cc>0&&vc>0;
                boolean usdVacio=cu==0&&vu==0;
                boolean cupVacio=cc==0&&vc==0;
                if(q<=0 || (!usdCompleto && !cupCompleto)
                    || (!usdCompleto && !usdVacio)
                    || (!cupCompleto && !cupVacio)) throw new Exception();
            } catch(Exception e) {
                Toast.makeText(this,"Introduce una cantidad v谩lida y completa los precios de compra y venta de al menos una moneda. La otra puede quedar en blanco.",Toast.LENGTH_LONG).show();
                return;
            }

            SQLiteDatabase base=db.getWritableDatabase();
            base.beginTransaction();
            try {
                Cursor c=base.rawQuery("SELECT id,stock FROM productos WHERE nombre=? COLLATE NOCASE AND activo=1 ORDER BY id LIMIT 1",new String[]{desc});
                int id=-1,stock=0;
                if(c.moveToFirst()){id=c.getInt(0);stock=c.getInt(1);}
                c.close();

                ContentValues p=new ContentValues();
                p.put("nombre",desc); p.put("stock",stock+q);
                p.put("costo_usd",cu); p.put("costo_cup",cc);
                p.put("venta_usd",vu); p.put("venta_cup",vc);
                if(id>=0)base.update("productos",p,"id=?",new String[]{String.valueOf(id)});
                else id=(int)base.insertOrThrow("productos",null,p);

                String fecha=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.getDefault()).format(new java.util.Date());
                ContentValues reg=new ContentValues();
                reg.put("producto_id",id); reg.put("producto",desc); reg.put("cantidad",q);
                String monedaCompra=cu>0 ? "USD" : "CUP";
                double costoRegistro=cu>0 ? cu : cc;
                reg.put("moneda",monedaCompra); reg.put("costo_unitario",costoRegistro);
                reg.put("total",q*costoRegistro); reg.put("fecha",fecha);
                reg.put("compra_usd",cu); reg.put("compra_cup",cc);
                reg.put("venta_usd",vu); reg.put("venta_cup",vc);
                base.insertOrThrow("compras",null,reg);
                base.setTransactionSuccessful();
            } catch(Exception e) {
                Toast.makeText(this,"No se pudo guardar la compra: "+e.getMessage(),Toast.LENGTH_LONG).show();
                return;
            } finally {
                base.endTransaction();
            }
            dialog.dismiss();
            mostrarInicio();
            Toast.makeText(this,"Compra registrada y existencias actualizadas",Toast.LENGTH_LONG).show();
        }));
        dialog.show();
        aplicarTema(dialog.getWindow().getDecorView());
    }

    void mostrarVentas() {
        SQLiteDatabase base = db.getReadableDatabase();
        Cursor c = base.rawQuery(
            "SELECT id,nombre,stock,costo_usd,costo_cup,venta_usd,venta_cup FROM productos WHERE activo=1 ORDER BY nombre",
            null);

        if (c.getCount() == 0) {
            c.close();
            Toast.makeText(this,"Primero registra un producto",Toast.LENGTH_LONG).show();
            return;
      
