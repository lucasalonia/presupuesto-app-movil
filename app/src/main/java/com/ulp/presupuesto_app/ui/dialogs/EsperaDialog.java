package com.ulp.presupuesto_app.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.widget.ProgressBar;

public class EsperaDialog {

    public static Dialog progressDialog;

    public static void mostrar(Activity activity) {
        if (progressDialog != null && progressDialog.isShowing()) {
            return;
        }

        ProgressBar progressBar = new ProgressBar(activity);
        progressBar.setPadding(50, 50, 50, 50);

        progressDialog = new Dialog(activity);
        progressDialog.setContentView(progressBar);

        if (progressDialog.getWindow() != null) {
            progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        progressDialog.setCancelable(false);

        progressDialog.show();
    }

    public static void ocultar() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }
    public static void adminDialog(boolean cargando,Activity activity){
        if (cargando){
            mostrar(activity);
        }else{
            ocultar();
        }
    }
}