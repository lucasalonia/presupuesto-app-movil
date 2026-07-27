package com.ulp.presupuesto_app.ui.presupuesto;

import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.models.Proyeccion;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PresupuestoDetalleViewModel extends AndroidViewModel {
    private static final String TAG = "PresupuestoDetalleVM";

    private MutableLiveData<Presupuesto> presupuestoMutable;
    private MutableLiveData<ArrayList<Proyeccion>> proyeccionIngresoMutable;
    private MutableLiveData<ArrayList<Proyeccion>> proyeccionEgresoMutable;

    private MutableLiveData<String> balanceMutable;
    private MutableLiveData<String> totalIngresosMutable;
    private MutableLiveData<String> totalEgresosMutable;
    private MutableLiveData<String> estadoMutable;
    private MutableLiveData<Integer> colorBalanceMutable;
    private MutableLiveData<Integer> colorEstadoMutable;
    private MutableLiveData<Integer> bgEstadoDrawableMutable;
    private MutableLiveData<Boolean> cargandoMutable;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<Boolean> presupuestoEliminado;

    private String fechaInicioOriginal;
    private String fechaFinOriginal;

    public PresupuestoDetalleViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Presupuesto> getPresupuestoMutable() {
        if (presupuestoMutable == null) {
            presupuestoMutable = new MutableLiveData<>();
        }
        return presupuestoMutable;
    }
    public LiveData<String> getBalanceMutable() {
        if (balanceMutable == null) {
            balanceMutable = new MutableLiveData<>();
        }
        return balanceMutable;
    }
    public LiveData<String> getTotalIngresosMutable() {
        if (totalIngresosMutable == null) {
            totalIngresosMutable = new MutableLiveData<>();
        }
        return totalIngresosMutable;
    }
    public LiveData<String> getTotalEgresosMutable() {
        if (totalEgresosMutable == null) {
            totalEgresosMutable = new MutableLiveData<>();
        }
        return totalEgresosMutable;
    }
    public LiveData<String> getEstadoMutable() {
        if (estadoMutable == null) {
            estadoMutable = new MutableLiveData<>();
        }
        return estadoMutable;
    }
    public LiveData<Integer> getColorBalanceMutable() {
        if (colorBalanceMutable == null) {
            colorBalanceMutable = new MutableLiveData<>();
        }
        return colorBalanceMutable;
    }
    public LiveData<Integer> getColorEstadoMutable() {
        if (colorEstadoMutable == null) {
            colorEstadoMutable = new MutableLiveData<>();
        }
        return colorEstadoMutable;
    }
    public LiveData<Integer> getBgEstadoDrawableMutable() {
        if (bgEstadoDrawableMutable == null) {
            bgEstadoDrawableMutable = new MutableLiveData<>();
        }
        return bgEstadoDrawableMutable;

    }
    public LiveData<Boolean> getCargandoMutable() {
        if (cargandoMutable == null) {
            cargandoMutable = new MutableLiveData<>();
        }
        return cargandoMutable;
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
    public LiveData<String> getCodigoErrorHttpServidor() {
        if (codigoErrorHttpServidor == null) {
            codigoErrorHttpServidor = new MutableLiveData<>();
        }
        return codigoErrorHttpServidor;
    }
    public LiveData<ArrayList<Proyeccion>> getProyeccionIngresoMutable() {
        if (proyeccionIngresoMutable == null) {
            proyeccionIngresoMutable = new MutableLiveData<>();
        }
        return proyeccionIngresoMutable;
    }

    public LiveData<ArrayList<Proyeccion>> getProyeccionEgresoMutable() {
        if (proyeccionEgresoMutable == null) {
            proyeccionEgresoMutable = new MutableLiveData<>();
        }
        return proyeccionEgresoMutable;
    }
    public LiveData<Boolean> getPresupuestoEliminado() {
        if (presupuestoEliminado == null) {
            presupuestoEliminado = new MutableLiveData<>();
        }
        return presupuestoEliminado;
    }
    public void cargarPresupuestoBundle(Bundle bundle){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            cargandoMutable.setValue(true);
            Presupuesto presupuestoBundle =bundle.getSerializable("presupuesto", Presupuesto.class);
            ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
            String token = ApiClient.obtenerToken(getApplication());
            Call<Presupuesto> call = servicio.mostrarPresupuesto(token, presupuestoBundle.getId());
            call.enqueue(new Callback<Presupuesto>() {
                @Override
                public void onResponse(Call<Presupuesto> call, Response<Presupuesto> response) {
                    if (response.isSuccessful()) {
                        cargandoMutable.postValue(false);
                        Presupuesto presupuesto = response.body();
                        fechaInicioOriginal = presupuesto.getFechaInicio();
                        fechaFinOriginal = presupuesto.getFechaFin();
                        presupuesto.setFechaInicio(presupuesto.getFechaInicioFormateada());
                        presupuesto.setFechaFin(presupuesto.getFechaFinFormateada());
                        presupuestoMutable.postValue(presupuesto);
                        listarProyeccionesDelPresupuesto(presupuesto.getId());
                    }
                }

                @Override
                public void onFailure(Call<Presupuesto> call, Throwable t) {

                }
            });

        }
    }

    public void actualizarDescripcion(String nuevaDescripcion) {
        Presupuesto actual = presupuestoMutable.getValue();
        if (actual == null) {
            return;
        }
        cargandoMutable.setValue(true);

        Presupuesto presupuestoActualizado = new Presupuesto();
        presupuestoActualizado.setNombre(actual.getNombre());
        presupuestoActualizado.setDescripcion(nuevaDescripcion);
        presupuestoActualizado.setFechaInicio(fechaInicioOriginal);
        presupuestoActualizado.setFechaFin(fechaFinOriginal);

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<Presupuesto> call = servicio.actualizarPresupuesto(token, actual.getId(), presupuestoActualizado);
        call.enqueue(new Callback<Presupuesto>() {
            @Override
            public void onResponse(Call<Presupuesto> call, Response<Presupuesto> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {

                    if (!nuevaDescripcion.trim().isEmpty()) {
                        actual.setDescripcion(nuevaDescripcion);
                    }
                    presupuestoMutable.postValue(actual);
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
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
                mensajeErrorGenerico.postValue("Error al actualizar la descripción: no hay conexión.");
                Log.e(TAG, "Fallo al actualizar descripción", t);
            }
        });
    }
    public void listarProyeccionesDelPresupuesto(int idPresupuesto){
        cargandoMutable.setValue(true);
        ArrayList<Proyeccion> ingresos = new ArrayList<>();
        ArrayList<Proyeccion> egresos = new ArrayList<>();

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<List<Proyeccion>> listarProyecciones = servicio.listarProyecciones(token, idPresupuesto);
        listarProyecciones.enqueue(new Callback<List<Proyeccion>>() {
            @Override
            public void onResponse(Call<List<Proyeccion>> call, Response<List<Proyeccion>> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    List<Proyeccion> proyecciones = response.body();
                    double totalIngresos = 0.0;
                    double totalEgresos = 0.0;
                    for (Proyeccion proyeccion : proyecciones) {
                        if (proyeccion.isTipo()) {
                            ingresos.add(proyeccion);
                            totalIngresos += proyeccion.getMonto();
                        } else {
                            egresos.add(proyeccion);
                            totalEgresos += proyeccion.getMonto();
                        }
                    }
                    double balance = totalIngresos - totalEgresos;
                    proyeccionIngresoMutable.postValue(ingresos);
                    proyeccionEgresoMutable.postValue(egresos);
                    totalIngresosMutable.postValue("$" + totalIngresos);
                    totalEgresosMutable.postValue("$" + totalEgresos);

                    if (proyecciones.isEmpty()) {
                        balanceMutable.postValue("0");
                        estadoMutable.postValue("Sin estado");

                        bgEstadoDrawableMutable.postValue(R.drawable.bg_status_pill_sin_estado);
                    } else if (balance > 0) {
                        balanceMutable.postValue("$ +" + balance);
                        estadoMutable.postValue("Ahorro");


                        bgEstadoDrawableMutable.postValue(R.drawable.bg_status_pill_ahorro);
                    } else {
                        balanceMutable.postValue("$ " + balance);
                        estadoMutable.postValue("Desahorro");
                        bgEstadoDrawableMutable.postValue(R.drawable.bg_status_pill_desahorro);
                    }
                }
                else{
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        } else {
                            codigoErrorHttpCliente.postValue(response.code() + " " + mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Proyeccion>> call, Throwable t) {

            }
        });

    }

    public void eliminarPresupuesto() {
        Presupuesto actual = presupuestoMutable.getValue();
        if (actual == null) {
            return;
        }
        cargandoMutable.setValue(true);

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<String> call = servicio.eliminarPresupuesto(token, actual.getId());
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    presupuestoEliminado.postValue(true);
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        } else {
                            codigoErrorHttpCliente.postValue(response.code() + " " + mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al eliminar el presupuesto: no hay conexión.");
                Log.e(TAG, "Fallo al eliminar presupuesto", t);
            }
        });
    }

    public void eliminarProyeccion(int idProyeccion) {
        Presupuesto actual = presupuestoMutable.getValue();
        if (actual == null) {
            return;
        }
        cargandoMutable.setValue(true);

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<String> call = servicio.eliminarProyeccion(token, idProyeccion);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    listarProyeccionesDelPresupuesto(actual.getId());
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        } else {
                            codigoErrorHttpCliente.postValue(response.code() + " " + mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al eliminar la proyección: no hay conexión.");
                Log.e(TAG, "Fallo al eliminar proyección id=" + idProyeccion, t);
            }
        });
    }
}