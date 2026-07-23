package com.ulp.presupuesto_app.models;

public class Proyeccion {
    private int id;
    private int idPresupuesto;
    private Presupuesto presupuesto;
    private Integer idCategoria; // Integer para permitir valores nulos (int? en C#)
    private Categoria categoria;
    private boolean tipo;
    private String nombre = "";
    private String descripcion = "";
    private double monto;
    private String fechaInicio;
    private String fechaFin;

    public Proyeccion() {
    }

    public Proyeccion(int id, int idPresupuesto, Presupuesto presupuesto, Integer idCategoria, Categoria categoria, boolean tipo, String nombre, String descripcion, double monto, String fechaInicio, String fechaFin) {
        this.id = id;
        this.idPresupuesto = idPresupuesto;
        this.presupuesto = presupuesto;
        this.idCategoria = idCategoria;
        this.categoria = categoria;
        this.tipo = tipo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public Presupuesto getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isTipo() {
        return tipo;
    }

    public void setTipo(boolean tipo) {
        this.tipo = tipo;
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

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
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
}
