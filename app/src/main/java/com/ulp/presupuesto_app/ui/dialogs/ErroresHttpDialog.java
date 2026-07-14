package com.ulp.presupuesto_app.ui.dialogs;

import android.app.Activity;
import android.app.AlertDialog;

public class ErroresHttpDialog {

    private static void construirDialogo(Activity activity, String mensaje) {
        new AlertDialog.Builder(activity)
                .setTitle("Error ")
                .setMessage(mensaje)
                .setPositiveButton("Aceptar", null)
                .show();
    }

    public static void mostarDialogCliente(Activity activity, String mensaje) {{
            construirDialogo(activity, mensaje);
        }
    }

    public static void mostarDialogServidor(Activity activity, String mensaje) {{
            construirDialogo(activity, mensaje);
        }
    }
}
