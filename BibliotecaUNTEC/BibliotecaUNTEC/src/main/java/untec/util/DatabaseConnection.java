package untec.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestión de la conexión a la base de datos H2 embebida.
 * Aplica el patrón Singleton para garantizar una única conexión activa.
 *
 * <p>Al iniciar, ejecuta el script DDL/DML de inicialización con datos de ejemplo.</p>
 *
 * @author UNTEC
 * @version 1.0
 */
public class DatabaseConnection {

    private static final String JDBC_URL =
            "jdbc:h2:mem:biblioteca;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASS = "";

    private static DatabaseConnection instancia;
    private Connection conexion;

    /**
     * Constructor privado: carga el driver, abre la conexión y crea el esquema inicial.
     */
    private DatabaseConnection() {
        try {
            Class.forName("org.h2.Driver");
            conexion = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
            inicializarEsquema();
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos H2: " + e.getMessage(), e);
        }
    }

    /**
     * Retorna la instancia única del gestor de conexión.
     *
     * @return instancia Singleton de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instancia == null || instancia.isConexionCerrada()) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    /**
     * Retorna la conexión JDBC activa.
     *
     * @return objeto {@link Connection}
     */
    public Connection getConexion() {
        return conexion;
    }

    private boolean isConexionCerrada() {
        try {
            return conexion == null || conexion.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    /**
     * Crea las tablas y carga datos iniciales de ejemplo.
     */
    private void inicializarEsquema() throws SQLException {
        try (Statement st = conexion.createStatement()) {

            // ── Tabla: usuarios ──────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id       INT AUTO_INCREMENT PRIMARY KEY,
                    nombre   VARCHAR(100) NOT NULL,
                    email    VARCHAR(150) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    rol      VARCHAR(20)  NOT NULL DEFAULT 'ESTUDIANTE'
                )
            """);

            // ── Tabla: libros ────────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS libros (
                    id                INT AUTO_INCREMENT PRIMARY KEY,
                    titulo            VARCHAR(200) NOT NULL,
                    autor             VARCHAR(150) NOT NULL,
                    isbn              VARCHAR(20),
                    categoria         VARCHAR(80),
                    anio_publicacion  INT,
                    disponible        BOOLEAN NOT NULL DEFAULT TRUE
                )
            """);

            // ── Tabla: prestamos ─────────────────────────────────────────
            st.execute("""
                CREATE TABLE IF NOT EXISTS prestamos (
                    id               INT AUTO_INCREMENT PRIMARY KEY,
                    libro_id         INT NOT NULL,
                    usuario_id       INT NOT NULL,
                    fecha_prestamo   DATE NOT NULL,
                    fecha_devolucion DATE NOT NULL,
                    fecha_devuelta   DATE,
                    estado           VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
                    FOREIGN KEY (libro_id)   REFERENCES libros(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                )
            """);

            // ── Datos de ejemplo ─────────────────────────────────────────
            st.execute("""
                MERGE INTO usuarios(nombre, email, password, rol)
                KEY(email) VALUES
                  ('Administrador', 'admin@untec.cl', 'admin123', 'ADMIN'),
                  ('María García',  'maria@untec.cl', 'estudiante123', 'ESTUDIANTE'),
                  ('Juan Torres',   'juan@untec.cl',  'estudiante123', 'ESTUDIANTE')
            """);

            st.execute("""
                MERGE INTO libros(titulo, autor, isbn, categoria, anio_publicacion, disponible)
                KEY(isbn) VALUES
                  ('Clean Code',                      'Robert C. Martin', '978-0132350884', 'Programación', 2008, TRUE),
                  ('The Pragmatic Programmer',         'Andrew Hunt',      '978-0201616224', 'Programación', 1999, TRUE),
                  ('Design Patterns',                  'GoF',              '978-0201633610', 'Arquitectura', 1994, FALSE),
                  ('Introduction to Algorithms',       'CLRS',             '978-0262033848', 'Algoritmos',   2009, TRUE),
                  ('Database System Concepts',         'Silberschatz',     '978-0078022159', 'Bases de datos',2019, TRUE),
                  ('Java: The Complete Reference',     'Herbert Schildt',  '978-1260463415', 'Java',         2021, TRUE),
                  ('Effective Java',                   'Joshua Bloch',     '978-0134685991', 'Java',         2018, TRUE),
                  ('Spring in Action',                 'Craig Walls',      '978-1617294945', 'Frameworks',   2022, FALSE)
            """);
        }
    }
}
