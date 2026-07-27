package com.ulp.presupuesto_app.ui.dialogs;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import com.google.android.material.textfield.TextInputEditText;
import com.ulp.presupuesto_app.R;

public class EditarDescripcionDialog {

    public interface OnDescripcionGuardadaListener {
        void onDescripcionGuardada(String nuevaDescripcion);
    }

    public static void mostrar(Context context, LayoutInflater inflater, String descripcionActual, OnDescripcionGuardadaListener listener) {
        View dialogView = inflater.inflate(R.layout.dialog_editar_descripcion, null);
        TextInputEditText etDescripcion = dialogView.findViewById(R.id.etEditarDescripcion);
        etDescripcion.setText(descripcionActual);

        new AlertDialog.Builder(context)
                .setTitle("Editar descripción")
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevaDescripcion = etDescripcion.getText() != null ? etDescripcion.getText().toString().trim() : "";
                    listener.onDescripcionGuardada(nuevaDescripcion);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
