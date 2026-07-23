package com.ulp.presupuesto_app.ui.categoria;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ulp.presupuesto_app.models.Categoria;
import com.ulp.presupuesto_app.request.ApiClient;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriaViewModel extends AndroidViewModel {
    private static final String TAG = "CategoriaViewModel";
    private MutableLiveData<Boolean> categoriaCreada;
    private MutableLiveData<List<Categoria>> categorias;
    private MutableLiveData<String> codigoErrorHttpServidor;
    private MutableLiveData<String> codigoErrorHttpCliente;
    private MutableLiveData<String> mensajeErrorGenerico;
    private MutableLiveData<Boolean> cargandoMutable;
    private MutableLiveData<String> advertenciaNombre;



    public CategoriaViewModel(@NonNull Application application) {
        super(application);
    }
    public LiveData<Boolean> getCategoriaCreada() {
        if (categoriaCreada == null) {
            categoriaCreada = new MutableLiveData<>();
        }
        return categoriaCreada;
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
    public LiveData<List<Categoria>> getCategorias() {
        if (categorias == null) {
            categorias = new MutableLiveData<>();
        }
        return categorias;
    }

    public void crearCategoria(String nombre, String descripcion){
        if (nombre.isEmpty()) {
            advertenciaNombre.setValue("Debe ingresar un nombre");
            return;
        }
        cargandoMutable.setValue(true);
        Categoria categoria = new Categoria(nombre, descripcion);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());
        Call<String> call = servicio.crearCategoria(token, categoria);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    categoriaCreada.postValue(true);
                    listarCategorias();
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
                cargandoMutable.postValue(false);
                mensajeErrorGenerico.postValue("Error al crear la categoría: no hay conexión.");
                Log.e(TAG, "Fallo al crear categoría", t);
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

                    categorias.postValue(categoriasRespuesta);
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

    public void eliminarCategoria(int idCategoria) {
        cargandoMutable.setValue(true);
        ApiClient.MiServicioPresupuesto servicio = ApiClient.getServicio();
        String token = ApiClient.obtenerToken(getApplication());

        Call<String> call = servicio.eliminarCategoria(token, idCategoria);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                cargandoMutable.postValue(false);
                if (response.isSuccessful()) {
                    listarCategorias();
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
                mensajeErrorGenerico.postValue("Error al eliminar la categoría: no hay conexión.");
                Log.e(TAG, "Fallo al eliminar categoría id=" + idCategoria, t);
            }
        });
    }
}