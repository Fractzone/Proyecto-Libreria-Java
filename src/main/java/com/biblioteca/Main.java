package com.biblioteca;

import com.biblioteca.datos.repository.IRepository;
import com.biblioteca.datos.repository.RepositoryListImp;
import com.biblioteca.datos.repository.RepositoryMapImp;
import com.biblioteca.negocio.Service;
import com.biblioteca.presentacion.MenuPrincipal;

import java.awt.*;


public class Main {
    static void main() {
        IRepository repoLibros = new RepositoryMapImp();
        IRepository repoAutor = new RepositoryMapImp();
        IRepository repoVetnas =  new RepositoryListImp();
        Service service = new Service(repoLibros, repoAutor, repoVetnas);
        MenuPrincipal vista = new MenuPrincipal(service);
        vista.setVisible(true);
    }
}
