package com.ulp.presupuesto_app.ui.proyeccion;

import android.app.Application;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.models.Categoria;
import com.ulp.presupuesto_app.models.Proyeccion;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProyeccionNuevoViewModel extends AndroidViewModel {
    private int idPresupuesto;
    private static final String TAG = "ProyeccionNuevoVM";
    private MutableLiveData<Boolean> proyeccionCreada;
    private MutableLiveData<List<Categoria>> categoriasMutable;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<Boolean> cargandoMutable;
    private MutableLiveData<Integer> bgTipoIngresoMutable;
    private MutableLiveData<Integer> bgTipoEgresoMutable;
    private MutableLiveData<Integer> colorTipoIngresoMutable;
    private MutableLiveData<Integer> colorTipoEgresoMutable;
    private MutableLiveData<String> advertenciaNombre;
    private MutableLiveData<String> advertenciaMonto;
    private boolean tipoCategoria;


    public ProyeccionNuevoViewModel(@NonNull Application application) {
        super(application);
    }

    public MutableLiveData<Boolean> getProyeccionCreada() {
        if (proyeccionCreada == null) {
            proyeccionCreada = new MutableLiveData<>();
        }
        return proyeccionCreada;
    }
    public MutableLiveData<List<Categoria>> getCategoriasMutable() {
        if (categoriasMutable == null) {
            categoriasMutable = new MutableLiveData<>();
        }
        return categoriasMutable;
    }
    public MutableLiveData<String> getCodigoErrorHttpServidor() {
        if (codigoErrorHttpServidor == null) {
            codigoErrorHttpServidor = new MutableLiveData<>();
        }
        return codigoErrorHttpServidor;
    }
    public MutableLiveData<String> getCodigoErrorHttpCliente() {
        if (codigoErrorHttpCliente == null) {
            codigoErrorHttpCliente = new MutableLiveData<>();
        }
        return codigoErrorHttpCliente;
    }
    public MutableLiveData<String> getMensajeErrorGenerico() {
        if (mensajeErrorGenerico == null) {
            mensajeErrorGenerico = new MutableLiveData<>();
        }
        return mensajeErrorGenerico;
    }
    public MutableLiveData<Boolean> getCargandoMutable() {
        if (cargandoMutable == null) {
            cargandoMutable = new MutableLiveData<>();
        }
        return cargandoMutable;
    }

    public MutableLiveData<Integer> getBgTipoIngresoMutable() {
        if (bgTipoIngresoMutable == null) {
            bgTipoIngresoMutable = new MutableLiveData<>();
        }
        return bgTipoIngresoMutable;
    }
    public MutableLiveData<Integer> getBgTipoEgresoMutable() {
        if (bgTipoEgresoMutable == null) {
            bgTipoEgresoMutable = new MutableLiveData<>();
        }
        return bgTipoEgresoMutable;
    }
    public MutableLiveData<Integer> getColorTipoIngresoMutable() {
        if (colorTipoIngresoMutable == null) {
            colorTipoIngresoMutable = new MutableLiveData<>();
        }
        return colorTipoIngresoMutable;
    }
    public MutableLiveData<Integer> getColorTipoEgresoMutable() {
        if (colorTipoEgresoMutable == null) {
            colorTipoEgresoMutable = new MutableLiveData<>();
        }
        return colorTipoEgresoMutable;
    }

    public MutableLiveData<String> getAdvertenciaNombre() {
        if (advertenciaNombre == null) {
            advertenciaNombre = new MutableLiveData<>();
        }
        return advertenciaNombre;
    }
    public MutableLiveData<String> getAdvertenciaMonto() {
        if (advertenciaMonto == null) {
            advertenciaMonto = new MutableLiveData<>();
        }
        return advertenciaMonto;
    }

    public void seleccionDeTipo(boolean tipo){
        tipoCategoria = tipo;
        if (tipo) {
            bgTipoIngresoMutable.setValue(R.drawable.bg_input_outline);
            bgTipoEgresoMutable.setValue(0);
            colorTipoIngresoMutable.setValue(R.color.green_ingreso);
            colorTipoEgresoMutable.setValue(R.color.text_muted);
        } else {
            bgTipoIngresoMutable.setValue(0);
            bgTipoEgresoMutable.setValue(R.drawable.bg_input_outline);
            colorTipoIngresoMutable.setValue(R.color.text_muted);
            colorTipoEgresoMutable.setValue(R.color.red);
        }
    }


    public void crearProyeccion(String nombre, double monto, int categoriaId, String descripcion) {
        if (nombre.isEmpty()) {
            advertenciaNombre.setValue("Debe ingresar un nombre");
            return;
        }
        if (monto <= 0) {
            advertenciaMonto.setValue("El monto debe ser mayor a cero");
            return;
        }
        cargandoMutable.setValue(true);

        Proyeccion proyeccion = new Proyeccion();
        proyeccion.setIdPresupuesto(idPresupuesto);
        proyeccion.setIdCategoria(categoriaId > 0 ? categoriaId : null);
        proyeccion.setTipo(tipoCategoria);
        proyeccion.setNombre(nombre);
        proyeccion.setDescripcion(descripcion);
        proyeccion.setMonto(monto);

        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<Proyeccion> call = servicio.crearProyeccion(token, proyeccion);
        call.enqueue(new Callback<Proyeccion>() {
            @Override
            public void onResponse(Call<Proyeccion> call, Response<Proyeccion> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    proyeccionCreada.postValue(true);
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
            public void onFailure(Call<Proyeccion> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al crear la proyección: no hay conexión.");
                Log.e(TAG, "Fallo al crear proyección", t);
            }
        });
    }
    public void listarCategorias(){
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<List<Categoria>> call = servicio.listarCategorias(token);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    List<Categoria> categoriasRespuesta = response.body();
                    Collections.reverse(categoriasRespuesta);
                    categoriasMutable.postValue(categoriasRespuesta);
                } else {
                    try {
                        String mensaje = response.errorBody().string();
                        if (response.code() >= 500) {
                            codigoErrorHttpServidor.postValue(response.code() + " " + mensaje);
                        }
                        if (response.code() == 401) {
                            codigoErrorHttpCliente.postValue(mensaje);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al listar categorías: no hay conexión.");
                Log.e(TAG, "Fallo al listar categorías", t);
            }
        });
    }

    public void captarIdPresupuesto(Bundle bundle) {
        int idPresupuesto = bundle.getInt("idPresupuesto");
        this.idPresupuesto = idPresupuesto;

    }
}
