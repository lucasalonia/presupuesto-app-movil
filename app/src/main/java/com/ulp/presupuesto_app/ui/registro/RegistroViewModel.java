package com.ulp.presupuesto_app.ui.registro;

import android.app.Application;
import android.util.Log;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.models.Usuario;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroViewModel extends AndroidViewModel {
    private static final String TAG = "RegistroViewModel";
    private MutableLiveData<Boolean> registroExitoso;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<String> advertenciaEmail;
    private MutableLiveData<String> advertenciaContrasenia;
    private MutableLiveData<String> advertenciaNickname;
    private MutableLiveData<Boolean> cargando;

    public RegistroViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getRegistroExitoso() {
        if (registroExitoso == null) {
            registroExitoso = new MutableLiveData<>();
        }
        return registroExitoso;
    }
    public LiveData<String> getCodigoErrorHttpServidor() {
        if (codigoErrorHttpServidor == null) {
            codigoErrorHttpServidor = new MutableLiveData<>();
        }
        return codigoErrorHttpServidor;
    }
    public LiveData<String> getMensajeErrorGenerico() {
        if (mensajeErrorGenerico == null) {
            mensajeErrorGenerico = new MutableLiveData<>();
        }
        return mensajeErrorGenerico;
    }
    public LiveData<String> getCodigoErrorHttpCliente() {
        if (codigoErrorHttpCliente == null) {
            codigoErrorHttpCliente = new MutableLiveData<>();
        }
        return codigoErrorHttpCliente;
    }
    public LiveData<Boolean> getCargando() {
        if (cargando == null) {
            cargando = new MutableLiveData<>();
        }
        return cargando;
    }
    public LiveData<String> getAdvertenciaEmail() {
        if (advertenciaEmail == null) {
            advertenciaEmail = new MutableLiveData<>();
        }
        return advertenciaEmail;
    }
    public LiveData<String> getAdvertenciaContrasenia() {
        if (advertenciaContrasenia == null) {
            advertenciaContrasenia = new MutableLiveData<>();
        }
        return advertenciaContrasenia;
    }
    public LiveData<String> getAdvertenciaNickname() {
        if (advertenciaNickname == null) {
            advertenciaNickname = new MutableLiveData<>();
        }
        return advertenciaNickname;
    }

    public void registrar(String nickname, String correo, String contrasenia) {
        if (nickname.isEmpty()) {
            advertenciaNickname.setValue("Debe ingresar un nickname");
            return;
        }
        if (correo.isEmpty() ) {
            advertenciaEmail.setValue("Debe ingresar un correo");
            return;
        }else if(!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            advertenciaEmail.setValue("Formato no valido");
            return;
        }
        if (contrasenia.isEmpty()) {
            advertenciaContrasenia.setValue("Debe ingresar una contraseña");
            return;
        }
        cargando.setValue(true);

        Usuario usuario = new Usuario(nickname, correo, contrasenia);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        Call<String> call = servicio.registro(usuario);

        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargando.postValue(false);
                if (response.isSuccessful()) {
                    registroExitoso.postValue(true);
                }else{
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code()+" "+mensaje);
                        }
                        if (response.code() == 401 ) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }else {
                            codigoErrorHttpCliente.postValue(response.code()+" "+mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            @Override
            public void onFailure(Call<String> call, Throwable t) {
                cargando.postValue(false);
                mensajeErrorGenerico.postValue("Error al registrarse: no hay conexión.");
                Log.e(TAG, "Fallo al registrar usuario", t);
            }
        });


    }

}
