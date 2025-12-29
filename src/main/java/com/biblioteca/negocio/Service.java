package com.biblioteca.negocio;

import com.biblioteca.datos.clases.Cliente;
import com.biblioteca.datos.clases.Libro;
import com.biblioteca.datos.clases.Ventas;
import com.biblioteca.datos.repository.GestorArchivoCSV;
import com.biblioteca.datos.repository.IRepository;
import com.biblioteca.negocio.DTOs.ClienteDTO;
import com.biblioteca.negocio.DTOs.LibroDTO;
import com.biblioteca.negocio.DTOs.VentasDTO;

import java.util.List;

public class Service {

    private final IRepository<Cliente> repoClientes;
    private final IRepository<Libro> repoLibros;
    private final IRepository<Ventas> repoVenta;
    private final GestorArchivoCSV gestorArchivo =  new GestorArchivoCSV();

    public Service(IRepository<Cliente> repoClientes, IRepository<Libro> repoLibros, IRepository<Ventas> repoVenta) {
        this.repoClientes = repoClientes;
        this.repoLibros = repoLibros;
        this.repoVenta = repoVenta;
    }

    public void registrarLibro(LibroDTO libroDTO){
        Libro libro = libroToEntity(libroDTO);
        if(repoLibros.findElement(libro).isPresent()){
            throw new IllegalArgumentException("Ya existe el libro a registrar");
        } else if (libro.getPrecio() < 0 || libro.getCantidadDisponible() <=0) {
            throw new IllegalArgumentException("Valor numerico ingresado no valido");
        } else if (comprobarEscritura(libro.getStringID()) ||
                   comprobarEscritura(libro.getAutor())) {
            throw new IllegalArgumentException("Dato ingresado no valido, no se permiten , o /");
        }
        repoLibros.save(libro);
    }

    public void registrarCliente(ClienteDTO clienteDTO){
        Cliente cliente = clienteToEntity(clienteDTO);
        if(repoClientes.findElement(cliente).isPresent()){
            throw new IllegalArgumentException("Ya existe el cliente a registrar");
        } else if (comprobarEscritura(cliente.getCorreo())
                || comprobarEscritura(cliente.getNombre())
                || comprobarEscritura(cliente.getStringID())) {
            throw new IllegalArgumentException("Dato ingresado no valido, no se permiten , o /");
        }
        repoClientes.save(cliente);
    }

    public void registrarVenta(VentasDTO ventasDTO, int cantidadComprada){
        Ventas ventas = ventasToEntity(ventasDTO);
        if(ventas.getFecha().isBlank()){
            throw new IllegalArgumentException("Fecha no puede ser vacia");
        } else if (ventas.getCantidad() <=0 || ventas.getTotalPagado()<0) {
            throw new IllegalArgumentException("Dato ingresado no valido");
        }

        repoVenta.save(ventas);
        //Actualizar cantidad libro
        Libro libro = ventas.getLibro();
        libro.setCantidadDisponible(libro.getCantidadDisponible()-cantidadComprada);
        repoLibros.update(libro);
    }

    public List<LibroDTO> buscarLibros(String terminoBusqueda){
        if(terminoBusqueda.isBlank()){
            return listarLibros();
        }
        String termino = terminoBusqueda.toLowerCase();

        return repoLibros.findAll().stream().filter(libro ->
                        libro.getStringID().toLowerCase().contains(termino) ||
                        libro.getAutor().toLowerCase().contains(termino))
                        .map(this::libroToDTO).toList();
    }

    public void guardarArhivos(){
        gestorArchivo.guardarLibros(repoLibros.findAll());
        gestorArchivo.guardarClientes(repoClientes.findAll());
        gestorArchivo.guardarVentas(repoVenta.findAll());
    }

    public void cargarArchivos(){
        repoLibros.updateAll(gestorArchivo.cargarLibros());
        repoClientes.updateAll(gestorArchivo.cargarClientes());
        repoVenta.updateAll(gestorArchivo.cargarVentas(repoClientes, repoLibros));
    }

    public List<LibroDTO> listarLibros(){
        return repoLibros.findAll().stream().map(this::libroToDTO).toList();
    }

    public List<ClienteDTO> listarClientes(){
        return repoClientes.findAll().stream().map(this::clienteToDTO).toList();
    }

    public List<VentasDTO> listarVentas(){
        return repoVenta.findAll().stream().map(this::ventasToDTO).toList();
    }

    private boolean comprobarEscritura(String entrada){
        return entrada == null || entrada.isBlank() || entrada.contains(",") || entrada.contains("/");
    }

    public Libro libroToEntity(LibroDTO libro){
        return new Libro(libro.titulo(),
                libro.autor(),
                libro.generoLibro(),
                libro.precio(),
                libro.cantidadDisponible());
    }

    public LibroDTO libroToDTO(Libro libro){
        return new LibroDTO(libro.getStringID(),
                libro.getAutor(),
                libro.getGenero(),
                libro.getPrecio(),
                libro.getCantidadDisponible());
    }

    public Cliente clienteToEntity(ClienteDTO clienteDTO){
        return new Cliente(clienteDTO.nombre(),
                clienteDTO.cedula(),
                clienteDTO.correo());
    }

    public ClienteDTO clienteToDTO(Cliente cliente){
        return new ClienteDTO(cliente.getNombre(),
                cliente.getStringID(),
                cliente.getCorreo());
    }

    public Ventas ventasToEntity(VentasDTO ventasDTO){
        return new Ventas(ventasDTO.fecha(),
                clienteToEntity(ventasDTO.cliente()),
                libroToEntity(ventasDTO.libro()),
                ventasDTO.cantidad(),
                ventasDTO.totalPagado());
    }

    public VentasDTO ventasToDTO(Ventas ventas){
        return new VentasDTO(ventas.getFecha(),
                clienteToDTO(ventas.getCliente()),
                libroToDTO(ventas.getLibro()),
                ventas.getCantidad(),
                ventas.getTotalPagado());
    }

}
