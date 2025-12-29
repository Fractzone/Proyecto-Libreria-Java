package com.biblioteca.datos.clases;

public class Libro implements stringID{
    private String titulo;
    private String autor;
    private GeneroLibro genero;
    private Double precio;
    private int cantidadDisponible;

    public Libro(String titulo, String autor, GeneroLibro genero, Double precio, int cantidadDisponible) {
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
    }

    public Libro() {
    }

    @Override
    public String getStringID() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public GeneroLibro getGenero() {
        return genero;
    }

    public void setGenero(GeneroLibro genero) {
        this.genero = genero;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }
}
