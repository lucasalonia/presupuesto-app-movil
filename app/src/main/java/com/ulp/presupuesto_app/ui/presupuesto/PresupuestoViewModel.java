package com.ulp.presupuesto_app.ui.presupuesto;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.request.ApiClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PresupuestoViewModel extends AndroidViewModel {
    private static final String TAG = "PresupuestoViewModel";
    private MutableLiveData<List<Presupuesto>> presupuestosMutable;
    private MutableLiveData<List<Presupuesto>> presupuestosInactivosMutable;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<Boolean> cargandoMutable;

    public PresupuestoViewModel(@NonNull Application application) {
        super(application);
    }
    public MutableLiveData<List<Presupuesto>> getPresupuestosMutable() {
        if (presupuestosMutable == null) {
            presupuestosMutable = new MutableLiveData<>();
        }
        return presupuestosMutable;
    }
    public MutableLiveData<List<Presupuesto>> getPresupuestosInactivosMutable() {
        if (presupuestosInactivosMutable == null) {
            presupuestosInactivosMutable = new MutableLiveData<>();
        }
        return presupuestosInactivosMutable;
    }

    public MutableLiveData<String> getCodigoErrorHttpServidor() {
        if (codigoErrorHttpServidor == null) {
            codigoErrorHttpServidor = new MutableLiveData<>();
        }
        return codigoErrorHttpServidor;
    }
    public MutableLiveData<String> getMensajeErrorGenerico() {
        if (mensajeErrorGenerico == null) {
            mensajeErrorGenerico = new MutableLiveData<>();
        }
        return mensajeErrorGenerico;
    }
    public MutableLiveData<String> getCodigoErrorHttpCliente() {
        if (codigoErrorHttpCliente == null) {
            codigoErrorHttpCliente = new MutableLiveData<>();
        }
        return codigoErrorHttpCliente;
    }
    public MutableLiveData<Boolean> getCargandoMutable() {
        if (cargandoMutable == null) {
            cargandoMutable = new MutableLiveData<>();
        }
        return cargandoMutable;
    }

    public void listarPresupuestosActivos(){
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<List<Presupuesto>> call = servicio.listarPresupuestosActivos(token);
        call.enqueue(new Callback<List<Presupuesto>>() {
            @Override
            public void onResponse(Call<List<Presupuesto>> call, Response<List<Presupuesto>> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    presupuestosMutable.postValue(response.body());
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }
                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Presupuesto>> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al listar presupuestos activos: no hay conexión.");
                Log.e(TAG, "Fallo al listar presupuestos activos", t);
            }
        });
    }
    public void listarPresupuestosInactivos(){
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<List<Presupuesto>> call = servicio.listarPresupuestosInactivos(token);
        call.enqueue(new Callback<List<Presupuesto>>() {
            @Override
            public void onResponse(Call<List<Presupuesto>> call, Response<List<Presupuesto>> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    presupuestosInactivosMutable.postValue(response.body());
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }
                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Presupuesto>> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al listar presupuestos inactivos: no hay conexión.");
                Log.e(TAG, "Fallo al listar presupuestos inactivos", t);
            }
        });
    }

    public void desactivarPresupuesto(int idPresupuesto) {
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<String> call = servicio.actualizarEstadoPresupuesto(token, idPresupuesto, false);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    listarPresupuestosActivos();
                    listarPresupuestosInactivos();
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }

                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al desactivar el presupuesto: no hay conexión.");
                Log.e(TAG, "Fallo al desactivar presupuesto id=" + idPresupuesto, t);
            }
        });
    }

    public void activarPresupuesto(int idPresupuesto) {
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<String> call = servicio.actualizarEstadoPresupuesto(token, idPresupuesto, true);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    listarPresupuestosActivos();
                    listarPresupuestosInactivos();
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }

                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al activar el presupuesto: no hay conexión.");
                Log.e(TAG, "Fallo al activar presupuesto id=" + idPresupuesto, t);
            }
        });
    }

}