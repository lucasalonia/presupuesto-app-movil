package com.ulp.presupuesto_app.ui.dialogs;

import android.app.DatePickerDialog;
import android.content.Context;
import android.widget.TextView;

import com.ulp.presupuesto_app.R;

import java.util.Calendar;
import java.util.Locale;

public class SelectorFechaDialog {

    public interface OnFechaSeleccionadaListener {
        void onFechaSeleccionada(String fechaIso);
    }

    public static void mostrar(Context context, TextView tvFecha, OnFechaSeleccionadaListener listener) {
        Calendar calendario = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(context, (view, anio, mes, dia) -> {
            String fechaMostrar = String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes + 1, anio);
            String fechaIso = String.format(Locale.getDefault(), "%04d-%02d-%02dT00:00:00", anio, mes + 1, dia);

            tvFecha.setText(fechaMostrar);
            tvFecha.setTextColor(context.getResources().getColor(R.color.text_primary));

            listener.onFechaSeleccionada(fechaIso);
        }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));

        dialog.show();
    }
}
