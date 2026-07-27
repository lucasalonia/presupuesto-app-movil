package com.ulp.presupuesto_app.request;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ulp.presupuesto_app.models.Categoria;
import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.models.Proyeccion;
import com.ulp.presupuesto_app.models.Reporte;
import com.ulp.presupuesto_app.models.SolicitudLoginDto;
import com.ulp.presupuesto_app.models.Usuario;

import java.util.List;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public class ApiClient {
    public final static String BASE_URL="http://127.0.0.1:5265/";

    public static MiServicioPresupuesto getServicio() {
        Gson gson = new GsonBuilder().setLenient().create();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        return retrofit.create(MiServicioPresupuesto.class);
    }

    public static void guardarToken(Context context, String token) {
        SharedPreferences sp = context.getSharedPreferences("token.xml", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        //Agregue el Baerer para no tener que configuralo cada vez que lo llamamos
        editor.putString("token", "Bearer "+token);
        editor.apply();
    }
    public static String obtenerToken(Context context) {
        SharedPreferences sp = context.getSharedPreferences("token.xml", Context.MODE_PRIVATE);
        return sp.getString("token", null);
    }
    public static void eliminarCredenciales(Context context) {
        SharedPreferences sp = context.getSharedPreferences("token.xml", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.clear();
        editor.apply();
    }
    public interface MiServicioPresupuesto {
        //POST
        @POST("api/auth/login")
        Call<String> login(@Body SolicitudLoginDto request);
        @POST("api/usuarios/registro")
        Call<String> registro(@Body Usuario usuario);
        @POST("api/categorias/crear")
        Call<String> crearCategoria(@Header("Authorization") String token, @Body Categoria categoria);
        @POST("api/presupuestos/crear")
        Call<Presupuesto> crearPresupuesto(@Header("Authorization") String token, @Body Presupuesto presupuesto);
        @POST("api/proyecciones/crear")
        Call<Proyeccion> crearProyeccion(@Header("Authorization") String token, @Body Proyeccion proyeccion);

        //GET
        @GET("api/categorias/listar")
        Call<List<Categoria>> listarCategorias(@Header("Authorization") String token);
        @GET("api/presupuestos/listar")
        Call<List<Presupuesto>> listarPresupuestos(@Header("Authorization") String token);
        @GET("api/presupuestos/listar-activos")
        Call<List<Presupuesto>> listarPresupuestosActivos(@Header("Authorization") String token);
        @GET("api/presupuestos/listar-inactivos")
        Call<List<Presupuesto>> listarPresupuestosInactivos(@Header("Authorization") String token);
        @GET("api/presupuestos/mostrar/{id}")
        Call<Presupuesto> mostrarPresupuesto(@Header("Authorization") String token, @Path("id") int idPresupuesto);
        @GET("api/categorias/mostrar/{id}")
        Call<Categoria> mostrarCategoria(@Header("Authorization") String token, @Path("id") int idCategoria);
        @GET("api/proyecciones/listar/{presupuestoId}")
        Call<List<Proyeccion>> listarProyecciones(@Header("Authorization") String token, @Path("presupuestoId") int idPresupuesto);
        @GET("api/proyecciones/mostrar/{id}")
        Call<Proyeccion> mostrarProyeccion(@Header("Authorization") String token, @Path("id") int idProyeccion);
        @GET("api/reportes/ahorro/{presupuestoId}")
        Call<Reporte> reporteAhorro(@Header("Authorization") String token, @Path("presupuestoId") int idPresupuesto);

        //DELETE
        @DELETE("api/categorias/eliminar/{idCategoria}")
        Call<String> eliminarCategoria(@Header("Authorization") String token, @Path("idCategoria") int idCategoria);
        @DELETE("api/presupuestos/eliminar/{id}")
        Call<String> eliminarPresupuesto(@Header("Authorization") String token, @Path("id") int idPresupuesto);
        @DELETE("api/proyecciones/eliminar/{id}")
        Call<String> eliminarProyeccion(@Header("Authorization") String token, @Path("id") int idProyeccion);

        //PUT

        //PATCH
        @PATCH("api/presupuestos/actualizar-estado/{id}")
        Call<String> actualizarEstadoPresupuesto(@Header("Authorization") String token, @Path("id") int idPresupuesto, @Body boolean estado);
        @PATCH("api/presupuestos/actualizar/{id}")
        Call<Presupuesto> actualizarPresupuesto(@Header("Authorization") String token, @Path("id") int idPresupuesto, @Body Presupuesto presupuesto);
        @PATCH("api/proyecciones/actualizar/{id}")
        Call<Proyeccion> actualizarProyeccion(@Header("Authorization") String token, @Path("id") int idProyeccion, @Body Proyeccion proyeccion);
        @PATCH("api/categorias/actualizar/{id}")
        Call<String> actualizarCategoria(@Header("Authorization") String token, @Path("id") int idCategoria, @Body Categoria categoria);
    }
}
