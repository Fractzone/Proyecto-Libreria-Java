package com.biblioteca.negocio.DTOs;

import com.biblioteca.datos.clases.GeneroLibro;

public record LibroDTO(String titulo,
                       String autor,
                       GeneroLibro generoLibro,
                       Double precio,
                       int cantidadDisponible) {
}
