package com.biblioteca.datos.repository;

import com.biblioteca.datos.clases.Cliente;
import com.biblioteca.datos.clases.GeneroLibro;
import com.biblioteca.datos.clases.Libro;
import com.biblioteca.datos.clases.Ventas;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class GestorArchivoCSV {

    private static final String FILE_LIBROS = "libros.csv";
    private static final String FILE_CLIENTES = "cliente.csv";
    private static final String FILE_VENTAS = "ventas.csv";

    public void guardarLibros(List<Libro> libros) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_LIBROS), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write("Titulo,Autor,Genero,Precio,Stock");
            writer.newLine();

            for (Libro l : libros) {
                String linea = String.join(",",
                        l.getStringID(),
                        l.getAutor(),
                        l.getGenero().name(),
                        String.valueOf(l.getPrecio()),
                        String.valueOf(l.getCantidadDisponible())
                );
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            throw  new RuntimeException("Fallo la escritura del archivo Libros en la ruta " + FILE_LIBROS,e);
        }
    }

    public void guardarClientes(List<Cliente> clientes) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_CLIENTES), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write("Nombre,Cedula,Correo");
            writer.newLine();

            for (Cliente c : clientes) {
                String linea = String.join(",",
                        c.getNombre(),
                        c.getStringID(),
                        c.getCorreo()
                );
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            throw  new RuntimeException("Fallo la escritura del archivo Clientes en la ruta " + FILE_CLIENTES,e);
        }
    }

    public void guardarVentas(List<Ventas> ventas) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_VENTAS), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write("Fecha,Cedula_Cliente,Titulo_Libro,Cantidad,Total");
            writer.newLine();

            for (Ventas v : ventas) {
                String linea = String.join(",",
                        v.getFecha(),
                        v.getCliente().getStringID(),
                        v.getLibro().getStringID(),
                        String.valueOf(v.getCantidad()),
                        String.valueOf(v.getTotalPagado())
                );
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            throw  new RuntimeException("Fallo la escritura del archivo Ventas en la ruta " + FILE_VENTAS,e);
        }
    }

    /*
    *
    *
    *
     */

    public Collection<Libro> cargarLibros() {
        Collection<Libro> libros = new ArrayList<>();
        Path path = Paths.get(FILE_LIBROS);

        if (!Files.exists(path)) return libros;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 5) {
                    Libro libro = new Libro(
                            datos[0], // Titulo
                            datos[1], // Autor
                            GeneroLibro.valueOf(datos[2]), // Convertir String a Enum
                            Double.parseDouble(datos[3]), // Precio
                            Integer.parseInt(datos[4])  // Stock
                    );
                    libros.add(libro);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error leyendo libros (puede estar corrupto): " + e.getMessage());
        }
        return libros;
    }

    public Collection<Cliente> cargarClientes() {
        Collection<Cliente> clientes = new ArrayList<>();
        Path path = Paths.get(FILE_CLIENTES);

        if (!Files.exists(path)) return clientes;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 3) {
                    Cliente cliente = new Cliente(
                            datos[0], // Nombre
                            datos[1], // Cedula
                            datos[2]  // Correo
                    );
                    clientes.add(cliente);
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo clientes: " + e.getMessage());
        }
        return clientes;
    }

    public List<Ventas> cargarVentas(IRepository<Cliente> repoClientes, IRepository<Libro> repoLibros) {
        List<Ventas> lista = new ArrayList<>();
        Path path = Paths.get(FILE_VENTAS);

        if (!Files.exists(path)) return lista;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 5) {
                    String fecha = datos[0];
                    String cedulaCliente = datos[1];
                    String tituloLibro = datos[2];
                    int cantidad = Integer.parseInt(datos[3]);
                    Double total = Double.parseDouble(datos[4]);

                    Cliente cliente = new Cliente();
                    cliente.setCedula(cedulaCliente);
                    Optional<Cliente> clienteOpt = repoClientes.findElement(cliente);
                    Libro libro = new Libro();
                    libro.setTitulo(tituloLibro);
                    Optional<Libro> libroOpt = repoLibros.findElement(libro);

                    if (clienteOpt.isPresent() && libroOpt.isPresent()) {
                        Ventas venta = new Ventas(fecha, clienteOpt.get(), libroOpt.get(), cantidad, total);
                        lista.add(venta);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error leyendo ventas: " + e.getMessage());
        }
        return lista;
    }

    /*
    public HashMap<String, Libro> cargarLibros() {
        HashMap<String, Libro> repoLibros = new HashMap<>();
        Path path = Paths.get(FILE_LIBROS);

        if (!Files.exists(path)) return repoLibros;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 5) {
                    Libro libro = new Libro(
                            datos[0], // Titulo
                            datos[1], // Autor
                            GeneroLibro.valueOf(datos[2]), // Convertir String a Enum
                            Double.parseDouble(datos[3]), // Precio
                            Integer.parseInt(datos[4])  // Stock
                    );
                    repoLibros.put(libro.getStringID(), libro);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error leyendo libros (puede estar corrupto): " + e.getMessage());
        }
        libros = repoLibros;
        return repoLibros;
    }

    public HashMap<String, Cliente> cargarClientes() {
        HashMap<String, Cliente> repoClientes = new HashMap<>();
        Path path = Paths.get(FILE_CLIENTES);

        if (!Files.exists(path)) return repoClientes;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 3) {
                    Cliente cliente = new Cliente(
                            datos[0], // Nombre
                            datos[1], // Cedula
                            datos[2]  // Correo
                    );
                    repoClientes.put(cliente.getStringID(), cliente);
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo clientes: " + e.getMessage());
        }
        clientes = repoClientes;
        return repoClientes;
    }

    public List<Ventas> cargarVentas(List<Cliente> clientesDisponibles, List<Libro> librosDisponibles) {
        List<Ventas> lista = new ArrayList<>();
        Path path = Paths.get(FILE_VENTAS);

        if (!Files.exists(path)) return lista;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();

            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 5) {
                    String fecha = datos[0];
                    String cedulaCliente = datos[1];
                    String tituloLibro = datos[2];
                    int cantidad = Integer.parseInt(datos[3]);
                    Double total = Double.parseDouble(datos[4]);

                    Optional<Cliente> clienteOpt = Optional.ofNullable(clientes.get(cedulaCliente));
                    Optional<Libro> libroOpt = Optional.ofNullable(libros.get(tituloLibro));

                    if (clienteOpt.isPresent() && libroOpt.isPresent()) {
                        Ventas venta = new Ventas(fecha, clienteOpt.get(), libroOpt.get(), cantidad, total);
                        lista.add(venta);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error leyendo ventas: " + e.getMessage());
        }
        return lista;
    }

    public void limpiar() {
        clientes = null;
        libros = null;
    }*/
}