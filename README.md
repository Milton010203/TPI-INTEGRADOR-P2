# Sistema de Gestión de Empresas

Trabajo Práctico Integrador — Programación II  
Este proyecto implementa un sistema CRUD en Java con una relación uno a uno entre *Empresa* y *Domicilio Fiscal*, utilizando MySQL y una arquitectura por capas.  
El objetivo principal es mostrar un diseño organizado, coherente y transaccional que permita mantener la integridad de los datos.

---

## 1. Estructura del Proyecto

El sistema está dividido en cinco paquetes principales. Cada uno cumple un rol específico dentro de la aplicación:

### ● config
Incluye la clase `DatabaseConnection`, encargada de contener la configuración necesaria para conectarse a MySQL.  
Tener esta configuración en un único archivo facilita el mantenimiento y evita repetir código en otras clases.

### ● entities
Contiene las clases que representan los datos reales del sistema: `Empresa` y `DomicilioFiscal`.  
Ambas reflejan la estructura de la base de datos y están diseñadas siguiendo el modelo UML.  
Sus métodos permiten manipular datos, validar su contenido y mostrarlos de forma legible en consola.

### ● dao
Este paquete implementa el acceso directo a la base de datos.  
Incluye:
- `GenericDao`
- `EmpresaDao`
- `DomicilioFiscalDao`

Aquí se ejecutan las consultas SQL y se traducen los resultados en objetos Java.  
Además, se incorporan métodos específicos como buscar una empresa por CUIT o verificar si un domicilio está asociado a otra entidad.

### ● service
En este paquete se encuentra la lógica de negocio.  
Sus responsabilidades principales son:
- Validar los datos antes de enviarlos al DAO.
- Controlar transacciones (`commit` / `rollback`).
- Coordinar operaciones compuestas (por ejemplo, crear una empresa junto con su domicilio).

Esta capa permite que las reglas del sistema se encuentren organizadas y sean fáciles de mantener, logrando un comportamiento consistente entre las distintas operaciones.

### ● main
Contiene `AppMenu`, la interfaz de consola que permite al usuario interactuar con el sistema.  
El menú guía paso a paso al usuario para crear, listar, buscar, actualizar o eliminar registros.  
También gestiona errores habituales, como valores vacíos o formatos incorrectos, y asegura que el programa continúe funcionando sin interrupciones.

---

## 2. Scripts SQL incluidos

En el proyecto se utilizaron dos scripts SQL:

- **create_schema.sql**  
  Crea la base de datos y las tablas requeridas, definiendo la relación 1→1 mediante una clave foránea única.

- **insert_data.sql**  
  Inserta datos de ejemplo que permiten probar el sistema de forma inmediata.

Ambos se pueden ejecutar desde MySQL Workbench o cualquier cliente SQL equivalente.

---

## 3. Configuración de la Conexión a la Base de Datos

Para que la aplicación funcione correctamente, es necesario configurar los datos de MySQL en: src/config/DatabaseConnection.java

Allí deben reemplazarse:
- usuario  
- contraseña  
- puerto (si es distinto del estándar)

Luego de actualizar estos valores, el sistema podrá conectarse correctamente.

---

## 4. Cómo ejecutar el proyecto

1. Abrir NetBeans.
2. Importar el proyecto.
3. Verificar que MySQL esté en funcionamiento.
4. Ejecutar primero `create_schema.sql` y luego `insert_data.sql`.
5. Abrir la clase `AppMenu` dentro del paquete `main`.
6. Ejecutar la aplicación para comenzar a utilizar el menú.

---

## 5. Integrantes

- **Lisandro Alarcón**  
- **Manuel Barrera**  
- **Federico Almuina**  
- **Milton Alvarez**

---

## 6. Link del video
- https://www.youtube.com/watch?v=_zp3cE7qz1U

## 7. Dependencia JDBC (MySQL Connector)

Para que el proyecto pueda comunicarse con la base de datos MySQL, es necesario contar con el archivo **MySQL Connector/J**, que es el controlador JDBC oficial de MySQL.

### Cómo instalarlo en NetBeans
1. Descargar la versión estable desde la página oficial de MySQL.  
2. Extraer el archivo .zip descargado.  
3. Dentro de la carpeta "lib" se encuentra el archivo:  
   **mysql-connector-j-8.x.x.jar**
4. En NetBeans, hacer click derecho en **Libraries** → **Add JAR/Folder**.  
6. Agregar el archivo `.jar` del conector.