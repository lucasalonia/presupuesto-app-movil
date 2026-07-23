package com.ulp.presupuesto_app.models;

public class Reporte {
    private double totalIngresos;
    private double totalGastos;
    private double balance;
    private boolean tieneAhorro;
    private double porcentajeAhorro;
    private double porcentajeGasto;

    public double getTotalIngresos() {
        return totalIngresos;
    }

    public double getTotalGastos() {
        return totalGastos;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isTieneAhorro() {
        return tieneAhorro;
    }

    public double getPorcentajeAhorro() {
        return porcentajeAhorro;
    }

    public double getPorcentajeGasto() {
        return porcentajeGasto;
    }
}
