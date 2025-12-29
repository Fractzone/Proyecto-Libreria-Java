package com.biblioteca.negocio.DTOs;

public record VentasDTO(String fecha,
                        ClienteDTO cliente,
                        LibroDTO libro,
                        int cantidad,
                        Double totalPagado) {
}
