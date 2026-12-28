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
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(11,17,32));
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        principal=new LinearLayout(this); principal.setOrientation(1); principal.setPadding(dp(20),dp(18),dp(20),dp(24));
        scroll.addView(principal); root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
        
        // Header
        LinearLayout header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(0,0,0,dp(20));
        ImageView logo=new ImageView(this); logo.setImageResource(android.R.drawable.ic_menu_manage); logo.setColorFilter(Color.rgb(59,130,246));
        header.addView(logo,new LinearLayout.LayoutParams(dp(40),dp(40)));
        LinearLayout brand=new LinearLayout(this); brand.setOrientation(1); brand.setPadding(dp(14),0,0,0);
        TextView title=new TextView(this); title.setText("Mi Finanzas"); title.setTextSize(24); title.setTypeface(null,Typeface.BOLD); title.setTextColor(Color.WHITE); brand.addView(title);
        TextView sub=new TextView(this); sub.setText("Control total de tus finanzas"); sub.setTextSize(13); sub.setTextColor(Color.rgb(148,163,184)); brand.addView(sub);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1f)); principal.addView(header);
        
        // Datos
        double invUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(stock*costo_usd),0) FROM productos WHERE activo=1");
        double ventasUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='USD'");
        double comprasUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='USD'");
        double ganUsd=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='USD'");
        double invCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(stock*costo_cup),0) FROM productos WHERE activo=1");
        double ventasCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='CUP'");
        double comprasCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='CUP'");
        double ganCup=sumar(db.getReadableDatabase(),"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='CUP'");
        
        // === BALANCE ESTILO BANKING ===
        LinearLayout balance=new LinearLayout(this); balance.setOrientation(1);
        balance.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),22,Color.rgb(51,65,85))); balance.setElevation(dp(6));
        
        // Barrita azul arriba
        View barraBalance=new View(this);
        android.graphics.drawable.GradientDrawable barraBalBg=new android.graphics.drawable.GradientDrawable();
        barraBalBg.setColor(Color.rgb(59,130,246));
        barraBalBg.setCornerRadii(new float[]{dp(22),dp(22),dp(22),dp(22),0,0,0,0});
        barraBalance.setBackground(barraBalBg);
        balance.addView(barraBalance,new LinearLayout.LayoutParams(-1,dp(6)));
        
        LinearLayout balanceContent=new LinearLayout(this); balanceContent.setOrientation(1); balanceContent.setPadding(dp(20),dp(16),dp(20),dp(18));
        
        TextView bl=new TextView(this); bl.setText("BALANCE GENERAL"); bl.setTextSize(12); bl.setTypeface(null,Typeface.BOLD); bl.setTextColor(Color.rgb(148,163,184)); bl.setLetterSpacing(0.06f); balanceContent.addView(bl);
        
        // Fila de 3 métricas
        LinearLayout metricas=new LinearLayout(this); metricas.setOrientation(0); metricas.setPadding(0,dp(16),0,0);
        
        // Inversión
        LinearLayout m1=new LinearLayout(this); m1.setOrientation(1); m1.setGravity(Gravity.CENTER);
        TextView m1l=new TextView(this); m1l.setText("Inversión"); m1l.setTextSize(11); m1l.setTextColor(Color.rgb(148,163,184)); m1l.setGravity(Gravity.CENTER); m1.addView(m1l);
        TextView m1v=new TextView(this); m1v.setText("$"+dinero(invUsd)); m1v.setTextSize(17); m1v.setTypeface(null,Typeface.BOLD); m1v.setTextColor(Color.WHITE); m1v.setGravity(Gravity.CENTER); m1v.setPadding(0,dp(4),0,0); m1.addView(m1v);
        metricas.addView(m1,new LinearLayout.LayoutParams(0,-2,1f));
        
        // Ingresos
        LinearLayout m2=new LinearLayout(this); m2.setOrientation(1); m2.setGravity(Gravity.CENTER);
        TextView m2l=new TextView(this); m2l.setText("Ingresos"); m2l.setTextSize(11); m2l.setTextColor(Color.rgb(148,163,184)); m2l.setGravity(Gravity.CENTER); m2.addView(m2l);
        TextView m2v=new TextView(this); m2v.setText("$"+dinero(ventasUsd)); m2v.setTextSize(17); m2v.setTypeface(null,Typeface.BOLD); m2v.setTextColor(Color.WHITE); m2v.setGravity(Gravity.CENTER); m2v.setPadding(0,dp(4),0,0); m2.addView(m2v);
        metricas.addView(m2,new LinearLayout.LayoutParams(0,-2,1f));
        
        // Ganancia
        LinearLayout m3=new LinearLayout(this); m3.setOrientation(1); m3.setGravity(Gravity.CENTER);
        TextView m3l=new TextView(this); m3l.setText("Ganancia"); m3l.setTextSize(11); m3l.setTextColor(Color.rgb(148,163,184)); m3l.setGravity(Gravity.CENTER); m3.addView(m3l);
        TextView m3v=new TextView(this); m3v.setText("$"+dinero(ganUsd)); m3v.setTextSize(17); m3v.setTypeface(null,Typeface.BOLD); m3v.setTextColor(Color.rgb(16,185,129)); m3v.setGravity(Gravity.CENTER); m3v.setPadding(0,dp(4),0,0); m3.addView(m3v);
        metricas.addView(m3,new LinearLayout.LayoutParams(0,-2,1f));
        
        balanceContent.addView(metricas);
        
        // CUP debajo
        TextView bc=new TextView(this); bc.setText("CUP  Inv "+dinero(invCup)+"  •  Ing "+dinero(ventasCup)+"  •  Gan "+dinero(ganCup)); bc.setTextSize(11); bc.setTextColor(Color.rgb(100,116,139)); bc.setPadding(0,dp(14),0,0); balanceContent.addView(bc);
        
        balance.addView(balanceContent);
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2); bp.setMargins(0,0,0,dp(22)); principal.addView(balance,bp);
        
        // === HERRAMIENTAS ===
        TextView section=new TextView(this); section.setText("Tus herramientas"); section.setTextSize(17); section.setTypeface(null,Typeface.BOLD); section.setTextColor(Color.WHITE); section.setPadding(0,0,0,dp(10)); principal.addView(section);
        
        String[] names={"Inventario","Registrar compra","Historial compras","Registrar venta","Historial ventas","Garantías","Rentabilidad","Notas","Respaldos","Fondos de ahorro"};
        int[] icons={android.R.drawable.ic_menu_agenda,android.R.drawable.ic_input_add,android.R.drawable.ic_menu_recent_history,android.R.drawable.ic_menu_send,android.R.drawable.ic_menu_sort_by_size,android.R.drawable.ic_menu_info_details,android.R.drawable.ic_menu_compass,android.R.drawable.ic_menu_edit,android.R.drawable.ic_menu_save,android.R.drawable.ic_menu_myplaces};
        Runnable[] actions={this::mostrarInventario,this::mostrarCompras,this::mostrarHistorialCompras,this::mostrarVentas,this::mostrarHistorialVentas,this::mostrarGarantias,this::mostrarRentabilidad,this::mostrarNotas,this::mostrarExportarRespaldar,this::mostrarAhorros};
        // Colores de acento estilo banking (uno por botón)
        int[] colores={Color.rgb(59,130,246),Color.rgb(16,185,129),Color.rgb(139,92,246),Color.rgb(245,158,11),Color.rgb(236,72,153),Color.rgb(20,184,166),Color.rgb(99,102,241),Color.rgb(249,115,22),Color.rgb(34,197,94),Color.rgb(168,85,247)};
        
        for(int i=0;i<names.length;i+=3){
            LinearLayout row=new LinearLayout(this); row.setOrientation(0);
            for(int j=i;j<Math.min(i+3,names.length);j++) agregarTarjeta(row,names[j],icons[j],actions[j],colores[j]);
            while(row.getChildCount()<3) row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(118),1f));
            principal.addView(row);
        }
        
        // === PANEL RESUMEN ESTILO BANKING ===
        LinearLayout stats=new LinearLayout(this); stats.setOrientation(1);
        stats.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),18,Color.rgb(51,65,85)));
        stats.setElevation(dp(4));
        
        // Barrita verde arriba
        View barraStats=new View(this);
        android.graphics.drawable.GradientDrawable barraStBg=new android.graphics.drawable.GradientDrawable();
        barraStBg.setColor(Color.rgb(16,185,129));
        barraStBg.setCornerRadii(new float[]{dp(18),dp(18),dp(18),dp(18),0,0,0,0});
        barraStats.setBackground(barraStBg);
        stats.addView(barraStats,new LinearLayout.LayoutParams(-1,dp(5)));
        
        LinearLayout statsContent=new LinearLayout(this); statsContent.setOrientation(1); statsContent.setPadding(dp(14),dp(12),dp(14),dp(12));
        agregarDatoPanel(statsContent,"Valor del inventario","USD "+dinero(invUsd)+"  |  CUP "+dinero(invCup));
        agregarDatoPanel(statsContent,"Ventas registradas","USD "+dinero(ventasUsd)+"  |  CUP "+dinero(ventasCup));
        agregarDatoPanel(statsContent,"Compras registradas","USD "+dinero(comprasUsd)+"  |  CUP "+dinero(comprasCup));
        stats.addView(statsContent);
        
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.setMargins(0,dp(18),0,0); principal.addView(stats,sp);
        
        // SIN barra de navegación inferior
        setContentView(root);
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    android.graphics.drawable.GradientDrawable fondoTarjetaColor(int color,int radio,int borde){ android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radio)); d.setStroke(dp(1),borde); return d; }

    void agregarDatoPanel(LinearLayout panel,String etiqueta,String valor) {
        LinearLayout fila=new LinearLayout(this); fila.setOrientation(0); fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(dp(4),dp(8),dp(4),dp(8));
        TextView et=new TextView(this); et.setText(etiqueta); et.setTextSize(13); et.setTextColor(Color.rgb(148,163,184));
        fila.addView(et,new LinearLayout.LayoutParams(0,-2,1f));
        TextView va=new TextView(this); va.setText(valor); va.setTextSize(13); va.setTypeface(null,Typeface.BOLD); va.setTextColor(Color.WHITE); va.setGravity(Gravity.END);
        fila.addView(va,new LinearLayout.LayoutParams(0,-2,1.2f));
        panel.addView(fila);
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

    void agregarTarjeta(LinearLayout contenedor,String texto,int recursoIcono,Runnable accion,int colorAcento) {
        LinearLayout tarjeta=new LinearLayout(this); tarjeta.setOrientation(1); tarjeta.setGravity(Gravity.CENTER);
        tarjeta.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),18,Color.rgb(51,65,85)));
        tarjeta.setElevation(dp(5));
        
        // Barrita de color arriba (estilo banking)
        View barra=new View(this);
        android.graphics.drawable.GradientDrawable barraBg=new android.graphics.drawable.GradientDrawable();
        barraBg.setColor(colorAcento);
        barraBg.setCornerRadii(new float[]{dp(18),dp(18),dp(18),dp(18),0,0,0,0});
        barra.setBackground(barraBg);
        tarjeta.addView(barra,new LinearLayout.LayoutParams(-1,dp(5)));
        
        LinearLayout contenido=new LinearLayout(this); contenido.setOrientation(1); contenido.setGravity(Gravity.CENTER);
        contenido.setPadding(dp(8),dp(12),dp(8),dp(12));
        
        ImageView icono=new ImageView(this); icono.setImageResource(recursoIcono); icono.setColorFilter(Color.WHITE);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(30),dp(30)); ip.setMargins(0,0,0,dp(8)); contenido.addView(icono,ip);
        
        TextView label=new TextView(this); label.setText(texto); label.setTextSize(11); label.setTypeface(null,Typeface.BOLD); label.setTextColor(Color.WHITE); label.setGravity(Gravity.CENTER); contenido.addView(label,new LinearLayout.LayoutParams(-1,-2));
        
        tarjeta.addView(contenido);
        tarjeta.setOnClickListener(v->accion.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(118),1f); p.setMargins(dp(5),dp(5),dp(5),dp(5)); contenedor.addView(tarjeta,p);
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
            boolean peligro=texto.contains("eliminar")||texto.contains("devolución")||texto.contains("borrar");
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

        EditText nombre=campo("Nombre o descripción del producto");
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
            if(desc.isEmpty()){nombre.setError("Escribe el nombre o descripción");return;}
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
                Toast.makeText(this,"Introduce una cantidad válida y completa los precios de compra y venta de al menos una moneda. La otra puede quedar en blanco.",Toast.LENGTH_LONG).show();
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
        }

        java.util.ArrayList<Integer> ids = new java.util.ArrayList<>();
        java.util.ArrayList<String> nombres = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> stocks = new java.util.ArrayList<>();
        java.util.ArrayList<Double> costosUsd = new java.util.ArrayList<>();
        java.util.ArrayList<Double> costosCup = new java.util.ArrayList<>();
        java.util.ArrayList<Double> ventasUsd = new java.util.ArrayList<>();
        java.util.ArrayList<Double> ventasCup = new java.util.ArrayList<>();

        while (c.moveToNext()) {
            ids.add(c.getInt(0));
            nombres.add(c.getString(1));
            stocks.add(c.getInt(2));
            costosUsd.add(c.getDouble(3));
            costosCup.add(c.getDouble(4));
            ventasUsd.add(c.getDouble(5));
            ventasCup.add(c.getDouble(6));
        }
        c.close();

        LinearLayout campos = new LinearLayout(this);
        campos.setOrientation(1);
        campos.setPadding(22,18,22,18);

        Spinner producto = new Spinner(this);
        producto.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item,nombres));
        agregarControlFormulario(campos,producto);

        TextView existencia = new TextView(this);
        agregarControlFormulario(campos,existencia);

        EditText cantidad = campo("Cantidad que se vende");
        campos.addView(cantidad);

        Spinner moneda = new Spinner(this);
        moneda.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"USD","CUP"}));
        agregarControlFormulario(campos,moneda);

        agregarControlFormulario(campos,new TextView(this) {{ setText("Precio unitario de venta (editable)"); }});
        EditText precioEditable = campo("Introduce el precio de esta venta");
        agregarControlFormulario(campos,precioEditable);

        EditText cliente = campo("Nombre del cliente");
        agregarControlFormulario(campos,new TextView(this) {{ setText("Nombre del cliente"); }});
        agregarControlFormulario(campos,cliente);

        Spinner garantia = new Spinner(this);
        String[] diasGarantia = new String[10];
        for (int i=0;i<10;i++) diasGarantia[i] = String.valueOf(i+1);
        garantia.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item,diasGarantia));
        agregarControlFormulario(campos,new TextView(this) {{ setText("Días de garantía"); }});
        agregarControlFormulario(campos,garantia);

        Runnable actualizar = () -> {
            int pos = producto.getSelectedItemPosition();
            existencia.setText("Existencias disponibles: " + stocks.get(pos));
            boolean usarUsd = moneda.getSelectedItemPosition() == 0;
            double precioGuardado = usarUsd ? ventasUsd.get(pos) : ventasCup.get(pos);
            precioEditable.setText(precioGuardado > 0 ? String.valueOf(precioGuardado) : "");
        };
        producto.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                actualizar.run();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        moneda.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                actualizar.run();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        actualizar.run();

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Registrar venta")
            .setView(campos)
            .setPositiveButton("Registrar",null)
            .setNegativeButton("Cancelar",null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(-1).setOnClickListener(v -> {
            int pos = producto.getSelectedItemPosition();
            int unidades;
            try {
                unidades = Integer.parseInt(cantidad.getText().toString().trim());
                if (unidades <= 0 || unidades > stocks.get(pos)) {
                    cantidad.setError("Cantidad no válida o superior a las existencias");
                    return;
                }
            } catch (Exception e) {
                cantidad.setError("Escribe una cantidad válida");
                return;
            }

            boolean usd = moneda.getSelectedItemPosition() == 0;
            double precio;
            try {
                precio = numero(precioEditable);
                if (precio <= 0) throw new Exception();
            } catch (Exception e) {
                precioEditable.setError("Introduce un precio válido para esta venta");
                return;
            }
            double costo = usd ? costosUsd.get(pos) : costosCup.get(pos);

            if (costo <= 0) {
                Toast.makeText(this,"Configura el costo y precio de venta del producto",Toast.LENGTH_LONG).show();
                return;
            }

            String nombreCliente = cliente.getText().toString().trim();
            int dias = Integer.parseInt(garantia.getSelectedItem().toString());
            java.util.Calendar calendario = java.util.Calendar.getInstance();
            java.text.SimpleDateFormat formato =
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.getDefault());
            String fecha = formato.format(calendario.getTime());
            calendario.add(java.util.Calendar.DAY_OF_YEAR,dias);
            calendario.set(java.util.Calendar.HOUR_OF_DAY,17);
            calendario.set(java.util.Calendar.MINUTE,0);
            calendario.set(java.util.Calendar.SECOND,0);
            calendario.set(java.util.Calendar.MILLISECOND,0);
            String vencimiento = formato.format(calendario.getTime());

            SQLiteDatabase escritura = db.getWritableDatabase();
            escritura.beginTransaction();
            long ventaId = -1;
            try {
                ContentValues venta = new ContentValues();
                venta.put("producto_id",ids.get(pos));
                venta.put("producto",nombres.get(pos));
                venta.put("cliente",nombreCliente);
                venta.put("cantidad",unidades);
                venta.put("moneda",usd ? "USD" : "CUP");
                venta.put("precio_unitario",precio);
                venta.put("costo_unitario",costo);
                venta.put("ganancia",(precio-costo)*unidades);
                venta.put("garantia_dias",dias);
                venta.put("fecha",fecha);
                venta.put("fecha_vencimiento",vencimiento);
                ventaId = escritura.insertOrThrow("ventas",null,venta);
                registrarAportesAutomaticos(escritura,ventaId,(precio-costo)*unidades,usd ? "USD" : "CUP",fecha);

                ContentValues cambio = new ContentValues();
                cambio.put("stock",stocks.get(pos)-unidades);
                escritura.update("productos",cambio,"id=?",
                    new String[]{String.valueOf(ids.get(pos))});

                escritura.setTransactionSuccessful();
            } catch (Exception e) {
                Toast.makeText(this,"No se pudo registrar la venta",Toast.LENGTH_LONG).show();
                return;
            } finally {
                escritura.endTransaction();
            }
            WarrantyNotifications.scheduleForSale(this, ventaId, nombres.get(pos), nombreCliente, vencimiento);

            dialog.dismiss();
            mostrarInicio();
            Toast.makeText(this,"Venta registrada. Ganancia: "+
                ((precio-costo)*unidades)+" "+(usd ? "USD" : "CUP"),
                Toast.LENGTH_LONG).show();
        }));
        dialog.show();
        aplicarTema(dialog.getWindow().getDecorView());
    }


    void mostrarHistorialCompras() {
        enInicio=false;
        ScrollView scroll=new ScrollView(this);
        LinearLayout lista=new LinearLayout(this);
        lista.setOrientation(1);
        lista.setPadding(18,20,18,20);
        scroll.addView(lista);
        setContentView(scroll);

        TextView titulo=new TextView(this);
        titulo.setText("HISTORIAL DE COMPRAS");
        titulo.setTextSize(23);
        titulo.setTypeface(null,Typeface.BOLD);
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(0,0,0,20);
        lista.addView(titulo);

        Cursor c=db.getReadableDatabase().rawQuery(
            "SELECT producto,cantidad,compra_usd,compra_cup,venta_usd,venta_cup,fecha FROM compras ORDER BY id DESC",null);
        if(!c.moveToFirst()){
            TextView vacio=new TextView(this);
            vacio.setText("Todavía no hay compras registradas.");
            vacio.setPadding(12,20,12,20);
            lista.addView(vacio);
        } else {
            do {
                String producto=c.getString(0);
                int cantidad=c.getInt(1);
                double compraUsd=c.getDouble(2),compraCup=c.getDouble(3);
                double ventaUsd=c.getDouble(4),ventaCup=c.getDouble(5);
                String fecha=c.getString(6);

                LinearLayout tarjeta=new LinearLayout(this);
                tarjeta.setOrientation(1);
                tarjeta.setPadding(18,17,18,17);
                tarjeta.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85)));
                TextView nombre=new TextView(this);
                nombre.setText(producto);
                nombre.setTextSize(18);
                nombre.setTypeface(null,Typeface.BOLD);
                nombre.setTextColor(Color.rgb(25,43,66));
                nombre.setPadding(0,0,0,10);
                tarjeta.addView(nombre);
                agregarLineaCompra(tarjeta,"Cantidad: "+cantidad);
                agregarLineaCompra(tarjeta,"Precio unitario de compra: "+String.format(java.util.Locale.getDefault(),"%.2f USD  |  %.2f CUP",compraUsd,compraCup));
                agregarLineaCompra(tarjeta,"Precio unitario de venta: "+String.format(java.util.Locale.getDefault(),"%.2f USD  |  %.2f CUP",ventaUsd,ventaCup));
                agregarLineaCompra(tarjeta,"Fecha: "+fecha);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
                p.setMargins(0,0,0,15);
                lista.addView(tarjeta,p);
            } while(c.moveToNext());
        }
        c.close();
        agregarBotonEnLista(lista,"Volver al inicio",this::mostrarInicio);
        aplicarTema(scroll);
    }

    void agregarLineaCompra(LinearLayout tarjeta,String texto) {
        TextView linea=new TextView(this);
        linea.setText(texto);
        linea.setTextSize(15);
        linea.setTextColor(Color.rgb(225,234,248));
        linea.setPadding(0,5,0,5);
        tarjeta.addView(linea);
    }

    void agregarBotonEnLista(LinearLayout lista,String texto,Runnable accion) {
        Button boton=new Button(this);
        boton.setText(texto);
        boton.setAllCaps(false);
        boton.setOnClickListener(v->accion.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,12,0,8);
        lista.addView(boton,p);
    }

    int iconoProducto(String nombre) {
        String n=nombre==null?"":nombre.toLowerCase(java.util.Locale.ROOT);
        if(n.contains("laptop")||n.contains("notebook")||n.contains("portatil")||n.contains("portátil")||n.contains("thinkpad"))
            return android.R.drawable.ic_menu_view;
        if(n.contains("ssd")||n.contains("disco")||n.contains("hdd")||n.contains("almacenamiento"))
            return android.R.drawable.ic_menu_manage;
        if(n.contains("ram")||n.contains("memoria"))
            return android.R.drawable.ic_menu_info_details;
        if(n.contains("teléfono")||n.contains("telefono")||n.contains("smartphone")||n.contains("celular"))
            return android.R.drawable.ic_menu_call;
        if(n.contains("audífono")||n.contains("audifono")||n.contains("auricular"))
            return android.R.drawable.ic_lock_silent_mode_off;
        if(n.contains("reloj")||n.contains("smartwatch"))
            return android.R.drawable.ic_menu_recent_history;
        return android.R.drawable.ic_menu_gallery;
    }

    void mostrarHistorialVentas() {
        enInicio=false;
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(11,17,32));
        LinearLayout encabezado=new LinearLayout(this); encabezado.setGravity(Gravity.CENTER_VERTICAL);
        encabezado.setPadding(dp(18),dp(18),dp(18),dp(12));
        TextView volver=new TextView(this); volver.setText("‹"); volver.setTextSize(36); volver.setTextColor(Color.WHITE);
        volver.setGravity(Gravity.CENTER); encabezado.addView(volver,new LinearLayout.LayoutParams(dp(42),dp(44)));
        volver.setOnClickListener(v->mostrarInicio());
        TextView titulo=new TextView(this); titulo.setText("Historial de Ventas"); titulo.setTextSize(21); titulo.setTypeface(null,Typeface.BOLD);
        titulo.setTextColor(Color.WHITE); titulo.setGravity(Gravity.CENTER); encabezado.addView(titulo,new LinearLayout.LayoutParams(0,-2,1f));
        View espacio=new View(this); encabezado.addView(espacio,new LinearLayout.LayoutParams(dp(42),dp(1)));
        root.addView(encabezado);

        LinearLayout barra=new LinearLayout(this); barra.setGravity(Gravity.CENTER_VERTICAL); barra.setPadding(dp(13),dp(3),dp(13),dp(3));
        android.graphics.drawable.GradientDrawable bgBuscar=fondoTarjetaColor(Color.rgb(30,41,59),15,Color.rgb(51,65,85));
        barra.setBackground(bgBuscar);
        EditText buscar=new EditText(this); buscar.setSingleLine(true); buscar.setTextSize(15); buscar.setHint("Buscar ventas...");
        buscar.setHintTextColor(Color.rgb(150,165,190)); buscar.setTextColor(Color.WHITE); buscar.setBackgroundColor(Color.TRANSPARENT);
        buscar.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search,0,0,0);
        buscar.setPadding(dp(6),dp(10),dp(6),dp(10)); barra.addView(buscar,new LinearLayout.LayoutParams(0,dp(48),1f));
        ImageButton filtro=new ImageButton(this); filtro.setImageResource(android.R.drawable.ic_menu_sort_by_size);
        filtro.setColorFilter(Color.rgb(151,119,255)); filtro.setBackgroundColor(Color.TRANSPARENT);
        barra.addView(filtro,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout.LayoutParams pBarra=new LinearLayout.LayoutParams(-1,-2); pBarra.setMargins(dp(18),dp(4),dp(18),dp(16)); root.addView(barra,pBarra);

        ScrollView scroll=new ScrollView(this); LinearLayout lista=new LinearLayout(this); lista.setOrientation(1);
        lista.setPadding(dp(16),dp(2),dp(16),dp(20)); scroll.addView(lista);
        Cursor c=db.getReadableDatabase().rawQuery("SELECT id,producto,cliente,cantidad,moneda,precio_unitario,costo_unitario,ganancia,garantia_dias,fecha,fecha_vencimiento FROM ventas ORDER BY id DESC",null);
        if(!c.moveToFirst()){
            TextView vacio=new TextView(this); vacio.setText("Todavía no hay ventas registradas."); vacio.setTextColor(Color.LTGRAY); vacio.setPadding(dp(12),dp(24),dp(12),dp(24)); lista.addView(vacio);
        } else {
            do {
                int ventaId=c.getInt(0); String producto=c.getString(1),cliente=c.getString(2); int cantidad=c.getInt(3);
                String moneda=c.getString(4); double precio=c.getDouble(5),costo=c.getDouble(6),ganancia=c.getDouble(7);
                int garantia=c.getInt(8); String fecha=c.getString(9),vencimiento=c.getString(10);
                LinearLayout tarjeta=new LinearLayout(this); tarjeta.setOrientation(1); tarjeta.setPadding(dp(12),dp(13),dp(12),dp(12));
                tarjeta.setBackground(fondoTarjetaColor(Color.rgb(17,29,53),19,Color.rgb(43,59,88)));
                LinearLayout fila=new LinearLayout(this); fila.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout marcoIcono=new LinearLayout(this); marcoIcono.setGravity(Gravity.CENTER);
                marcoIcono.setBackground(fondoTarjetaColor(Color.rgb(224,231,255),17,Color.rgb(180,195,230)));
                ImageView imagen=new ImageView(this); imagen.setImageResource(iconoProducto(producto)); imagen.setColorFilter(Color.rgb(30,91,180));
                marcoIcono.addView(imagen,new LinearLayout.LayoutParams(dp(55),dp(55)));
                fila.addView(marcoIcono,new LinearLayout.LayoutParams(dp(78),dp(92)));
                LinearLayout datos=new LinearLayout(this); datos.setOrientation(1); datos.setPadding(dp(12),0,0,0);
                TextView nombre=new TextView(this); nombre.setText(producto); nombre.setTextSize(17); nombre.setTypeface(null,Typeface.BOLD); nombre.setTextColor(Color.WHITE); datos.addView(nombre);
                TextView cli=new TextView(this); cli.setText("Cliente: "+(cliente==null||cliente.isEmpty()?"No especificado":cliente)); cli.setTextSize(14); cli.setTextColor(Color.rgb(205,216,235)); cli.setPadding(0,dp(4),0,0); datos.addView(cli);
                TextView cant=new TextView(this); cant.setText("Cantidad: "+cantidad); cant.setTextSize(14); cant.setTextColor(Color.rgb(205,216,235)); cant.setPadding(0,dp(3),0,0); datos.addView(cant);
                TextView valor=new TextView(this); valor.setText(String.format(java.util.Locale.getDefault(),"%.2f %s",precio*cantidad,moneda)); valor.setTextSize(19); valor.setTypeface(null,Typeface.BOLD); valor.setTextColor(Color.rgb(39,218,105)); valor.setPadding(0,dp(5),0,0); datos.addView(valor);
                fila.addView(datos,new LinearLayout.LayoutParams(0,-2,1f)); tarjeta.addView(fila);
                LinearLayout pie=new LinearLayout(this); pie.setGravity(Gravity.CENTER_VERTICAL); pie.setPadding(0,dp(10),0,0);
                TextView fechaTxt=new TextView(this); fechaTxt.setText("▦  "+fecha); fechaTxt.setTextSize(13); fechaTxt.setTextColor(Color.rgb(205,216,235)); pie.addView(fechaTxt,new LinearLayout.LayoutParams(0,-2,1f));
                ImageButton editar=new ImageButton(this); editar.setImageResource(android.R.drawable.ic_menu_edit); editar.setColorFilter(Color.WHITE);
                editar.setBackground(circulo(Color.rgb(18,105,242))); editar.setPadding(dp(11),dp(11),dp(11),dp(11)); editar.setScaleType(ImageView.ScaleType.FIT_CENTER);
                editar.setOnClickListener(v->editarVenta(ventaId));
                LinearLayout.LayoutParams pe=new LinearLayout.LayoutParams(dp(48),dp(48)); pe.setMargins(dp(5),0,dp(5),0); pie.addView(editar,pe);
                ImageButton eliminar=new ImageButton(this); eliminar.setImageResource(android.R.drawable.ic_menu_delete); eliminar.setColorFilter(Color.WHITE);
                eliminar.setBackground(circulo(Color.rgb(226,42,48))); eliminar.setPadding(dp(11),dp(11),dp(11),dp(11)); eliminar.setScaleType(ImageView.ScaleType.FIT_CENTER);
                eliminar.setOnClickListener(v->confirmarEliminarVenta(ventaId,producto,cantidad));
                pie.addView(eliminar,new LinearLayout.LayoutParams(dp(48),dp(48)));
                tarjeta.addView(pie);
                tarjeta.setTag((producto+" "+(cliente==null?"":cliente)+" "+moneda).toLowerCase(java.util.Locale.ROOT));
                LinearLayout.LayoutParams pt=new LinearLayout.LayoutParams(-1,-2); pt.setMargins(0,dp(5),0,dp(13)); lista.addView(tarjeta,pt);
            } while(c.moveToNext());
        }
        c.close();
        buscar.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int st,int count,int after){} public void onTextChanged(CharSequence x,int st,int before,int count){String q=x.toString().toLowerCase(java.util.Locale.ROOT); for(int i=0;i<lista.getChildCount();i++){View v=lista.getChildAt(i); Object tag=v.getTag(); if(tag!=null)v.setVisibility(tag.toString().contains(q)?View.VISIBLE:View.GONE);}} public void afterTextChanged(android.text.Editable e){}});
        final String[] monedaFiltro={"Todas"};
        filtro.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Filtrar ventas").setItems(new String[]{"Todas","USD","CUP"},(d,w)->{monedaFiltro[0]=new String[]{"Todas","USD","CUP"}[w]; String q=buscar.getText().toString().toLowerCase(java.util.Locale.ROOT); for(int i=0;i<lista.getChildCount();i++){View item=lista.getChildAt(i);Object tag=item.getTag();String t=tag==null?"":tag.toString();item.setVisibility((t.contains(q)&&(monedaFiltro[0].equals("Todas")||t.contains(monedaFiltro[0].toLowerCase(java.util.Locale.ROOT))))?View.VISIBLE:View.GONE);}}).show());
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        setContentView(root);
    }
    android.graphics.drawable.GradientDrawable circulo(int color){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setShape(android.graphics.drawable.GradientDrawable.OVAL);d.setColor(color);return d;}




    void editarVenta(int ventaId) {
        SQLiteDatabase base=db.getReadableDatabase();
        Cursor c=base.rawQuery("SELECT cliente,moneda,precio_unitario,costo_unitario,cantidad,garantia_dias,fecha FROM ventas WHERE id=?",new String[]{String.valueOf(ventaId)});
        if(!c.moveToFirst()){c.close();return;}
        String clienteActual=c.getString(0),monedaActual=c.getString(1),fecha=c.getString(6);
        double precioActual=c.getDouble(2),costo=c.getDouble(3);
        int cantidad=c.getInt(4),diasActuales=c.getInt(5);
        c.close();

        LinearLayout campos=new LinearLayout(this);
        campos.setOrientation(1);
        campos.setPadding(22,18,22,18);
        EditText cliente=campo("Nombre del cliente");
        cliente.setText(clienteActual==null?"":clienteActual);
        EditText precio=campo("Precio unitario de venta");
        precio.setText(String.valueOf(precioActual));
        Spinner garantia=new Spinner(this);
        String[] opciones=new String[10];
        for(int i=0;i<10;i++)opciones[i]=String.valueOf(i+1);
        garantia.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,opciones));
        garantia.setSelection(Math.max(0,Math.min(9,diasActuales-1)));
        TextView info=new TextView(this);
        info.setText("Cantidad: "+cantidad+"   •   Moneda: "+monedaActual+"\\nEl cambio recalculará la ganancia y los aportes automáticos.");
        info.setPadding(4,8,4,12);
        campos.addView(cliente);
        campos.addView(precio);
        campos.addView(info);
        agregarEtiquetaFormulario(campos,"DURACIÓN DE LA GARANTÍA");
        campos.addView(garantia);

        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Editar venta").setView(campos).setPositiveButton("Guardar cambios",null).setNegativeButton("Cancelar",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            double nuevoPrecio;
            try{nuevoPrecio=numero(precio);if(nuevoPrecio<=0)throw new Exception();}
            catch(Exception e){precio.setError("Introduce un precio válido");return;}
            int nuevosDias=Integer.parseInt(garantia.getSelectedItem().toString());
            java.text.SimpleDateFormat formato=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.getDefault());
            java.util.Calendar cal=java.util.Calendar.getInstance();
            try{cal.setTime(formato.parse(fecha));}catch(Exception ignored){}
            cal.add(java.util.Calendar.DAY_OF_YEAR,nuevosDias);
            cal.set(java.util.Calendar.HOUR_OF_DAY,17);cal.set(java.util.Calendar.MINUTE,0);cal.set(java.util.Calendar.SECOND,0);cal.set(java.util.Calendar.MILLISECOND,0);
            String vencimiento=formato.format(cal.getTime());
            double nuevaGanancia=(nuevoPrecio-costo)*cantidad;
            SQLiteDatabase escritura=db.getWritableDatabase();
            escritura.beginTransaction();
            try{
                ContentValues valores=new ContentValues();
                valores.put("cliente",cliente.getText().toString().trim());
                valores.put("precio_unitario",nuevoPrecio);
                valores.put("ganancia",nuevaGanancia);
                valores.put("garantia_dias",nuevosDias);
                valores.put("fecha_vencimiento",vencimiento);
                escritura.update("ventas",valores,"id=?",new String[]{String.valueOf(ventaId)});
                escritura.delete("ahorro_movimientos","venta_id=?",new String[]{String.valueOf(ventaId)});
                registrarAportesAutomaticos(escritura,ventaId,nuevaGanancia,monedaActual,fecha);
                escritura.setTransactionSuccessful();
            }catch(Exception e){Toast.makeText(this,"No se pudieron guardar los cambios: "+e.getMessage(),Toast.LENGTH_LONG).show();return;}
            finally{if(escritura.inTransaction())escritura.endTransaction();}
            WarrantyNotifications.cancelForSale(this,ventaId);
            Cursor venta=escritura.rawQuery("SELECT producto,cliente,fecha_vencimiento FROM ventas WHERE id=?",new String[]{String.valueOf(ventaId)});
            if(venta.moveToFirst())WarrantyNotifications.scheduleForSale(this,ventaId,venta.getString(0),venta.getString(1),venta.getString(2));
            venta.close();
            dialog.dismiss();
            Toast.makeText(this,"Venta actualizada correctamente",Toast.LENGTH_SHORT).show();
            mostrarHistorialVentas();
        }));
        dialog.show();
        aplicarTema(dialog.getWindow().getDecorView());
    }

    void confirmarEliminarVenta(int ventaId,String producto,int cantidad) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar venta")
            .setMessage("¿Confirmas que el cliente devolvió el producto? Se eliminará esta venta y se devolverán "+cantidad+" unidad(es) al inventario. Esta acción no se puede deshacer.")
            .setPositiveButton("Confirmar devolución",(dialog,which)->{
                SQLiteDatabase base=db.getWritableDatabase();
                base.beginTransaction();
                try {
                    Cursor c=base.rawQuery(
                        "SELECT producto_id,cantidad FROM ventas WHERE id=?",
                        new String[]{String.valueOf(ventaId)});
                    int productoId=-1,unidades=cantidad;
                    if(c.moveToFirst()){
                        productoId=c.getInt(0);
                        unidades=c.getInt(1);
                    } else {
                        c.close();
                        base.endTransaction();
                        Toast.makeText(this,"Esta venta ya no existe.",Toast.LENGTH_LONG).show();
                        mostrarHistorialVentas();
                        return;
                    }
                    c.close();

                    Cursor existe=base.rawQuery(
                        "SELECT stock FROM productos WHERE id=?",
                        new String[]{String.valueOf(productoId)});
                    if(existe.moveToFirst()){
                        int stock=existe.getInt(0);
                        ContentValues cambio=new ContentValues();
                        cambio.put("stock",stock+unidades);
                        base.update("productos",cambio,"id=?",
                            new String[]{String.valueOf(productoId)});
                    }
                    existe.close();
                    base.delete("ahorro_movimientos","venta_id=?",new String[]{String.valueOf(ventaId)});
                    base.delete("ventas","id=?",new String[]{String.valueOf(ventaId)});
                    base.setTransactionSuccessful();
                } catch(Exception e) {
                    Toast.makeText(this,"No se pudo eliminar la venta: "+e.getMessage(),Toast.LENGTH_LONG).show();
                    return;
                } finally {
                    if(base.inTransaction()) base.endTransaction();
                }
                WarrantyNotifications.cancelForSale(this,ventaId);
                Toast.makeText(this,"Venta eliminada y existencias devueltas al inventario.",Toast.LENGTH_LONG).show();
                mostrarHistorialVentas();
            })
            .setNegativeButton("Cancelar",null)
            .show();
    }

    void agregarLineaVenta(LinearLayout tarjeta,String texto) {
        TextView linea=new TextView(this);
        linea.setText(texto);
        linea.setTextSize(15);
        linea.setTextColor(Color.rgb(225,234,248));
        linea.setPadding(0,5,0,5);
        tarjeta.addView(linea);
    }

    void mostrarGarantias() {
        enInicio = false;
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(1);
        lista.setPadding(20,20,20,20);
        lista.setBackgroundColor(Color.rgb(11,17,32));
        scroll.addView(lista);
        setContentView(scroll);

        TextView titulo = new TextView(this);
        titulo.setText("CONTROL DE GARANTÍAS");
        titulo.setTextSize(23);
        titulo.setTypeface(null,Typeface.BOLD);
        titulo.setTextColor(Color.rgb(225,234,248));
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(0,0,0,18);
        lista.addView(titulo);

        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT producto,cliente,cantidad,moneda,fecha,fecha_vencimiento,garantia_dias FROM ventas ORDER BY fecha_vencimiento ASC",
            null);

        int vencidas = 0;
        int porVencer = 0;
        int vigentes = 0;
        java.util.ArrayList<String> detalles = new java.util.ArrayList<>();

        java.text.SimpleDateFormat formato = new java.text.SimpleDateFormat(
            "yyyy-MM-dd HH:mm",java.util.Locale.getDefault());
        long ahora = System.currentTimeMillis();

        while (c.moveToNext()) {
            String producto = c.getString(0);
            String cliente = c.getString(1);
            int cantidad = c.getInt(2);
            String moneda = c.getString(3);
            String fecha = c.getString(4);
            String vencimiento = c.getString(5);
            int dias = c.getInt(6);

            try {
                java.util.Date fechaVencimiento = formato.parse(vencimiento);
                // La garantía deja de mostrarse 7 días después de vencer.
                // La venta y su registro histórico permanecen intactos en la base de datos.
                long limiteVisible = fechaVencimiento.getTime() + 7L * 24L * 60L * 60L * 1000L;
                if (ahora > limiteVisible) continue;
                long diferencia = fechaVencimiento.getTime() - ahora;
                String estado;
                if (diferencia < 0) {
                    estado = "GARANTÍA VENCIDA";
                    vencidas++;
                } else if (diferencia <= 24L * 60L * 60L * 1000L) {
                    estado = "ATENCIÓN: vence en menos de 24 horas";
                    porVencer++;
                } else {
                    estado = "Garantía vigente";
                    vigentes++;
                }

                TextView item = new TextView(this);
                item.setText(producto
                    + "\nCliente: " + (cliente == null || cliente.isEmpty() ? "No especificado" : cliente)
                    + "\nCantidad vendida: " + cantidad
                    + "\nFecha de venta: " + fecha
                    + "\nDuración: " + dias + " días"
                    + "\nVencimiento: " + vencimiento
                    + "\nEstado: " + estado);
                item.setTextSize(15);
                item.setTextColor(Color.rgb(225,234,248));
                item.setPadding(16,16,16,16);
                item.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85)));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
                p.setMargins(0,8,0,8);
                lista.addView(item,p);
            } catch (Exception e) {
                // Se omite únicamente el registro cuya fecha no pueda interpretarse.
            }
        }
        c.close();

        if (vigentes + porVencer + vencidas == 0) {
            TextView vacio = new TextView(this);
            vacio.setText("Todavía no hay ventas registradas con garantía.");
            vacio.setTextSize(16);
            vacio.setPadding(0,20,0,20);
            lista.addView(vacio);
        } else {
            new AlertDialog.Builder(this)
                .setTitle("Resumen de garantías")
                .setMessage("Vigentes: " + vigentes
                    + "\nPróximas a vencer (24 horas): " + porVencer
                    + "\nVencidas: " + vencidas)
                .setPositiveButton("Aceptar",null)
                .show();
        }

        Button volver = new Button(this);
        volver.setText("Volver al inicio");
        volver.setAllCaps(false);
        volver.setOnClickListener(v -> mostrarInicio());
        lista.addView(volver);
    
        aplicarTema(scroll);
    }


    void mostrarRentabilidad() {
        enInicio = false;
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(1);
        lista.setPadding(20,20,20,20);
        lista.setBackgroundColor(Color.rgb(11,17,32));
        scroll.addView(lista);
        setContentView(scroll);

        TextView titulo = new TextView(this);
        titulo.setText("INVERSIÓN Y RENTABILIDAD");
        titulo.setTextSize(23);
        titulo.setTypeface(null,Typeface.BOLD);
        titulo.setTextColor(Color.rgb(96,165,250));
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(0,0,0,18);
        lista.addView(titulo);

        SQLiteDatabase base = db.getReadableDatabase();
        double comprasUsd = sumar(base,"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='USD'");
        double comprasCup = sumar(base,"SELECT COALESCE(SUM(total),0) FROM compras WHERE moneda='CUP'");
        double ventasUsd = sumar(base,"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='USD'");
        double ventasCup = sumar(base,"SELECT COALESCE(SUM(precio_unitario*cantidad),0) FROM ventas WHERE moneda='CUP'");
        double gananciaUsd = sumar(base,"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='USD'");
        double gananciaCup = sumar(base,"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='CUP'");
        double inventarioUsd = sumar(base,"SELECT COALESCE(SUM(stock*costo_usd),0) FROM productos WHERE activo=1");
        double inventarioCup = sumar(base,"SELECT COALESCE(SUM(stock*costo_cup),0) FROM productos WHERE activo=1");

        agregarResumen(lista,"DÓLARES (USD)",
            "Total invertido en compras: " + dinero(comprasUsd) + " USD"
            + "\nIngresos por ventas: " + dinero(ventasUsd) + " USD"
            + "\nGanancia registrada: " + dinero(gananciaUsd) + " USD"
            + "\nValor del inventario actual: " + dinero(inventarioUsd) + " USD");
        agregarResumen(lista,"PESOS CUBANOS (CUP)",
            "Total invertido en compras: " + dinero(comprasCup) + " CUP"
            + "\nIngresos por ventas: " + dinero(ventasCup) + " CUP"
            + "\nGanancia registrada: " + dinero(gananciaCup) + " CUP"
            + "\nValor del inventario actual: " + dinero(inventarioCup) + " CUP");

        TextView nota = new TextView(this);
        nota.setText("Las cifras se muestran por separado en USD y CUP; no se convierten entre monedas. La ganancia corresponde a las ventas registradas y el inventario se calcula con el costo unitario guardado en cada producto.");
        nota.setTextSize(13);
        nota.setTextColor(Color.rgb(148,163,184));
        nota.setPadding(8,18,8,18);
        lista.addView(nota);

        Button volver = new Button(this);
        volver.setText("Volver al inicio");
        volver.setAllCaps(false);
        volver.setOnClickListener(v -> mostrarInicio());
        lista.addView(volver);
    
        aplicarTema(scroll);
    }

    double sumar(SQLiteDatabase base,String consulta) {
        Cursor c = base.rawQuery(consulta,null);
        double resultado = 0;
        if (c.moveToFirst()) resultado = c.getDouble(0);
        c.close();
        return resultado;
    }

    String dinero(double valor) {
        return String.format(java.util.Locale.getDefault(),"%.2f",valor);
    }

    void agregarResumen(LinearLayout lista,String encabezado,String detalle) {
        TextView item = new TextView(this);
        item.setText(encabezado + "\n" + detalle);
        item.setTextSize(16);
        item.setTypeface(null,Typeface.BOLD);
        item.setTextColor(Color.rgb(225,234,248));
        item.setPadding(16,16,16,16);
        item.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,8,0,8);
        lista.addView(item,p);
    }


    static final int SOLICITUD_EXPORTAR_CSV = 701;
    static final int SOLICITUD_RESPALDO_COMPLETO = 702;
    static final int SOLICITUD_IMPORTAR_RESPALDO = 703;
    String csvPendiente = "";

    void mostrarExportarRespaldar() {
        enInicio = false;
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(1);
        lista.setPadding(20,20,20,20);
        lista.setBackgroundColor(Color.rgb(11,17,32));
        scroll.addView(lista);
        setContentView(scroll);

        TextView titulo = new TextView(this);
        titulo.setText("EXPORTAR Y RESPALDAR DATOS");
        titulo.setTextSize(23);
        titulo.setTypeface(null,Typeface.BOLD);
        titulo.setTextColor(Color.rgb(96,165,250));
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(0,0,0,18);
        lista.addView(titulo);

        TextView explicacion = new TextView(this);
        explicacion.setText("Guarda una copia de tu información para conservarla o abrirla en otros programas.");
        explicacion.setTextSize(15);
        explicacion.setPadding(0,0,0,12);
        lista.addView(explicacion);

        Button csv = new Button(this);
        csv.setText("Exportar información a Excel (CSV)");
        csv.setAllCaps(false);
        csv.setOnClickListener(v -> prepararExportacionCSV());
        lista.addView(csv);

        Button respaldo = new Button(this);
        respaldo.setText("Crear respaldo completo de la aplicación");
        respaldo.setAllCaps(false);
        respaldo.setOnClickListener(v -> prepararRespaldoCompleto());
        lista.addView(respaldo);

        Button importar = new Button(this);
        importar.setText("Importar copia de seguridad");
        importar.setAllCaps(false);
        importar.setOnClickListener(v -> seleccionarRespaldo());
        lista.addView(importar);

        TextView nota = new TextView(this);
        nota.setText("El archivo CSV permite consultar productos, compras y ventas en Excel. El respaldo completo conserva la base de datos. Puedes importar un archivo de respaldo creado previamente para recuperar tu información; al hacerlo, se reemplazarán los datos actuales.");
        nota.setTextSize(13);
        nota.setTextColor(Color.rgb(148,163,184));
        nota.setPadding(8,16,8,16);
        lista.addView(nota);

        Button volver = new Button(this);
        volver.setText("Volver al inicio");
        volver.setAllCaps(false);
        volver.setOnClickListener(v -> mostrarInicio());
        lista.addView(volver);
    
        aplicarTema(scroll);
    }

    void prepararExportacionCSV() {
        StringBuilder csv = new StringBuilder("\uFEFF");
        SQLiteDatabase base = db.getReadableDatabase();

        csv.append("PRODUCTOS\n");
        csv.append("ID,Nombre,Existencias,Costo USD,Costo CUP,Venta USD,Venta CUP\n");
        Cursor c = base.rawQuery("SELECT id,nombre,stock,costo_usd,costo_cup,venta_usd,venta_cup FROM productos WHERE activo=1 ORDER BY nombre",null);
        while (c.moveToNext()) {
            csv.append(c.getInt(0)).append(",")
                .append(csvCampo(c.getString(1))).append(",")
                .append(c.getInt(2)).append(",")
                .append(c.getDouble(3)).append(",")
                .append(c.getDouble(4)).append(",")
                .append(c.getDouble(5)).append(",")
                .append(c.getDouble(6)).append("\n");
        }
        c.close();

        csv.append("\nCOMPRAS\n");
        csv.append("ID,Producto,Cantidad,Moneda,Costo unitario,Total,Fecha\n");
        c = base.rawQuery("SELECT id,producto,cantidad,moneda,costo_unitario,total,fecha FROM compras ORDER BY id",null);
        while (c.moveToNext()) {
            csv.append(c.getInt(0)).append(",")
                .append(csvCampo(c.getString(1))).append(",")
                .append(c.getInt(2)).append(",")
                .append(csvCampo(c.getString(3))).append(",")
                .append(c.getDouble(4)).append(",")
                .append(c.getDouble(5)).append(",")
                .append(csvCampo(c.getString(6))).append("\n");
        }
        c.close();

        csv.append("\nVENTAS\n");
        csv.append("ID,Producto,Cliente,Cantidad,Moneda,Precio unitario,Costo unitario,Ganancia,Días de garantía,Fecha,Vencimiento\n");
        c = base.rawQuery("SELECT id,producto,cliente,cantidad,moneda,precio_unitario,costo_unitario,ganancia,garantia_dias,fecha,fecha_vencimiento FROM ventas ORDER BY id",null);
        while (c.moveToNext()) {
            csv.append(c.getInt(0)).append(",")
                .append(csvCampo(c.getString(1))).append(",")
                .append(csvCampo(c.getString(2))).append(",")
                .append(c.getInt(3)).append(",")
                .append(csvCampo(c.getString(4))).append(",")
                .append(c.getDouble(5)).append(",")
                .append(c.getDouble(6)).append(",")
                .append(c.getDouble(7)).append(",")
                .append(c.getInt(8)).append(",")
                .append(csvCampo(c.getString(9))).append(",")
                .append(csvCampo(c.getString(10))).append("\n");
        }
        c.close();

        csvPendiente = csv.toString();
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(android.content.Intent.EXTRA_TITLE,"Mi_Inventario_Pro.csv");
        startActivityForResult(intent,SOLICITUD_EXPORTAR_CSV);
    }

    String csvCampo(String valor) {
        if (valor == null) return "";
        return "\"" + valor.replace("\"","\"\"") + "\"";
    }

    void prepararRespaldoCompleto() {
        new AlertDialog.Builder(this)
            .setTitle("Crear respaldo completo")
            .setMessage("Se guardará una copia de la base de datos con tus productos, compras y ventas. Elige dónde guardar el archivo.")
            .setPositiveButton("Continuar",(d,w) -> {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                intent.setType("application/octet-stream");
                intent.putExtra(android.content.Intent.EXTRA_TITLE,"Mi_Inventario_Pro_respaldo.db");
                startActivityForResult(intent,SOLICITUD_RESPALDO_COMPLETO);
            })
            .setNegativeButton("Cancelar",null)
            .show();
    }

    void seleccionarRespaldo() {
        new AlertDialog.Builder(this)
            .setTitle("Importar copia de seguridad")
            .setMessage("Selecciona el archivo .db de una copia de seguridad creada con Mi Inventario Pro. La importación reemplazará la información actual.")
            .setPositiveButton("Seleccionar archivo",(d,w) -> {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent,SOLICITUD_IMPORTAR_RESPALDO);
            })
            .setNegativeButton("Cancelar",null)
            .show();
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode,android.content.Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == SOLICITUD_IMPORTAR_RESPALDO) {
            prepararImportacionRespaldo(data.getData());
            return;
        }
        java.io.InputStream entrada = null;
        java.io.OutputStream salida = null;
        try {
            salida = getContentResolver().openOutputStream(data.getData());
            if (salida == null) throw new java.io.IOException("No se pudo abrir el archivo");
            if (requestCode == SOLICITUD_EXPORTAR_CSV) {
                salida.write(csvPendiente.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            } else if (requestCode == SOLICITUD_RESPALDO_COMPLETO) {
                SQLiteDatabase base = db.getWritableDatabase();
                Cursor checkpoint = base.rawQuery("PRAGMA wal_checkpoint(FULL)",null);
                if (checkpoint.moveToFirst()) { /* Confirma el cierre del registro WAL. */ }
                checkpoint.close();
                java.io.File archivo = getDatabasePath("inventario.db");
                entrada = new java.io.FileInputStream(archivo);
                byte[] buffer = new byte[8192];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) salida.write(buffer,0,leidos);
            } else {
                return;
            }
            salida.flush();
            Toast.makeText(this,"Archivo guardado correctamente",Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this,"No se pudo guardar el archivo: "+e.getMessage(),Toast.LENGTH_LONG).show();
        } finally {
            try { if (entrada != null) entrada.close(); } catch (Exception ignored) {}
            try { if (salida != null) salida.close(); } catch (Exception ignored) {}
        }
    }

    void prepararImportacionRespaldo(android.net.Uri uri) {
        new AlertDialog.Builder(this)
            .setTitle("Confirmar restauración")
            .setMessage("ATENCIÓN: los productos, compras y ventas actuales serán reemplazados por los datos de la copia seleccionada. Se conservará una copia temporal de seguridad durante el proceso. ¿Deseas continuar?")
            .setPositiveButton("Restaurar",(d,w) -> importarRespaldo(uri))
            .setNegativeButton("Cancelar",null)
            .show();
    }

    void copiarArchivo(java.io.File origen,java.io.File destino) throws java.io.IOException {
        java.io.FileInputStream in = new java.io.FileInputStream(origen);
        java.io.FileOutputStream out = new java.io.FileOutputStream(destino);
        try {
            byte[] buffer = new byte[8192];
            int leidos;
            while ((leidos = in.read(buffer)) != -1) out.write(buffer,0,leidos);
            out.flush();
        } finally {
            try { in.close(); } catch (Exception ignored) {}
            try { out.close(); } catch (Exception ignored) {}
        }
    }

    boolean tieneColumna(SQLiteDatabase base,String tabla,String columna) {
        Cursor c = base.rawQuery("PRAGMA table_info(" + tabla + ")",null);
        boolean encontrada = false;
        while (c.moveToNext()) {
            if (columna.equals(c.getString(1))) {
                encontrada = true;
                break;
            }
        }
        c.close();
        return encontrada;
    }

    void validarRespaldo(java.io.File archivo) throws Exception {
        SQLiteDatabase prueba = SQLiteDatabase.openDatabase(
            archivo.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);
        try {
            Cursor version = prueba.rawQuery("PRAGMA user_version",null);
            int v = version.moveToFirst() ? version.getInt(0) : 0;
            version.close();
            // Acepta respaldos desde la versión 3 hasta la versión actual (7).
            // SQLiteOpenHelper ejecutará las migraciones pendientes al abrir la base restaurada.
            if (v < 3 || v > 7) throw new Exception("La versión de esta copia no es compatible con esta versión de Mi Finanzas.");
            String[][] requeridas = {
                {"productos","id","nombre","stock","costo_usd","costo_cup","venta_usd","venta_cup"},
                {"compras","id","producto_id","producto","cantidad","moneda","costo_unitario","total","fecha"},
                {"ventas","id","producto_id","producto","cantidad","moneda","precio_unitario","costo_unitario","ganancia","garantia_dias","fecha","fecha_vencimiento"}
            };
            for (String[] tabla : requeridas) {
                Cursor existe = prueba.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                    new String[]{tabla[0]});
                boolean esta = existe.moveToFirst();
                existe.close();
                if (!esta) throw new Exception("El archivo no contiene la tabla " + tabla[0] + ".");
                for (int i=1;i<tabla.length;i++) {
                    if (!tieneColumna(prueba,tabla[0],tabla[i]))
                        throw new Exception("La copia de seguridad está incompleta o no es compatible.");
                }
            }
            if (v >= 4 && !tieneColumna(prueba,"ventas","cliente"))
                throw new Exception("La copia no contiene el campo de cliente.");
        } finally {
            prueba.close();
        }
    }

    void importarRespaldo(android.net.Uri uri) {
        java.io.File temporal = new java.io.File(getCacheDir(),"respaldo_importar.db");
        java.io.File seguridad = new java.io.File(getCacheDir(),"inventario_antes_importar.db");
        java.io.File destino = getDatabasePath("inventario.db");
        boolean copiaSeguridadCreada = false;
        try {
            java.io.InputStream entrada = getContentResolver().openInputStream(uri);
            if (entrada == null) throw new java.io.IOException("No se pudo leer el archivo seleccionado.");
            java.io.FileOutputStream salida = new java.io.FileOutputStream(temporal);
            try {
                byte[] buffer = new byte[8192];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) salida.write(buffer,0,leidos);
                salida.flush();
            } finally {
                try { entrada.close(); } catch (Exception ignored) {}
                try { salida.close(); } catch (Exception ignored) {}
            }

            validarRespaldo(temporal);

            SQLiteDatabase actual = db.getWritableDatabase();
            Cursor checkpoint = actual.rawQuery("PRAGMA wal_checkpoint(FULL)",null);
            checkpoint.close();
            db.close();

            copiarArchivo(destino,seguridad);
            copiaSeguridadCreada = true;
            new java.io.File(destino.getAbsolutePath()+"-wal").delete();
            new java.io.File(destino.getAbsolutePath()+"-shm").delete();
            copiarArchivo(temporal,destino);

            db.getWritableDatabase();
            WarrantyNotifications.scheduleAll(this);
            Toast.makeText(this,"Copia de seguridad restaurada correctamente.",Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            try {
                db.close();
                if (copiaSeguridadCreada && seguridad.exists()) {
                    copiarArchivo(seguridad,destino);
                    new java.io.File(destino.getAbsolutePath()+"-wal").delete();
                    new java.io.File(destino.getAbsolutePath()+"-shm").delete();
                }
                db.getWritableDatabase();
                WarrantyNotifications.scheduleAll(this);
            } catch (Exception restauracion) {
                Toast.makeText(this,"Error al restaurar. No abras ni modifiques la aplicación y solicita ayuda.",Toast.LENGTH_LONG).show();
                temporal.delete();
                seguridad.delete();
                return;
            }
            Toast.makeText(this,"No se pudo importar la copia: "+e.getMessage(),Toast.LENGTH_LONG).show();
        } finally {
            temporal.delete();
            seguridad.delete();
        }
    }


    String fechaActualAhorro() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.getDefault()).format(new java.util.Date());
    }
    void registrarAportesAutomaticos(SQLiteDatabase base,long ventaId,double ganancia,String moneda,String fecha) {
        if(ganancia<=0)return;
        Cursor fondos=base.rawQuery("SELECT id,porcentaje FROM ahorro_fondos WHERE activo=1 AND moneda=? AND porcentaje>0",new String[]{moneda});
        try { while(fondos.moveToNext()) {
            double aporte=ganancia*fondos.getDouble(1)/100.0;if(aporte<=0)continue;
            ContentValues m=new ContentValues();m.put("fondo_id",fondos.getInt(0));m.put("tipo","APORTE");m.put("importe",aporte);m.put("moneda",moneda);m.put("venta_id",ventaId);m.put("fecha",fecha);m.put("nota","Aporte automático de la ganancia de una venta");base.insertOrThrow("ahorro_movimientos",null,m);
        }} finally {fondos.close();}
    }
    void mostrarAhorros() {
        enInicio=false;ScrollView scroll=new ScrollView(this);LinearLayout lista=new LinearLayout(this);lista.setOrientation(1);lista.setPadding(18,20,18,24);lista.setBackgroundColor(Color.rgb(11,17,32));scroll.addView(lista);setContentView(scroll);
        TextView t=new TextView(this);t.setText("◈  FONDOS DE AHORRO");t.setTextSize(23);t.setTypeface(null,Typeface.BOLD);t.setTextColor(Color.rgb(96,165,250));t.setGravity(Gravity.CENTER);t.setPadding(0,4,0,8);lista.addView(t);
        TextView st=new TextView(this);st.setText("Tus metas, tus planes y tu progreso");st.setTextColor(Color.rgb(160,178,205));st.setGravity(Gravity.CENTER);st.setPadding(0,0,0,18);lista.addView(st);
        agregarBotonEnLista(lista,"＋ Crear nuevo fondo",()->editarFondoAhorro(-1,"",0,"USD",10));
        Cursor c=db.getReadableDatabase().rawQuery("SELECT f.id,f.nombre,f.meta,f.moneda,f.porcentaje,f.activo,(SELECT COALESCE(SUM(CASE WHEN m.tipo='APORTE' THEN m.importe ELSE -m.importe END),0) FROM ahorro_movimientos m WHERE m.fondo_id=f.id) FROM ahorro_fondos f ORDER BY f.activo DESC,f.id DESC",null);
        boolean hay=false;while(c.moveToNext()){hay=true;int id=c.getInt(0);String n=c.getString(1),mon=c.getString(3);double meta=c.getDouble(2),por=c.getDouble(4),saldo=c.getDouble(6);boolean activo=c.getInt(5)==1;
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(17,16,17,16);card.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),18,Color.rgb(51,65,85)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,8,0,12);lista.addView(card,cp);
            TextView name=new TextView(this);name.setText(n+(activo?"":"  •  PAUSADO"));name.setTextSize(19);name.setTypeface(null,Typeface.BOLD);name.setTextColor(Color.WHITE);card.addView(name);
            TextView amount=new TextView(this);amount.setText(dinero(saldo)+" / "+dinero(meta)+" "+mon);amount.setTextSize(17);amount.setTextColor(Color.rgb(96,165,250));amount.setPadding(0,8,0,4);card.addView(amount);
            android.widget.ProgressBar bar=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress((int)Math.max(0,Math.min(100,meta>0?saldo*100/meta:0)));card.addView(bar,new LinearLayout.LayoutParams(-1,12));
            TextView detail=new TextView(this);detail.setText("Progreso: "+dinero(meta>0?Math.max(0,Math.min(100,saldo*100/meta)):0)+"%  •  Restante: "+dinero(Math.max(0,meta-saldo))+" "+mon+"\nAporte automático: "+dinero(por)+"% de cada ganancia en "+mon);detail.setTextColor(Color.rgb(148,163,184));detail.setPadding(0,9,0,8);card.addView(detail);
            Button manage=new Button(this);manage.setText("Administrar fondo");manage.setAllCaps(false);manage.setOnClickListener(v->opcionesFondoAhorro(id,n,meta,mon,por,activo));card.addView(manage);
        }c.close();
        if(!hay){TextView empty=new TextView(this);empty.setText("Todavía no tienes metas de ahorro. Crea tu primer fondo, define una meta y el porcentaje que deseas separar de tus ganancias.");empty.setTextColor(Color.rgb(74,91,113));empty.setPadding(12,24,12,24);lista.addView(empty);}
        agregarBotonEnLista(lista,"Volver al inicio",this::mostrarInicio);aplicarTema(scroll);
    }
    void opcionesFondoAhorro(int id,String nombre,double meta,String moneda,double porcentaje,boolean activo) {
        String[] ops={"Editar nombre, meta o porcentaje","Registrar aporte manual","Registrar retiro",activo?"Pausar aportes automáticos":"Reactivar aportes automáticos","Ver movimientos","Eliminar fondo"};
        new AlertDialog.Builder(this).setTitle(nombre).setItems(ops,(d,pos)->{
            if(pos==0)editarFondoAhorro(id,nombre,meta,moneda,porcentaje);
            if(pos==1)movimientoAhorro(id,moneda,"APORTE");if(pos==2)movimientoAhorro(id,moneda,"RETIRO");
            if(pos==3){ContentValues cv=new ContentValues();cv.put("activo",activo?0:1);db.getWritableDatabase().update("ahorro_fondos",cv,"id=?",new String[]{String.valueOf(id)});mostrarAhorros();}
            if(pos==4)verMovimientosAhorro(id,nombre,moneda);
            if(pos==5)new AlertDialog.Builder(this).setTitle("Eliminar fondo").setMessage("Se eliminará esta meta y sus movimientos de ahorro. Las ventas y sus historiales no se modificarán. ¿Continuar?").setPositiveButton("Eliminar",(x,w)->{SQLiteDatabase b=db.getWritableDatabase();b.beginTransaction();try{b.delete("ahorro_movimientos","fondo_id=?",new String[]{String.valueOf(id)});b.delete("ahorro_fondos","id=?",new String[]{String.valueOf(id)});b.setTransactionSuccessful();}finally{b.endTransaction();}mostrarAhorros();}).setNegativeButton("Cancelar",null).show();
        }).show();
    }
    void editarFondoAhorro(int id,String inicial,double metaInicial,String monedaInicial,double porcentajeInicial) {
        LinearLayout f=new LinearLayout(this);f.setOrientation(1);f.setPadding(22,16,22,16);
        EditText nombre=campo("Nombre de la meta (ej. Vacaciones)");nombre.setText(inicial);
        EditText meta=campo("Cantidad que deseas alcanzar");if(metaInicial>0)meta.setText(String.valueOf(metaInicial));
        Spinner moneda=new Spinner(this);moneda.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"USD","CUP"}));moneda.setSelection("CUP".equals(monedaInicial)?1:0);if(id>=0)moneda.setEnabled(false);
        EditText pct=campo("Porcentaje de cada ganancia (0 a 100)");pct.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);pct.setText(String.valueOf(porcentajeInicial));
        
        // Opción de base de cálculo (solo al crear)
        Spinner baseCalculo=new Spinner(this);
        baseCalculo.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{
            "Solo ganancias futuras (desde ahora)",
            "Incluir ganancias acumuladas hasta hoy"
        }));
        
        agregarEtiquetaFormulario(f,"NOMBRE DE LA META");f.addView(nombre);
        agregarEtiquetaFormulario(f,"OBJETIVO DE AHORRO");f.addView(meta);
        agregarEtiquetaFormulario(f,"MONEDA");f.addView(moneda);
        agregarEtiquetaFormulario(f,"PORCENTAJE AUTOMÁTICO DE GANANCIAS");f.addView(pct);
        if(id<0){
            agregarEtiquetaFormulario(f,"BASE DEL CÁLCULO");
            f.addView(baseCalculo);
            TextView ayuda=new TextView(this);
            ayuda.setText("• Futuras: el % se aplica solo a las ganancias de ventas nuevas.\n• Acumuladas: además se calcula el % sobre tu ganancia total actual y se aporta ahora como saldo inicial.");
            ayuda.setTextSize(12);ayuda.setTextColor(Color.rgb(148,163,184));ayuda.setPadding(0,dp(8),0,0);
            f.addView(ayuda);
        }
        
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(id<0?"Crear fondo de ahorro":"Editar fondo de ahorro").setView(f).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{
            String n=nombre.getText().toString().trim();double m,p;if(n.isEmpty()){nombre.setError("Escribe un nombre para la meta");return;}
            try{m=numero(meta);p=numero(pct);if(m<=0||p<0||p>100)throw new Exception();}catch(Exception e){Toast.makeText(this,"Introduce una meta mayor que cero y un porcentaje entre 0 y 100.",Toast.LENGTH_LONG).show();return;}
            String mon=moneda.getSelectedItem().toString();SQLiteDatabase b=db.getWritableDatabase();double otros=0;Cursor sum=b.rawQuery("SELECT COALESCE(SUM(porcentaje),0) FROM ahorro_fondos WHERE activo=1 AND moneda=? AND id<>?",new String[]{mon,String.valueOf(id)});if(sum.moveToFirst())otros=sum.getDouble(0);sum.close();
            if(otros+p>100.000001){Toast.makeText(this,"Los porcentajes activos en "+mon+" suman "+dinero(otros+p)+"%. El máximo conjunto es 100%. Reduce otro fondo o pausa alguno.",Toast.LENGTH_LONG).show();return;}
            
            ContentValues cv=new ContentValues();cv.put("nombre",n);cv.put("meta",m);cv.put("moneda",mon);cv.put("porcentaje",p);
            if(id<0){
                cv.put("activo",1);cv.put("fecha_creacion",fechaActualAhorro());
                long nuevoId=b.insert("ahorro_fondos",null,cv);
                
                // Si eligió incluir ganancias acumuladas, crear aporte inicial
                if(baseCalculo.getSelectedItemPosition()==1 && p>0 && nuevoId>0){
                    double ganAcum=sumar(b,"SELECT COALESCE(SUM(ganancia),0) FROM ventas WHERE moneda='"+mon+"'");
                    double aporteInicial=ganAcum*p/100.0;
                    if(aporteInicial>0){
                        ContentValues mov=new ContentValues();
                        mov.put("fondo_id",nuevoId);
                        mov.put("tipo","APORTE");
                        mov.put("importe",aporteInicial);
                        mov.put("moneda",mon);
                        mov.put("fecha",fechaActualAhorro());
                        mov.put("nota","Aporte inicial: "+dinero(p)+"% de ganancia acumulada ("+dinero(ganAcum)+" "+mon+")");
                        b.insert("ahorro_movimientos",null,mov);
                        Toast.makeText(this,"Fondo creado. Aporte inicial: "+dinero(aporteInicial)+" "+mon,Toast.LENGTH_LONG).show();
                    }
                }
            } else {
                b.update("ahorro_fondos",cv,"id=?",new String[]{String.valueOf(id)});
            }
            dialog.dismiss();mostrarAhorros();
        }));dialog.show();aplicarTema(dialog.getWindow().getDecorView());
    }
    void movimientoAhorro(int id,String moneda,String tipo) {
        EditText importe=campo(tipo.equals("APORTE")?"Cantidad que deseas aportar":"Cantidad que deseas retirar");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(tipo.equals("APORTE")?"Aporte manual":"Retiro del fondo").setView(importe).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{double valor;try{valor=numero(importe);if(valor<=0)throw new Exception();}catch(Exception e){importe.setError("Introduce una cantidad válida");return;}
            SQLiteDatabase b=db.getWritableDatabase();if(tipo.equals("RETIRO")){double saldo=saldoFondoAhorro(b,id);if(valor>saldo){importe.setError("El retiro supera el saldo disponible: "+dinero(saldo)+" "+moneda);return;}}
            ContentValues cv=new ContentValues();cv.put("fondo_id",id);cv.put("tipo",tipo);cv.put("importe",valor);cv.put("moneda",moneda);cv.put("fecha",fechaActualAhorro());cv.put("nota",tipo.equals("APORTE")?"Aporte manual":"Retiro manual");b.insert("ahorro_movimientos",null,cv);dialog.dismiss();mostrarAhorros();
        }));dialog.show();aplicarTema(dialog.getWindow().getDecorView());
    }
    double saldoFondoAhorro(SQLiteDatabase b,int id){Cursor c=b.rawQuery("SELECT COALESCE(SUM(CASE WHEN tipo='APORTE' THEN importe ELSE -importe END),0) FROM ahorro_movimientos WHERE fondo_id=?",new String[]{String.valueOf(id)});double saldo=c.moveToFirst()?c.getDouble(0):0;c.close();return saldo;}
    void verMovimientosAhorro(int id,String nombre,String moneda) {
        StringBuilder detalle=new StringBuilder();Cursor c=db.getReadableDatabase().rawQuery("SELECT tipo,importe,fecha,nota FROM ahorro_movimientos WHERE fondo_id=? ORDER BY id DESC",new String[]{String.valueOf(id)});
        while(c.moveToNext())detalle.append(c.getString(0).equals("APORTE")?"+":"-").append(dinero(c.getDouble(1))).append(" ").append(moneda).append(" • ").append(c.getString(2)).append("\n").append(c.getString(3)).append("\n\n");c.close();
        new AlertDialog.Builder(this).setTitle("Movimientos: "+nombre).setMessage(detalle.length()==0?"Todavía no hay movimientos.":detalle.toString()).setPositiveButton("Cerrar",null).show();
    }

    void aviso() {
        Toast.makeText(this, "Este módulo se desarrollará próximamente",
            Toast.LENGTH_SHORT).show();
    }

    void mostrarInventario() {
        enInicio = false;
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(1);
        lista.setPadding(20,20,20,20);
        lista.setBackgroundColor(Color.rgb(11,17,32));
        scroll.addView(lista);
        setContentView(scroll);

        TextView titulo = new TextView(this);
        titulo.setText("INVENTARIO");
        titulo.setTextSize(23);
        titulo.setTypeface(null,Typeface.BOLD);
        titulo.setTextColor(Color.rgb(96,165,250));
        titulo.setGravity(Gravity.CENTER);
        lista.addView(titulo);

        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id,nombre,stock,costo_usd,costo_cup,venta_usd,venta_cup FROM productos WHERE activo=1 ORDER BY nombre",
            null);

        if (c.getCount() == 0) {
            TextView vacio = new TextView(this);
            vacio.setText("Todavía no hay productos registrados.");
            vacio.setTextSize(16);
            vacio.setPadding(0,25,0,10);
            lista.addView(vacio);
        }

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String nombre = c.getString(1);
            int stock = c.getInt(2);
            String detalle = "Existencias: " + stock
                + "\nCosto USD: " + c.getDouble(3)
                + " | Costo CUP: " + c.getDouble(4)
                + "\nVenta USD: " + c.getDouble(5)
                + " | Venta CUP: " + c.getDouble(6);

            TextView item = new TextView(this);
            item.setText(nombre + "\n" + detalle);
            item.setTextSize(15);
            item.setTextColor(Color.rgb(225,234,248));
            item.setPadding(15,15,15,15);
            item.setBackground(fondoTarjetaColor(Color.rgb(30,41,59),16,Color.rgb(51,65,85)));
            item.setOnClickListener(v -> opcionesProducto(id));

            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                -1,-2);
            p.setMargins(0,12,0,4);
            lista.addView(item,p);

        }
        c.close();

        Button volver = new Button(this);
        volver.setText("Volver al inicio");
        volver.setAllCaps(false);
        volver.setOnClickListener(v -> mostrarInicio());
        lista.addView(volver);
    
        aplicarTema(scroll);
    }

    void mostrarNotas() {
        enInicio=false;ScrollView scroll=new ScrollView(this);LinearLayout lista=new LinearLayout(this);lista.setOrientation(1);lista.setPadding(20,20,20,20);scroll.addView(lista);setContentView(scroll);
        TextView titulo=new TextView(this);titulo.setText("MIS NOTAS");titulo.setTextSize(23);titulo.setTypeface(null,Typeface.BOLD);titulo.setGravity(Gravity.CENTER);lista.addView(titulo);
        Button nueva=new Button(this);nueva.setText("＋ Nueva nota");nueva.setOnClickListener(v -> editarNota(-1,"",""));lista.addView(nueva);
        Cursor c=db.getReadableDatabase().rawQuery("SELECT id,titulo,contenido,fecha FROM notas ORDER BY id DESC",null);
        if(!c.moveToFirst()){TextView vacio=new TextView(this);vacio.setText("Todavía no tienes notas.");lista.addView(vacio);}
        else do{int id=c.getInt(0);String t=c.getString(1),body=c.getString(2),fecha=c.getString(3);TextView item=new TextView(this);item.setText(t+"\n"+body+"\n"+fecha);item.setPadding(16,16,16,16);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,8);lista.addView(item,p);
            item.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(t).setItems(new String[]{"Editar","Eliminar","Cancelar"},(dlg,pos)->{if(pos==0)editarNota(id,t,body);if(pos==1)new AlertDialog.Builder(this).setMessage("¿Eliminar esta nota?").setPositiveButton("Eliminar",(x,w)->{db.getWritableDatabase().delete("notas","id=?",new String[]{String.valueOf(id)});mostrarNotas();}).setNegativeButton("Cancelar",null).show();}).show());
        }while(c.moveToNext());c.close();
        Button volver=new Button(this);volver.setText("Volver al inicio");volver.setOnClickListener(v->mostrarInicio());lista.addView(volver);aplicarTema(scroll);
    }

    void editarNota(int id,String tituloInicial,String contenidoInicial) {
        LinearLayout campos=new LinearLayout(this);campos.setOrientation(1);campos.setPadding(22,18,22,18);
        EditText titulo=campo("Título de la nota");titulo.setText(tituloInicial);
        EditText contenido=new EditText(this);contenido.setHint("Escribe tu nota aquí");contenido.setText(contenidoInicial);contenido.setMinLines(5);contenido.setGravity(Gravity.TOP);
        campos.addView(titulo);campos.addView(contenido);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(id<0?"Nueva nota":"Editar nota").setView(campos).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).create();
        dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{String t=titulo.getText().toString().trim(),body=contenido.getText().toString().trim();if(t.isEmpty()){titulo.setError("Escribe un título");return;}
            ContentValues cv=new ContentValues();cv.put("titulo",t);cv.put("contenido",body);cv.put("fecha",new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.getDefault()).format(new java.util.Date()));
            if(id<0)db.getWritableDatabase().insert("notas",null,cv);else db.getWritableDatabase().update("notas",cv,"id=?",new String[]{String.valueOf(id)});dialog.dismiss();mostrarNotas();}));
        dialog.show();aplicarTema(dialog.getWindow().getDecorView());
    }

    void formulario(Cursor producto) {
        boolean editar = producto != null;
        int id = editar ? producto.getInt(0) : -1;

        LinearLayout campos = new LinearLayout(this);
        campos.setOrientation(1);
        campos.setPadding(22,18,22,18);

        EditText nombre = campo("Nombre del producto");
        EditText stock = campo("Cantidad inicial");
        EditText costoUsd = campo("Costo por unidad en USD");
        EditText costoCup = campo("Costo por unidad en CUP");
        EditText ventaUsd = campo("Precio de venta por unidad en USD");
        EditText ventaCup = campo("Precio de venta por unidad en CUP");

        campos.addView(nombre);
        campos.addView(stock);
        campos.addView(costoUsd);
        campos.addView(costoCup);
        campos.addView(ventaUsd);
        campos.addView(ventaCup);

        if (editar) {
            nombre.setText(producto.getString(1));
            stock.setText(producto.getString(2));
            costoUsd.setText(producto.getString(3));
            costoCup.setText(producto.getString(4));
            ventaUsd.setText(producto.getString(5));
            ventaCup.setText(producto.getString(6));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(editar ? "Editar producto" : "Nuevo producto")
            .setView(campos)
            .setPositiveButton("Guardar",null)
            .setNegativeButton("Cancelar",null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(-1).setOnClickListener(v -> {
            String n = nombre.getText().toString().trim();
            if (n.isEmpty()) {
                nombre.setError("Escribe el nombre");
                return;
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(stock.getText().toString().trim());
                if (cantidad < 0) throw new Exception();
            } catch (Exception e) {
                stock.setError("Escribe una cantidad válida");
                return;
            }

            try {
                double cu = numero(costoUsd);
                double cc = numero(costoCup);
                double vu = numero(ventaUsd);
                double vc = numero(ventaCup);

                SQLiteDatabase base = db.getWritableDatabase();
                ContentValues valores = new ContentValues();
                valores.put("nombre",n);
                valores.put("stock",cantidad);
                valores.put("costo_usd",cu);
                valores.put("costo_cup",cc);
                valores.put("venta_usd",vu);
                valores.put("venta_cup",vc);

                if (editar) {
                    base.update("productos",valores,"id=?",
                        new String[]{String.valueOf(id)});
                } else {
                    base.insert("productos",null,valores);
                }

                dialog.dismiss();
                mostrarInventario();
                Toast.makeText(this,"Producto guardado",
                    Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(this,"Revisa los precios introducidos",
                    Toast.LENGTH_LONG).show();
            }
        }));
        dialog.show();
        aplicarTema(dialog.getWindow().getDecorView());
    }

    void agregarControlFormulario(LinearLayout contenedor,View control) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,7,0,7);
        contenedor.addView(control,p);
    }

    void agregarEtiquetaFormulario(LinearLayout contenedor,String texto) {
        TextView etiqueta=new TextView(this);
        etiqueta.setText(texto);
        etiqueta.setTextColor(Color.rgb(96,165,250));
        etiqueta.setTextSize(12);
        etiqueta.setTypeface(null,Typeface.BOLD);
        etiqueta.setPadding(2,13,2,3);
        contenedor.addView(etiqueta);
    }

    EditText campo(String pista) {
        EditText e = new EditText(this);
        e.setHint(pista);
        e.setSingleLine(true);
        e.setPadding(14,13,14,13);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,7,0,7);
        e.setLayoutParams(p);
        return e;
    }

    double numero(EditText e) {
        String s = e.getText().toString().trim().replace(",",".");
        return s.isEmpty() ? 0 : Double.parseDouble(s);
    }

    void opcionesProducto(int id) {
        new AlertDialog.Builder(this)
            .setTitle("Producto")
            .setItems(new String[]{"Editar","Eliminar","Cancelar"},
                (dialog,opcion) -> {
                    if (opcion == 0) editarProducto(id);
                    if (opcion == 1) confirmarEliminar(id);
                }).show();
    }

    void editarProducto(int id) {
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id,nombre,stock,costo_usd,costo_cup,venta_usd,venta_cup FROM productos WHERE id=?",
            new String[]{String.valueOf(id)});
        if (c.moveToFirst()) {
            Cursor copia = c;
            formulario(copia);
        } else {
            c.close();
        }
    }

    void confirmarEliminar(int id) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("El producto se ocultará del inventario y dejará de aparecer al registrar nuevas compras o ventas. Sus ventas anteriores, compras y garantías se conservarán. Solo puedes retirarlo cuando no queden existencias.")
            .setPositiveButton("Retirar del inventario",(d,w) -> {
                SQLiteDatabase base=db.getWritableDatabase();
                Cursor c=base.rawQuery("SELECT stock FROM productos WHERE id=?",
                    new String[]{String.valueOf(id)});
                int stock=c.moveToFirst()?c.getInt(0):-1;
                c.close();
                if(stock!=0){
                    Toast.makeText(this,"Primero debe estar agotado (existencias: "+stock+").",Toast.LENGTH_LONG).show();
                    return;
                }
                ContentValues valores=new ContentValues();
                valores.put("activo",0);
                base.update("productos",valores,"id=?",new String[]{String.valueOf(id)});
                mostrarInventario();
                Toast.makeText(this,"Producto retirado. El historial y las garantías se conservaron.",Toast.LENGTH_LONG).show();
            })
            .setNegativeButton("Cancelar",null)
            .show();
    }

    class DBHelper extends SQLiteOpenHelper {
        DBHelper(Context context) {
            super(context,"inventario.db",null,7);
        }

        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE productos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "stock INTEGER NOT NULL," +
                "costo_usd REAL DEFAULT 0," +
                "costo_cup REAL DEFAULT 0," +
                "venta_usd REAL DEFAULT 0," +
                "venta_cup REAL DEFAULT 0," + "activo INTEGER NOT NULL DEFAULT 1)");
       db.execSQL("CREATE TABLE compras (" +
    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
    "producto_id INTEGER NOT NULL," +
    "producto TEXT NOT NULL," +
    "cantidad INTEGER NOT NULL," +
    "moneda TEXT NOT NULL," +
    "costo_unitario REAL NOT NULL," +
    "total REAL NOT NULL," +
    "fecha TEXT NOT NULL," +
    "compra_usd REAL DEFAULT 0," + "compra_cup REAL DEFAULT 0," +
    "venta_usd REAL DEFAULT 0," + "venta_cup REAL DEFAULT 0)");
       db.execSQL("CREATE TABLE ventas (" +
           "id INTEGER PRIMARY KEY AUTOINCREMENT," +
           "producto_id INTEGER NOT NULL," +
           "producto TEXT NOT NULL," +
           "cliente TEXT DEFAULT ''," +
           "cantidad INTEGER NOT NULL," +
           "moneda TEXT NOT NULL," +
           "precio_unitario REAL NOT NULL," +
           "costo_unitario REAL NOT NULL," +
           "ganancia REAL NOT NULL," +
           "garantia_dias INTEGER NOT NULL," +
           "fecha TEXT NOT NULL," +
           "fecha_vencimiento TEXT NOT NULL)");
            db.execSQL("CREATE TABLE notas (id INTEGER PRIMARY KEY AUTOINCREMENT,titulo TEXT NOT NULL,contenido TEXT NOT NULL,fecha TEXT NOT NULL)");
            db.execSQL("CREATE TABLE ahorro_fondos (id INTEGER PRIMARY KEY AUTOINCREMENT,nombre TEXT NOT NULL,meta REAL NOT NULL,moneda TEXT NOT NULL,porcentaje REAL NOT NULL DEFAULT 0,activo INTEGER NOT NULL DEFAULT 1,fecha_creacion TEXT NOT NULL)");
            db.execSQL("CREATE TABLE ahorro_movimientos (id INTEGER PRIMARY KEY AUTOINCREMENT,fondo_id INTEGER NOT NULL,tipo TEXT NOT NULL,importe REAL NOT NULL,moneda TEXT NOT NULL,venta_id INTEGER DEFAULT NULL,fecha TEXT NOT NULL,nota TEXT DEFAULT '')");
        }

        public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
            if (oldVersion < 2) {
                db.execSQL("CREATE TABLE compras (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "producto_id INTEGER NOT NULL," +
                    "producto TEXT NOT NULL," +
                    "cantidad INTEGER NOT NULL," +
                    "moneda TEXT NOT NULL," +
                    "costo_unitario REAL NOT NULL," +
                    "total REAL NOT NULL," +
                    "fecha TEXT NOT NULL)");
            }
            if (oldVersion < 3) {
                db.execSQL("CREATE TABLE ventas (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "producto_id INTEGER NOT NULL," +
                    "producto TEXT NOT NULL," +
                    "cantidad INTEGER NOT NULL," +
                    "moneda TEXT NOT NULL," +
                    "precio_unitario REAL NOT NULL," +
                    "costo_unitario REAL NOT NULL," +
                    "ganancia REAL NOT NULL," +
                    "garantia_dias INTEGER NOT NULL," +
                    "fecha TEXT NOT NULL," +
                    "fecha_vencimiento TEXT NOT NULL)");
            }
            if (oldVersion < 4) {
                db.execSQL("ALTER TABLE ventas ADD COLUMN cliente TEXT DEFAULT ''");
            }
            if (oldVersion < 5) {
                db.execSQL("ALTER TABLE compras ADD COLUMN compra_usd REAL DEFAULT 0");
                db.execSQL("ALTER TABLE compras ADD COLUMN compra_cup REAL DEFAULT 0");
                db.execSQL("ALTER TABLE compras ADD COLUMN venta_usd REAL DEFAULT 0");
                db.execSQL("ALTER TABLE compras ADD COLUMN venta_cup REAL DEFAULT 0");
                db.execSQL("CREATE TABLE notas (id INTEGER PRIMARY KEY AUTOINCREMENT,titulo TEXT NOT NULL,contenido TEXT NOT NULL,fecha TEXT NOT NULL)");
            }
            if (oldVersion < 6) {
                db.execSQL("ALTER TABLE productos ADD COLUMN activo INTEGER NOT NULL DEFAULT 1");
            }
            if (oldVersion < 7) {
                db.execSQL("CREATE TABLE ahorro_fondos (id INTEGER PRIMARY KEY AUTOINCREMENT,nombre TEXT NOT NULL,meta REAL NOT NULL,moneda TEXT NOT NULL,porcentaje REAL NOT NULL DEFAULT 0,activo INTEGER NOT NULL DEFAULT 1,fecha_creacion TEXT NOT NULL)");
                db.execSQL("CREATE TABLE ahorro_movimientos (id INTEGER PRIMARY KEY AUTOINCREMENT,fondo_id INTEGER NOT NULL,tipo TEXT NOT NULL,importe REAL NOT NULL,moneda TEXT NOT NULL,venta_id INTEGER DEFAULT NULL,fecha TEXT NOT NULL,nota TEXT DEFAULT '')");
            }
        }
    }
}
