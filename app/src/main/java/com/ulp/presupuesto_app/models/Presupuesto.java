package com.ulp.presupuesto_app.models;

import android.os.Build;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Presupuesto implements Serializable {
    private int id;
    private int idUsuario;
    private String nombre;
    private String descripcion;
    private boolean estado;
    private String fechaInicio;
    private String fechaFin;
    private List<Proyeccion> proyecciones = new ArrayList<>();
    private String fechaCreacion;
    private String fechaModificacion;

    public Presupuesto() {

    }

    public Presupuesto(String nombre, String descripcion, boolean estado, String fechaInicio, String fechaFin, String fechaCreacion, String fechaModificacion, List<Proyeccion> proyecciones) {

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaCreacion = fechaCreacion;
        this.fechaModificacion = fechaModificacion;
        this.proyecciones = proyecciones;

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(String fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
    public List<Proyeccion> getProyecciones() {
        return proyecciones;
    }
    public void setProyecciones(List<Proyeccion> proyecciones) {
        this.proyecciones = proyecciones;
    }

    public double getBalanceTotal(){
        if (proyecciones == null || proyecciones.isEmpty()) {
            return 0.0;
        }
        double balance = 0.0;
        for (Proyeccion proyeccion : proyecciones) {
            if (proyeccion.isTipo()) {
                balance += proyeccion.getMonto();
            } else {
                balance -= proyeccion.getMonto();
            }
        }
        return balance;
    }

    public boolean esAhorro() {
        return getBalanceTotal() > 0;
    }
    private String formatearFecha(String fechaString) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (fechaString == null || fechaString.trim().isEmpty()) {
                return "";
            }
            try {
                LocalDateTime fecha = null;
                fecha = LocalDateTime.parse(fechaString);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return fecha.format(formatter);
            } catch (Exception e) {
                return fechaString;
            }
        }
        return fechaString;
    }

    public String getFechaInicioFormateada() {
        return formatearFecha(fechaInicio);
    }

    public String getFechaFinFormateada() {
        return formatearFecha(fechaFin);
    }


}
