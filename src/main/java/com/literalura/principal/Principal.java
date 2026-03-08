package com.literalura.principal;

import com.literalura.dto.Datos;
import com.literalura.dto.DatosAutor;
import com.literalura.dto.DatosLibro;
import com.literalura.model.Autor;
import com.literalura.model.Libro;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LibroRepository;
import com.literalura.service.ConsumoAPI;
import com.literalura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private final Scanner teclado = new Scanner(System.in);
    private final String URL_BASE = "https://gutendex.com/books/?search=";

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final ConsumoAPI consumoAPI;
    private final ConvierteDatos convierteDatos;

    public Principal(LibroRepository libroRepository,
                     AutorRepository autorRepository,
                     ConsumoAPI consumoAPI,
                     ConvierteDatos convierteDatos) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.consumoAPI = consumoAPI;
        this.convierteDatos = convierteDatos;
    }

    public void muestraElMenu() {
        var opcion = -1;

        while (opcion != 0) {
            var menu = """
                    
                    Elija la opción a través de su número:
                    1- buscar libro por título
                    2- listar libros registrados
                    3- listar autores registrados
                    4- listar autores vivos en un determinado año
                    5- listar libros por idioma
                    0- salir
                    """;

            System.out.println(menu);

            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Opción inválida");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroWeb();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosPorAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicación...");
                default -> System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroWeb() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        var tituloLibro = teclado.nextLine().trim();

        if (tituloLibro.isBlank()) {
            System.out.println("Debes escribir un título válido");
            return;
        }

        var json = consumoAPI.obtenerDatos(URL_BASE + tituloLibro.replace(" ", "%20"));
        var datos = convierteDatos.obtenerDatos(json, Datos.class);

        if (datos == null || datos.resultados() == null || datos.resultados().isEmpty()) {
            System.out.println("Libro no encontrado");
            return;
        }

        DatosLibro datosLibro = datos.resultados().get(0);

        if (libroRepository.existsByTituloIgnoreCase(datosLibro.titulo())) {
            System.out.println("Ese libro ya está registrado");
            return;
        }

        DatosAutor datosAutor = datosLibro.autores().isEmpty() ? null : datosLibro.autores().get(0);

        if (datosAutor == null) {
            System.out.println("El libro no tiene autor disponible");
            return;
        }

        String idioma = datosLibro.idiomas().isEmpty() ? "desconocido" : datosLibro.idiomas().get(0);

        Optional<Autor> autorExistente = autorRepository.findByNombreIgnoreCase(datosAutor.nombre());

        Autor autor = autorExistente.orElseGet(() -> {
            Autor nuevoAutor = new Autor(datosAutor);
            return autorRepository.save(nuevoAutor);
        });

        Libro libro = new Libro(datosLibro, idioma, autor);
        libroRepository.save(libro);

        System.out.println("----- LIBRO -----");
        System.out.println("Título: " + libro.getTitulo());
        System.out.println("Autor: " + libro.getAutor().getNombre());
        System.out.println("Idioma: " + libro.getIdioma());
        System.out.println("Numero de descargas: " + libro.getNumeroDescargas());
        System.out.println("-----------------");
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados");
            return;
        }

        libros.forEach(libro -> {
            System.out.println("----- LIBRO -----");
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor: " + libro.getAutor().getNombre());
            System.out.println("Idioma: " + libro.getIdioma());
            System.out.println("Numero de descargas: " + libro.getNumeroDescargas());
            System.out.println("-----------------");
        });
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados");
            return;
        }

        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosPorAnio() {
        System.out.println("Escribe el año vivo de autor(es) que deseas buscar:");
        try {
            int anio = Integer.parseInt(teclado.nextLine());
            List<Autor> autores = autorRepository.autoresVivosEnAnio(anio);

            if (autores.isEmpty()) {
                System.out.println("No se encontraron autores vivos en ese año");
                return;
            }

            autores.forEach(System.out::println);
        } catch (NumberFormatException e) {
            System.out.println("Debes ingresar un año válido");
        }
    }

    private void listarLibrosPorIdioma() {
        var menuIdiomas = """
                
                Ingresa el idioma para buscar los libros:
                es - español
                en - inglés
                fr - francés
                pt - portugués
                """;

        System.out.println(menuIdiomas);
        var idioma = teclado.nextLine().trim().toLowerCase();

        List<Libro> libros = libroRepository.findByIdiomaIgnoreCase(idioma);

        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros para ese idioma");
            return;
        }

        libros.forEach(libro -> {
            System.out.println("----- LIBRO -----");
            System.out.println("Título: " + libro.getTitulo());
            System.out.println("Autor: " + libro.getAutor().getNombre());
            System.out.println("Idioma: " + libro.getIdioma());
            System.out.println("Numero de descargas: " + libro.getNumeroDescargas());
            System.out.println("-----------------");
        });
    }
}
