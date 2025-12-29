package com.biblioteca.presentacion;

import com.biblioteca.datos.clases.GeneroLibro;
import com.biblioteca.negocio.DTOs.ClienteDTO;
import com.biblioteca.negocio.DTOs.LibroDTO;
import com.biblioteca.negocio.DTOs.VentasDTO;
import com.biblioteca.negocio.Service;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MenuPrincipal extends JFrame {
    private JPanel PanelPrincipal;
    private JTextField libroTituloTextField;
    private JTextField libroAutorTextField;
    private JTextField libroPrecioTextField;
    private JTextField libroUnidadesTextField;
    private JComboBox libroGeneroComboBox;
    private JButton registrarLibroButton;
    private JButton buscarLibroButton;
    private JButton registrarClienteButton;
    private JTextField clienteNombreTextField;
    private JTextField clienteCedulaTextField;
    private JTextField clienteCorreoTextField;
    private JButton registrarVentaButton;
    private JTable tablaLibro;
    private JTable tablaCliente;
    private JTable tablaVenta;
    private JTextField ventaCantidadtextField;
    private JButton guardarCSV;
    private JButton cargarCSV;

    //Mi isntancia del servicio
    private final Service service;

    //Mis configruracion de talbas
    private DefaultTableModel modelTablaLibro;
    private DefaultTableModel modelTablaCliente;
    private DefaultTableModel modelTablaVenta;

    public MenuPrincipal(Service service) {
        this.service = service;

        //setLocationRelativeTo(null);
        setContentPane(PanelPrincipal);
        setTitle("Registro de Libros");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();

        //Configuro y cargo mis tablas
        service.cargarArchivos();
        configurarTablaLibro();
        actualziarTablaLibro();
        configurarTablaCliente();
        actualziarTablaCliente();
        configurarTablaVenta();
        actualziarTablaVenta();

        DefaultComboBoxModel<GeneroLibro> modelGeneroLibro = new DefaultComboBoxModel<>(GeneroLibro.values());
        libroGeneroComboBox.setModel(modelGeneroLibro);

        buscarLibroButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                BuscarLibro buscarLibro = new BuscarLibro(service);
                buscarLibro.setVisible(true);
            }
        });

        registrarLibroButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    LibroDTO libro = new LibroDTO(libroTituloTextField.getText(),
                            libroAutorTextField.getText(),
                            (GeneroLibro) libroGeneroComboBox.getSelectedItem(),
                            Double.parseDouble(libroPrecioTextField.getText()),
                            Integer.parseInt(libroUnidadesTextField.getText())
                    );
                    service.registrarLibro(libro);
                    actualziarTablaLibro();
                    JOptionPane.showMessageDialog(null, "Libro registrado exitosamente");
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        registrarClienteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    ClienteDTO cliente = new ClienteDTO(clienteNombreTextField.getText(),
                            clienteCedulaTextField.getText(),
                            clienteCorreoTextField.getText()
                    );
                    service.registrarCliente(cliente);
                    actualziarTablaCliente();
                    JOptionPane.showMessageDialog(null, "Cliente registrado exitosamente");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        registrarVentaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    int filaLibro = tablaLibro.getSelectedRow();
                    int filaCliente = tablaCliente.getSelectedRow();

                    if(filaLibro == -1 || filaCliente == -1){
                        JOptionPane.showMessageDialog(null, "Debe seleccionar un libro y un cliente en las tablas");
                    }

                    LibroDTO libro = new LibroDTO(
                            (String) modelTablaLibro.getValueAt(filaLibro, 0),
                            (String) modelTablaLibro.getValueAt(filaLibro, 1),
                            (GeneroLibro) modelTablaLibro.getValueAt(filaLibro, 2),
                            (Double) modelTablaLibro.getValueAt(filaLibro, 3),
                            (int)  modelTablaLibro.getValueAt(filaLibro, 4)
                    );

                    ClienteDTO cliente = new ClienteDTO(
                            (String) modelTablaCliente.getValueAt(filaCliente, 0),
                            (String) modelTablaCliente.getValueAt(filaCliente, 1),
                            (String) modelTablaCliente.getValueAt(filaCliente, 2)
                    );

                    LocalDateTime ahora = LocalDateTime.now();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    String hora = ahora.format(formatter);

                    int cantidadVenta = (Integer) Integer.parseInt(ventaCantidadtextField.getText());
                    Double precioTotal = cantidadVenta * libro.precio();

                    VentasDTO venta = new VentasDTO(
                            hora,
                            cliente,
                            libro,
                            cantidadVenta,
                            precioTotal
                    );

                    service.registrarVenta(venta, cantidadVenta);
                    JOptionPane.showMessageDialog(null, "Venta registrado exitosamente");
                    actualziarTablaVenta();
                    actualziarTablaLibro();
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        guardarCSV.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    service.guardarArhivos();
                    JOptionPane.showMessageDialog(null, "Arhivos guardados exitosamente");
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        cargarCSV.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try{
                    service.cargarArchivos();
                    actualziarTablaLibro();
                    actualziarTablaCliente();
                    actualziarTablaVenta();
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
    }

    private void configurarTablaLibro(){
        modelTablaLibro = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelTablaLibro.addColumn("Título");
        modelTablaLibro.addColumn("Autor");
        modelTablaLibro.addColumn("Género");
        modelTablaLibro.addColumn("Precio");
        modelTablaLibro.addColumn("Unidades");
        tablaLibro.setModel(modelTablaLibro);
    }

    private void actualziarTablaLibro(){
        modelTablaLibro.setRowCount(0);
        List<LibroDTO> libros = service.listarLibros();
        for(LibroDTO libro : libros){
            Object[] fila = new Object[]{
                    libro.titulo(),
                    libro.autor(),
                    libro.generoLibro(),
                    libro.precio(),
                    libro.cantidadDisponible()
            };
            modelTablaLibro.addRow(fila);
        }
    }

    private void configurarTablaCliente(){
        modelTablaCliente = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelTablaCliente.addColumn("Nombre");
        modelTablaCliente.addColumn("Cedula");
        modelTablaCliente.addColumn("Correo");
        tablaCliente.setModel(modelTablaCliente);
    }

    private void actualziarTablaCliente(){
        modelTablaCliente.setRowCount(0);
        List<ClienteDTO> clientes = service.listarClientes();
        for(ClienteDTO cliente : clientes){
            Object[] fila = new Object[]{
                    cliente.nombre(),
                    cliente.cedula(),
                    cliente.correo(),
            };
            modelTablaCliente.addRow(fila);
        }
    }

    private void configurarTablaVenta(){
        modelTablaVenta = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelTablaVenta.addColumn("Fecha");
        modelTablaVenta.addColumn("Cliente");
        modelTablaVenta.addColumn("Libro");
        modelTablaVenta.addColumn("Cantidad");
        modelTablaVenta.addColumn("Precio Total");
        tablaVenta.setModel(modelTablaVenta);
    }

    private void actualziarTablaVenta(){
        modelTablaVenta.setRowCount(0);
        List<VentasDTO> ventas = service.listarVentas();
        for(VentasDTO venta : ventas){
            Object[] fila = new Object[]{
                    venta.fecha(),
                    venta.cliente().nombre(),
                    venta.libro().titulo(),
                    venta.cantidad(),
                    venta.totalPagado()
            };
            modelTablaVenta.addRow(fila);
        }
    }
}
