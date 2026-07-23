package com.ulp.presupuesto_app.ui.login;

import android.app.Application;
import android.util.Log;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.models.SolicitudLoginDto;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends AndroidViewModel {
    private static final String TAG = "LoginViewModel";

    private  MutableLiveData<Boolean> loginExitoso;
    private  MutableLiveData<String> codigoErrorHttpServidor;
    private  MutableLiveData<String> codigoErrorHttpCliente;
    private  MutableLiveData<String> mensajeErrorGenerico;
    private  MutableLiveData<String> advertenciaEmail;
    private  MutableLiveData<String> advertenciaContrasenia;
    private MutableLiveData<Boolean> cargando;


    public LoginViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getLoginExitoso() {
        if (loginExitoso == null) {
            loginExitoso = new MutableLiveData<>();
        }
        return loginExitoso; }
    public LiveData<String> getCodigoErrorHttpServidor() {
        if (codigoErrorHttpServidor == null) {
            codigoErrorHttpServidor = new MutableLiveData<>();
        }
        return codigoErrorHttpServidor; }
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
    public LiveData<Boolean> getCargando() {
        if (cargando == null) {
            cargando = new MutableLiveData<>();
        }
        return cargando;
    }

    public void login(String correo, String contrasenia) {
        //Validaciones del front prevenir gasto de reccursos al servidor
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
        SolicitudLoginDto request = new SolicitudLoginDto(correo, contrasenia);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        Call<String> call = servicio.login(request);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargando.postValue(false);
                if (response.isSuccessful()) {
                    String token = response.body();
                    ApiClient.guardarToken(getApplication(), token);
                    loginExitoso.postValue(true);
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
                mensajeErrorGenerico.postValue("Error al iniciar sesión: no hay conexión.");
                Log.e(TAG, "Fallo al iniciar sesión", t);
            }
        });
    }

    public void loginRapido(){
        String correo = "p@test.com";
        String contrasenia = "123456";
        SolicitudLoginDto request = new SolicitudLoginDto(correo, contrasenia);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        Call<String> call = servicio.login(request);
        cargando.setValue(true);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargando.postValue(false);
                if (response.isSuccessful()) {
                    String token = response.body();
                    ApiClient.guardarToken(getApplication(), token);
                    loginExitoso.postValue(true);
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
                mensajeErrorGenerico.postValue("Error al iniciar sesión: no hay conexión.");
                Log.e(TAG, "Fallo en login rápido", t);
            }
        });
    }
}