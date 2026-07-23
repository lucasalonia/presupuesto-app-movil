package com.ulp.presupuesto_app.ui.presupuesto;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PresupuestoNuevoViewModel extends AndroidViewModel {
    private static final String TAG = "PresupuestoNuevoViewModel";

    private MutableLiveData<Boolean> presupuestoCreado;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<Boolean> cargandoMutable;
    private MutableLiveData<String> advertenciaNombre;
    private MutableLiveData<String> advertenciaFecha;

    public PresupuestoNuevoViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getPresupuestoCreado() {
        if (presupuestoCreado == null) {
            presupuestoCreado = new MutableLiveData<>();
        }
        return presupuestoCreado;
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
    public LiveData<Boolean> getCargandoMutable() {
        if (cargandoMutable == null) {
            cargandoMutable = new MutableLiveData<>();
        }
        return cargandoMutable;
    }
    public LiveData<String> getAdvertenciaNombre() {
        if (advertenciaNombre == null) {
            advertenciaNombre = new MutableLiveData<>();
        }
        return advertenciaNombre;
    }
    public LiveData<String> getAdvertenciaFecha() {
        if (advertenciaFecha == null) {
            advertenciaFecha = new MutableLiveData<>();
        }
        return advertenciaFecha;
    }

    public void crearPresupuesto(String nombre, String descripcion, String fechaInicio, String fechaFin) {
        if (nombre.isEmpty()) {
            advertenciaNombre.setValue("Debe ingresar un nombre");
            return;
        }
        if (fechaInicio != null && fechaFin != null && fechaFin.compareTo(fechaInicio) < 0) {
            advertenciaFecha.setValue("La fecha fin no puede ser anterior a la fecha inicio");
            return;
        }
        cargandoMutable.setValue(true);

        Presupuesto presupuesto = new Presupuesto();
        presupuesto.setNombre(nombre);
        presupuesto.setDescripcion(descripcion);
        presupuesto.setFechaInicio(fechaInicio);
        presupuesto.setFechaFin(fechaFin);

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<Presupuesto> call = servicio.crearPresupuesto(token, presupuesto);
        call.enqueue(new Callback<Presupuesto>() {
            @Override
            public void onResponse(Call<Presupuesto> call, Response<Presupuesto> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    presupuestoCreado.postValue(true);
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }
                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        } else {
                            codigoErrorHttpCliente.postValue(response.code() + " " + mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<Presupuesto> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al crear el presupuesto: no hay conexión.");
                Log.e(TAG, "Fallo al crear presupuesto", t);
            }
        });
    }
}
