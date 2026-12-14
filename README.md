# Proyecto Maven con Java 21 y JUnit 5

Integrantes del equipo:
Canto Palacios Carol Estefany
Sánchez Barrera Juan Antonio

[![CircleCI](https://dl.circleci.com/status-badge/img/gh/jun1sara06/java21-maven-app-CRUD/tree/main.svg?style=svg)](https://dl.circleci.com/status-badge/redirect/gh/jun1sara06/java21-maven-app-CRUD/tree/main)

Proyecto CRUD de usuarios configurado para **Java 21** utilizando **Apache Maven**, **JUnit 5** (Jupiter), **Mockito**, **DBUnit** y **Selenium WebDriver**.

## Requisitos

- **JDK 21** instalado y configurado en el PATH (`java -version`).
- **Apache Maven 3.8+** instalado (`mvn -version`).
- **Docker** (para levantar la base de datos MySQL requerida por las pruebas de integracion).
- **Google Chrome** instalado (para ejecutar las pruebas funcionales en modo headless).

## Estructura del Proyecto

```text
java21-maven-app/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── example/
    │               ├── App.java
    │               ├── config/
    │               ├── dao/
    │               ├── excepcion/
    │               ├── modelo/
    │               └── servicio/
    └── test/
        ├── java/
        │   └── com/
        │       └── example/
        │           ├── funcionales/
        │           ├── integracion/
        │           └── unitcrud/
        └── resources/
            └── datasets/
```

## Configuracion de Base de Datos (Pruebas de Integracion)

Levantar el contenedor de MySQL en el puerto `3306` sin password:

```bash
docker run -d --name mysql-crud -e MYSQL_ALLOW_EMPTY_PASSWORD=yes -p 3306:3306 mysql:8.0
```

Si se utiliza una instancia local de MySQL con password propio, se puede indicar al ejecutar Maven:

```bash
mvn verify -Ddb.password=tu_password
```

## Comandos Comunes

- **Compilar el proyecto:**
  ```bash
  mvn clean compile
  ```

- **Ejecutar pruebas unitarias (9 pruebas):**
  ```bash
  mvn test
  ```

- **Ejecutar suite completa: unitarias (9), integracion (5) y funcionales (6):**
  ```bash
  mvn verify
  ```

- **Empaquetar en un archivo JAR:**
  ```bash
  mvn clean package
  ```

- **Ejecutar la aplicacion empaquetada:**
  ```bash
  java -jar target/java21-maven-app-1.0.0-SNAPSHOT.jar
  ```