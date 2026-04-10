# Biblioteca Digital UNTEC

Aplicación web dinámica desarrollada en **Java EE** como parte del **Módulo 5: Desarrollo de aplicaciones web dinámicas en Java** — Universidad UNTEC.

---

## Estructura del Proyecto (patrón MVC)

```
BibliotecaDigital/
├── pom.xml
└── src/main/
    ├── java/untec/
    │   ├── model/                     ← MODELO
    │   │   ├── Libro.java
    │   │   ├── Usuario.java
    │   │   └── Prestamo.java
    │   ├── dao/                       ← CAPA DE ACCESO A DATOS
    │   │   ├── LibroDAO.java
    │   │   ├── UsuarioDAO.java
    │   │   └── PrestamoDAO.java
    │   ├── controller/                ← CONTROLADORES (Servlets)
    │   │   ├── LoginServlet.java
    │   │   ├── LogoutServlet.java
    │   │   ├── LibroServlet.java
    │   │   └── PrestamoServlet.java
    │   └── util/
    │       ├── DatabaseConnection.java  ← Singleton JDBC + H2
    │       └── AuthFilter.java          ← Filtro de sesión
    └── webapp/
        ├── index.jsp                  ← Login (VISTA)
        ├── css/estilos.css
        └── WEB-INF/
            ├── web.xml
            └── views/                 ← VISTAS JSP + JSTL
                ├── header.jsp
                ├── footer.jsp
                ├── error403.jsp
                ├── libros/lista.jsp
                └── prestamos/lista.jsp
```

---

## Requisitos

| Herramienta          | Versión mínima |
|----------------------|---------------|
| JDK                  | 17+           |
| Maven                | 3.8+          |
| Apache Tomcat        | 10.1+         |
| Eclipse EE (opcional)| 2023-09+      |

> La base de datos **H2 embebida** no requiere instalación adicional. Se crea en memoria al arrancar la aplicación con datos de ejemplo precargados.

---

## Compilar y generar el WAR

```bash
# Desde la raíz del proyecto
mvn clean package

# El archivo WAR queda en:
target/BibliotecaDigital.war
```

---

## Despliegue en Apache Tomcat

### Opción A — Tomcat Manager (recomendado)

1. Iniciar Tomcat: `$TOMCAT_HOME/bin/startup.sh` (Linux/Mac) o `startup.bat` (Windows).
2. Abrir `http://localhost:8080/manager/html`.
3. En la sección **WAR file to deploy**, seleccionar `target/BibliotecaDigital.war`.
4. Clic en **Deploy**.
5. Acceder a: `http://localhost:8080/BibliotecaDigital/`

### Opción B — Copia directa

```bash
cp target/BibliotecaDigital.war $TOMCAT_HOME/webapps/
# Tomcat lo despliega automáticamente
```

### Opción C — Desde Eclipse EE

1. Importar proyecto → *Existing Maven Projects*.
2. Clic derecho en el proyecto → *Run As* → *Run on Server*.
3. Seleccionar servidor Tomcat 10.1 configurado en el IDE.

---

## Cuentas de prueba

| Rol         | Email                  | Contraseña      | Permisos                          |
|-------------|------------------------|-----------------|-----------------------------------|
| Admin       | admin@untec.cl         | admin123        | Ver todo, agregar/eliminar libros |
| Estudiante  | maria@untec.cl         | estudiante123   | Ver catálogo, pedir/devolver      |
| Estudiante  | juan@untec.cl          | estudiante123   | Ver catálogo, pedir/devolver      |

---

## Flujo de navegación

```
/ (index.jsp)
  └── POST /login
        ├── credenciales válidas  →  /libros  (catálogo)
        │     ├── buscar libros   →  GET /libros?accion=buscar&q=...
        │     ├── agregar libro   →  POST /libros [solo ADMIN]
        │     ├── eliminar libro  →  POST /libros [solo ADMIN]
        │     └── pedir prestado  →  POST /prestamos?accion=prestar
        ├── /prestamos            (lista préstamos)
        │     └── devolver        →  POST /prestamos?accion=devolver
        └── /logout               (invalida sesión)
```

---

## Conceptos aplicados por lección

| Lección | Concepto                | Implementación                          |
|---------|-------------------------|-----------------------------------------|
| 1       | Proyecto Dynamic Web    | Estructura Maven WAR, web.xml           |
| 2       | JSP + JSTL              | `c:forEach`, `c:if`, `c:choose`, `c:out`|
| 3       | Servlets GET/POST       | `LoginServlet`, `LibroServlet`, etc.    |
| 4       | DAO + JDBC              | `LibroDAO`, `PrestamoDAO`, transacciones|
| 5       | Patrón MVC              | model / dao / controller / views        |
| 6       | Despliegue WAR          | `pom.xml` → `maven-war-plugin`          |

---

## Entregables

- [x] Código fuente completo (`src/`)
- [x] `pom.xml` para generar `BibliotecaDigital.war`
- [x] `README.md` con instrucciones de uso y despliegue
- [x] Base de datos H2 embebida con datos de ejemplo
