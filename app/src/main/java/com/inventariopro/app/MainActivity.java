package com.inventariopro.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;

public class MainActivity extends Activity {

    LinearLayout principal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        principal = new LinearLayout(this);
        principal.setOrientation(LinearLayout.VERTICAL);
        principal.setPadding(24, 30, 24, 30);
        principal.setBackgroundColor(Color.rgb(245, 247, 250));

        scroll.addView(principal);
        setContentView(scroll);

        TextView titulo = new TextView(this);
        titulo.setText("MI INVENTARIO PRO");
        titulo.setTextSize(25);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.rgb(25, 45, 75));
        titulo.setGravity(Gravity.CENTER);
        principal.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Control de inventario, ventas y ganancias");
        subtitulo.setTextSize(14);
        subtitulo.setGravity(Gravity.CENTER);
        subtitulo.setTextColor(Color.DKGRAY);
        subtitulo.setPadding(0, 8, 0, 25);
        principal.addView(subtitulo);

        agregarSeccion("RESUMEN GENERAL");
        agregarTarjeta("Capital invertido", "USD: 0.00     CUP: 0.00");
        agregarTarjeta("Ganancias acumuladas", "USD: 0.00     CUP: 0.00");
        agregarTarjeta("Productos en inventario", "0 productos");

        agregarSeccion("GESTIÓN");
        agregarBoton("Registrar producto");
        agregarBoton("Registrar compra");
        agregarBoton("Registrar venta");
        agregarBoton("Historial de ventas");

        agregarSeccion("CONTROL");
        agregarBoton("Garantías");
        agregarBoton("Inversión y rentabilidad");
        agregarBoton("Exportar y respaldar datos");
    }

    private void agregarSeccion(String texto) {
        TextView vista = new TextView(this);
        vista.setText(texto);
        vista.setTextSize(16);
        vista.setTypeface(null, Typeface.BOLD);
        vista.setTextColor(Color.rgb(30, 60, 100));
        vista.setPadding(0, 20, 0, 10);
        principal.addView(vista);
    }

    private void agregarTarjeta(String titulo, String valor) {
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setPadding(18, 15, 18, 15);
        tarjeta.setBackgroundColor(Color.WHITE);

        TextView t = new TextView(this);
        t.setText(titulo);
        t.setTextSize(14);
        t.setTextColor(Color.DKGRAY);

        TextView v = new TextView(this);
        v.setText(valor);
        v.setTextSize(19);
        v.setTypeface(null, Typeface.BOLD);
        v.setTextColor(Color.rgb(20, 90, 75));
        v.setPadding(0, 8, 0, 0);

        tarjeta.addView(t);
        tarjeta.addView(v);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            -1, -2);
        p.setMargins(0, 0, 0, 12);
        principal.addView(tarjeta, p);
    }

    private void agregarBoton(String texto) {
        TextView boton = new TextView(this);
        boton.setText(texto);
        boton.setTextSize(16);
        boton.setTypeface(null, Typeface.BOLD);
        boton.setTextColor(Color.WHITE);
        boton.setGravity(Gravity.CENTER);
        boton.setPadding(15, 18, 15, 18);
        boton.setBackgroundColor(Color.rgb(35, 90, 145));

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            -1, -2);
        p.setMargins(0, 0, 0, 12);
        principal.addView(boton, p);
    }
}
