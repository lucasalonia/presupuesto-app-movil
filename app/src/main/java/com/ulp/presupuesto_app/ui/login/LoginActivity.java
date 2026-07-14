package com.ulp.presupuesto_app.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;


import com.ulp.presupuesto_app.MainActivity;
import com.ulp.presupuesto_app.databinding.ActivityLoginBinding;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;
import com.ulp.presupuesto_app.ui.registro.RegistroActivity;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding b;
    private LoginViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        vm = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(LoginViewModel.class);


        b.tvIrRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(LoginActivity.this, RegistroActivity.class);
                startActivity(i);
                finish();
            }
        });

        b.button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.loginRapido();
            }
        });

        b.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.login(b.etCorreo.getText().toString(), b.etContrasenia.getText().toString());
            }
        });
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

        vm.getCargando().observe(this, cargando -> {
            EsperaDialog.adminDialog(cargando,LoginActivity.this);
        });

        vm.getAdvertenciaEmail().observe(this, mensaje -> {
            b.tvErrorMail.setVisibility(View.VISIBLE);
            b.tvErrorMail.setText(mensaje);

        });
        vm.getAdvertenciaContrasenia().observe(this, mensaje -> {
            b.tvErrorContrasenia.setVisibility(View.VISIBLE);
            b.tvErrorContrasenia.setText(mensaje);

        });

        vm.getLoginExitoso().observe(this, exitoso -> {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        vm.getCodigoErrorHttpCliente().observe(this, mensaje -> {
            ErroresHttpDialog.mostarDialogCliente(LoginActivity.this, mensaje);
        });
        vm.getCodigoErrorHttpServidor().observe(this, mensaje -> {
            ErroresHttpDialog.mostarDialogServidor(LoginActivity.this, mensaje);
        });

        vm.getMensajeErrorGenerico().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(LoginActivity.this, mensaje, Toast.LENGTH_SHORT).show();
            }
        });



    }
}