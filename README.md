# LiterAlura

Catalogo de libros por consola desarrollado con Java y Spring Boot.  
La aplicacion consulta la API de Gutendex, guarda libros y autores en MySQL y permite realizar busquedas y listados desde un menu interactivo.

## Funcionalidades

- Buscar libro por titulo
- Listar libros registrados
- Listar autores registrados
- Listar autores vivos en un determinado anio
- Listar libros por idioma

## Tecnologias utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- MySQL
- Jackson
- HttpClient

## Configuracion de base de datos

La aplicacion usa variables de entorno para conectarse a la base de datos.

En `application.properties`:

```properties
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}
```


Variables de entorno necesarias
Debes definir estas 3 variables antes de ejecutar el proyecto:

```
DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD
```

Crear la base de datos
Antes de iniciar la aplicacion, crea la base de datos en MySQL:

```CREATE DATABASE literalura;```

## Como ejecutar el proyecto
Clona o descarga el proyecto.
Crea la base de datos literalura.
Configura las variables de entorno.
Ejecuta la aplicacion desde IntelliJ IDEA o desde tu herramienta preferida.

## Menu de la aplicacion
La aplicacion se ejecuta por consola y muestra un menu como este:

```
Elija la opcion a traves de su numero:
1- buscar libro por titulo
2- listar libros registrados
3- listar autores registrados
4- listar autores vivos en un determinado anio
5- listar libros por idioma
0- salir
```

## Notas
-La aplicacion toma solo el primer autor devuelto por la API para simplificar la persistencia.
-La aplicacion toma solo el primer idioma del libro.
-Si un libro ya fue registrado, no se vuelve a guardar.

## Autor
Proyecto desarrollado como parte del challenge LiterAlura.