package com.ulp.presupuesto_app.ui.registro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.ActivityRegistroBinding;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;
import com.ulp.presupuesto_app.ui.login.LoginActivity;

public class RegistroActivity extends AppCompatActivity {
    private ActivityRegistroBinding b;
    private RegistroViewModel vm;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        b = ActivityRegistroBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        vm = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(RegistroViewModel.class);

        b.etCorreo.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    b.tvErrorMail.setVisibility(View.INVISIBLE);

                }
            }
        });
        b.etContrasenia.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    b.tvErrorContrasenia.setVisibility(View.INVISIBLE);

                }
            }
        });
        b.etNickname.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    b.tvErrorNickname.setVisibility(View.INVISIBLE);

                }
            }
        });
        b.tvIrLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RegistroActivity.this, LoginActivity.class);
                startActivity(i);
                finish();
            }
        });

        b.btnRegistero.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.registrar(b.etNickname.getText().toString(), b.etCorreo.getText().toString(), b.etContrasenia.getText().toString());
            }
        });
        vm.getCargando().observe(this, mensaje -> {
            EsperaDialog.adminDialog(mensaje, RegistroActivity.this);
        });
        vm.getRegistroExitoso().observe(this, exitoso -> {
            Intent intent = new Intent(RegistroActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        vm.getAdvertenciaNickname().observe(this, mensaje -> {
            b.tvErrorNickname.setVisibility(View.VISIBLE);
            b.tvErrorNickname.setText(mensaje);
        });
        vm.getAdvertenciaEmail().observe(this, mensaje -> {
            b.tvErrorMail.setVisibility(View.VISIBLE);
            b.tvErrorMail.setText(mensaje);
        });
        vm.getAdvertenciaContrasenia().observe(this, mensaje -> {
            b.tvErrorContrasenia.setVisibility(View.VISIBLE);
            b.tvErrorContrasenia.setText(mensaje);
        });
        vm.getCodigoErrorHttpCliente().observe(this, mensaje -> {
            ErroresHttpDialog.mostarDialogCliente(RegistroActivity.this, mensaje);
        });
        vm.getCodigoErrorHttpServidor().observe(this, mensaje -> {
            ErroresHttpDialog.mostarDialogServidor(RegistroActivity.this, mensaje);
        });
        vm.getMensajeErrorGenerico().observe(this, mensaje -> {
         Toast.makeText(RegistroActivity.this, mensaje, Toast.LENGTH_SHORT).show();

        });
    }

}
