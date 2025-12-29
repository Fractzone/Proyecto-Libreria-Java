package com.biblioteca.presentacion;

import com.biblioteca.negocio.DTOs.LibroDTO;
import com.biblioteca.negocio.Service;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class BuscarLibro extends JFrame {
    private JPanel JPanelBuscar;
    private JTextField BusquedatextField;
    private JTable tablaBusqueda;

    private final Service service;
    private DefaultTableModel model;

    public BuscarLibro(Service service){
        this.service = service;

        setLocationRelativeTo(null);
        setContentPane(JPanelBuscar);
        setTitle("Buscar Libro");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        configurarTablaLibro();
        actualziarTablaLibro("");

        BusquedatextField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String buscarLibro = BusquedatextField.getText();
                actualziarTablaLibro(buscarLibro);
            }
        });
    }

    private void configurarTablaLibro(){
        model = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.addColumn("Título");
        model.addColumn("Autor");
        model.addColumn("Género");
        model.addColumn("Precio");
        model.addColumn("Unidades");
        tablaBusqueda.setModel(model);
    }

    private void actualziarTablaLibro(String terminoBusqueda){
        model.setRowCount(0);
        List<LibroDTO> libros = service.buscarLibros(terminoBusqueda);
        for(LibroDTO libro : libros){
            Object[] fila = new Object[]{
                    libro.titulo(),
                    libro.autor(),
                    libro.generoLibro(),
                    libro.precio(),
                    libro.cantidadDisponible()
            };
            model.addRow(fila);
        }
    }
}
