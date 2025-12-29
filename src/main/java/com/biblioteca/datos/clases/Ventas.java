package com.biblioteca.datos.clases;

public class Ventas {
    private final String fecha;
    private final Cliente cliente;
    private final Libro libro;
    private final int cantidad;
    private final Double totalPagado;

    public Ventas(String fecha, Cliente cliente, Libro libro, int cantidad, Double totalPagado) {
        this.fecha = fecha;
        this.cliente = cliente;
        this.libro = libro;
        this.cantidad = cantidad;
        this.totalPagado = totalPagado;
    }


    public String getFecha() {
        return fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Libro getLibro() {
        return libro;
    }

    public int getCantidad() {
        return cantidad;
    }

    public Double getTotalPagado() {
        return totalPagado;
    }
}
