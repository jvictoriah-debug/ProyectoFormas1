package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.logica.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;

// DAO que guarda los datos en una base de datos MySQL
// Para que funcione hay que agregar el conector mysql-connector-j al proyecto
//
// Estructura de la base de datos: una tabla por cada figura y cuerpo. Las columnas de
// medidas se llaman igual que los atributos que se usan en el calculo, y ademas se
// guarda el resultado del calculo:
//   circulos    (id, radio, perimetro, area)
//   rectangulos (id, base, altura, perimetro, area)
//   cuadrados   (id, lado, perimetro, area)
//   rombos      (id, diagonalMayor, diagonalMenor, perimetro, area)
//   triangulos  (id, ladoA, ladoB, ladoC, tipo, perimetro, area)
//               tipo = Equilatero, Isosceles o Escaleno segun los lados
//   cubos       (id, arista, perimetro, area, volumen)
//   cilindros   (id, radio, altura, perimetro, area, volumen)
//   tetraedros  (id, arista, perimetro, area, volumen)
//   esferas     (id, radio, perimetro, area, volumen)
//
// El id no se repite entre las tablas de figuras (ni entre las de cuerpos), asi se puede
// eliminar o modificar solo con el id. Al guardar se usa el id mayor de esas tablas + 1
public class FormaDAOMySQL implements FormaDAO {

    private static final String[] TABLAS_FIGURAS = {"circulos", "rectangulos", "cuadrados", "rombos", "triangulos"};
    private static final String[] TABLAS_CUERPOS = {"cubos", "cilindros", "tetraedros", "esferas"};

    private String url;
    private String usuario;
    private String clave;

    public FormaDAOMySQL(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection getConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    // Prueba la conexion y crea las tablas si no existen
    public boolean conectar() {
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();

            String figura = ", perimetro DOUBLE, area DOUBLE";
            String cuerpo = ", perimetro DOUBLE, area DOUBLE, volumen DOUBLE";
            crearTabla(st, "circulos", "radio DOUBLE NOT NULL" + figura);
            crearTabla(st, "rectangulos", "base DOUBLE NOT NULL, altura DOUBLE NOT NULL" + figura);
            crearTabla(st, "cuadrados", "lado DOUBLE NOT NULL" + figura);
            crearTabla(st, "rombos", "diagonalMayor DOUBLE NOT NULL, diagonalMenor DOUBLE NOT NULL" + figura);
            crearTabla(st, "triangulos", "ladoA DOUBLE NOT NULL, ladoB DOUBLE NOT NULL, ladoC DOUBLE NOT NULL, "
                    + "tipo VARCHAR(20)" + figura);
            crearTabla(st, "cubos", "arista DOUBLE NOT NULL" + cuerpo);
            crearTabla(st, "cilindros", "radio DOUBLE NOT NULL, altura DOUBLE NOT NULL" + cuerpo);
            crearTabla(st, "tetraedros", "arista DOUBLE NOT NULL" + cuerpo);
            crearTabla(st, "esferas", "radio DOUBLE NOT NULL" + cuerpo);

            migrarEstructuraAnterior(con, st);
            completarResultados(con);

            st.close();
            con.close();
            return true;
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a MySQL: " + e.getMessage());
            return false;
        }
    }

    private void crearTabla(Statement st, String tabla, String columnas) throws SQLException {
        st.execute("CREATE TABLE IF NOT EXISTS " + tabla + " (id INT PRIMARY KEY, " + columnas + ")");
    }

    // ---------------------------------------------------------------------------------
    // Migracion desde las estructuras anteriores de la base de datos
    // ---------------------------------------------------------------------------------

    // Versiones anteriores del programa usaban las tablas figuras y cuerpos:
    //  1) con las medidas en medida1, medida2 y medida3
    //  2) solo con id, tipo y resultados, y las medidas en las tablas de cada tipo
    // Si alguna existe, se pasan sus datos a las tablas de cada tipo y se eliminan
    private void migrarEstructuraAnterior(Connection con, Statement st) throws SQLException {
        // Las tablas de cada tipo creadas antes no tenian las columnas de resultados
        for (String tabla : TABLAS_FIGURAS) {
            if (!existeColumna(con, tabla, "area")) {
                st.execute("ALTER TABLE " + tabla + " ADD COLUMN perimetro DOUBLE, ADD COLUMN area DOUBLE");
            }
        }
        // La tabla triangulos creada antes no tenia la columna del tipo de triangulo
        if (!existeColumna(con, "triangulos", "tipo")) {
            st.execute("ALTER TABLE triangulos ADD COLUMN tipo VARCHAR(20) AFTER ladoC");
        }
        for (String tabla : TABLAS_CUERPOS) {
            if (!existeColumna(con, tabla, "area")) {
                st.execute("ALTER TABLE " + tabla
                        + " ADD COLUMN perimetro DOUBLE, ADD COLUMN area DOUBLE, ADD COLUMN volumen DOUBLE");
            }
        }

        if (existeTabla(con, "figuras")) {
            if (existeColumna(con, "figuras", "medida1")) {
                st.executeUpdate("INSERT IGNORE INTO circulos (id, radio) "
                        + "SELECT id, medida1 FROM figuras WHERE tipo = 'Circulo'");
                st.executeUpdate("INSERT IGNORE INTO rectangulos (id, base, altura) "
                        + "SELECT id, medida1, medida2 FROM figuras WHERE tipo = 'Rectangulo'");
                st.executeUpdate("INSERT IGNORE INTO cuadrados (id, lado) "
                        + "SELECT id, medida1 FROM figuras WHERE tipo = 'Cuadrado'");
                st.executeUpdate("INSERT IGNORE INTO rombos (id, diagonalMayor, diagonalMenor) "
                        + "SELECT id, medida1, medida2 FROM figuras WHERE tipo = 'Rombo'");
                st.executeUpdate("INSERT IGNORE INTO triangulos (id, ladoA, ladoB, ladoC) "
                        + "SELECT id, medida1, medida2, medida3 FROM figuras WHERE tipo = 'Triangulo'");
            }
            eliminarTablaAnterior(con, st, "figuras");
            System.out.println("Se migraron las figuras a la nueva estructura de la base de datos.");
        }

        if (existeTabla(con, "cuerpos")) {
            if (existeColumna(con, "cuerpos", "medida1")) {
                st.executeUpdate("INSERT IGNORE INTO cubos (id, arista) "
                        + "SELECT id, medida1 FROM cuerpos WHERE tipo = 'Cubo'");
                st.executeUpdate("INSERT IGNORE INTO cilindros (id, radio, altura) "
                        + "SELECT id, medida1, medida2 FROM cuerpos WHERE tipo = 'Cilindro'");
                st.executeUpdate("INSERT IGNORE INTO tetraedros (id, arista) "
                        + "SELECT id, medida1 FROM cuerpos WHERE tipo = 'Tetraedro'");
                st.executeUpdate("INSERT IGNORE INTO esferas (id, radio) "
                        + "SELECT id, medida1 FROM cuerpos WHERE tipo = 'Esfera'");
            }
            eliminarTablaAnterior(con, st, "cuerpos");
            System.out.println("Se migraron los cuerpos a la nueva estructura de la base de datos.");
        }
    }

    // Quita las llaves foraneas que apuntan a la tabla y despues la elimina
    private void eliminarTablaAnterior(Connection con, Statement st, String tabla) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
                "SELECT table_name, constraint_name FROM information_schema.referential_constraints "
                        + "WHERE constraint_schema = DATABASE() AND referenced_table_name = ?");
        ps.setString(1, tabla);
        ResultSet rs = ps.executeQuery();
        ArrayList<String> sentencias = new ArrayList<>();
        while (rs.next()) {
            sentencias.add("ALTER TABLE " + rs.getString(1) + " DROP FOREIGN KEY " + rs.getString(2));
        }
        rs.close();
        ps.close();
        for (String sql : sentencias) {
            st.execute(sql);
        }
        st.execute("DROP TABLE " + tabla);
    }

    // Calcula los resultados de los registros que los tengan vacios (null), por ejemplo
    // los que vienen de la estructura anterior o se guardaron con una version vieja
    private void completarResultados(Connection con) throws SQLException {
        for (Figura f : obtenerFiguras()) {
            ejecutar(con, "UPDATE " + tablaDe(tipoFigura(f)) + " SET perimetro = ?, area = ? "
                            + "WHERE id = ? AND (perimetro IS NULL OR area IS NULL)",
                    f.calcularPerimetro(), f.calcularArea(), f.getId());
            if (f instanceof Triangulo) {
                ejecutar(con, "UPDATE triangulos SET tipo = ? WHERE id = ? AND tipo IS NULL",
                        f.getNombre(), f.getId());
            }
        }
        for (Cuerpo c : obtenerCuerpos()) {
            ejecutar(con, "UPDATE " + tablaDe(tipoCuerpo(c)) + " SET perimetro = ?, area = ?, volumen = ? "
                            + "WHERE id = ? AND (perimetro IS NULL OR area IS NULL OR volumen IS NULL)",
                    c.calcularPerimetro(), c.calcularArea(), c.calcularVolumen(), c.getId());
        }
    }

    private boolean existeTabla(Connection con, String tabla) throws SQLException {
        return contar(con, "SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() AND table_name = ?", tabla) > 0;
    }

    private boolean existeColumna(Connection con, String tabla, String columna) throws SQLException {
        return contar(con, "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?", tabla, columna) > 0;
    }

    // ---------------------------------------------------------------------------------
    // Ayudantes
    // ---------------------------------------------------------------------------------

    // Ejecuta un INSERT, UPDATE o DELETE con los valores indicados
    private int ejecutar(Connection con, String sql, Object... valores) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
        int filas = ps.executeUpdate();
        ps.close();
        return filas;
    }

    // Ejecuta una consulta que devuelve un solo numero
    private int contar(Connection con, String sql, Object... valores) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
        ResultSet rs = ps.executeQuery();
        rs.next();
        int n = rs.getInt(1);
        rs.close();
        ps.close();
        return n;
    }

    // Devuelve el siguiente id libre: el mayor id de todas las tablas indicadas + 1
    private int siguienteId(Connection con, String[] tablas) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COALESCE(MAX(id), 0) + 1 FROM (");
        for (int i = 0; i < tablas.length; i++) {
            if (i > 0) {
                sql.append(" UNION ALL ");
            }
            sql.append("SELECT id FROM ").append(tablas[i]);
        }
        sql.append(") ids");
        return contar(con, sql.toString());
    }

    // Borra el id de todas las tablas indicadas. Devuelve true si se borro algun registro
    private boolean borrarDeTablas(Connection con, String[] tablas, int id) throws SQLException {
        int filas = 0;
        for (String tabla : tablas) {
            filas = filas + ejecutar(con, "DELETE FROM " + tabla + " WHERE id = ?", id);
        }
        return filas > 0;
    }

    // Nombre de la tabla segun el tipo. Ejemplo: Circulo -> circulos
    private String tablaDe(String tipo) {
        return tipo.toLowerCase() + "s";
    }

    // Devuelve el tipo de la figura
    private String tipoFigura(Figura figura) {
        // Cuadrado va antes que Rectangulo porque Cuadrado hereda de Rectangulo
        if (figura instanceof Cuadrado) return "Cuadrado";
        if (figura instanceof Rectangulo) return "Rectangulo";
        if (figura instanceof Circulo) return "Circulo";
        if (figura instanceof Rombo) return "Rombo";
        if (figura instanceof Triangulo) return "Triangulo";
        throw new IllegalArgumentException("Tipo de figura desconocido: " + figura);
    }

    // Devuelve el tipo del cuerpo
    private String tipoCuerpo(Cuerpo cuerpo) {
        if (cuerpo instanceof Cubo) return "Cubo";
        if (cuerpo instanceof Cilindro) return "Cilindro";
        if (cuerpo instanceof Tetraedro) return "Tetraedro";
        if (cuerpo instanceof Esfera) return "Esfera";
        throw new IllegalArgumentException("Tipo de cuerpo desconocido: " + cuerpo);
    }

    // Inserta la figura con sus medidas y resultados en la tabla que le corresponde
    private void insertarFigura(Connection con, int id, Figura figura) throws SQLException {
        double p = figura.calcularPerimetro();
        double a = figura.calcularArea();
        if (figura instanceof Cuadrado) {
            Cuadrado c = (Cuadrado) figura;
            ejecutar(con, "INSERT INTO cuadrados (id, lado, perimetro, area) VALUES (?, ?, ?, ?)",
                    id, c.getLado(), p, a);
        } else if (figura instanceof Rectangulo) {
            Rectangulo r = (Rectangulo) figura;
            ejecutar(con, "INSERT INTO rectangulos (id, base, altura, perimetro, area) VALUES (?, ?, ?, ?, ?)",
                    id, r.getBase(), r.getAltura(), p, a);
        } else if (figura instanceof Circulo) {
            Circulo c = (Circulo) figura;
            ejecutar(con, "INSERT INTO circulos (id, radio, perimetro, area) VALUES (?, ?, ?, ?)",
                    id, c.getRadio(), p, a);
        } else if (figura instanceof Rombo) {
            Rombo r = (Rombo) figura;
            ejecutar(con, "INSERT INTO rombos (id, diagonalMayor, diagonalMenor, perimetro, area) "
                            + "VALUES (?, ?, ?, ?, ?)",
                    id, r.getDiagonalMayor(), r.getDiagonalMenor(), p, a);
        } else if (figura instanceof Triangulo) {
            // El tipo (Equilatero, Isosceles o Escaleno) lo decide Triangulo.crearTriangulo
            // segun los lados, y queda guardado en el nombre de la figura
            Triangulo t = (Triangulo) figura;
            ejecutar(con, "INSERT INTO triangulos (id, ladoA, ladoB, ladoC, tipo, perimetro, area) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    id, t.getLadoA(), t.getLadoB(), t.getLadoC(), t.getNombre(), p, a);
        }
    }

    // Inserta el cuerpo con sus medidas y resultados en la tabla que le corresponde
    private void insertarCuerpo(Connection con, int id, Cuerpo cuerpo) throws SQLException {
        double p = cuerpo.calcularPerimetro();
        double a = cuerpo.calcularArea();
        double v = cuerpo.calcularVolumen();
        if (cuerpo instanceof Cubo) {
            ejecutar(con, "INSERT INTO cubos (id, arista, perimetro, area, volumen) VALUES (?, ?, ?, ?, ?)",
                    id, ((Cubo) cuerpo).getArista(), p, a, v);
        } else if (cuerpo instanceof Cilindro) {
            Cilindro c = (Cilindro) cuerpo;
            ejecutar(con, "INSERT INTO cilindros (id, radio, altura, perimetro, area, volumen) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    id, c.getRadio(), c.getAltura(), p, a, v);
        } else if (cuerpo instanceof Tetraedro) {
            ejecutar(con, "INSERT INTO tetraedros (id, arista, perimetro, area, volumen) VALUES (?, ?, ?, ?, ?)",
                    id, ((Tetraedro) cuerpo).getArista(), p, a, v);
        } else if (cuerpo instanceof Esfera) {
            ejecutar(con, "INSERT INTO esferas (id, radio, perimetro, area, volumen) VALUES (?, ?, ?, ?, ?)",
                    id, ((Esfera) cuerpo).getRadio(), p, a, v);
        }
    }

    // ---------------------------------------------------------------------------------
    // Metodos del DAO
    // ---------------------------------------------------------------------------------

    @Override
    public void guardarFigura(Figura figura) {
        try {
            Connection con = getConexion();
            con.setAutoCommit(false);
            try {
                int id = siguienteId(con, TABLAS_FIGURAS);
                insertarFigura(con, id, figura);
                con.commit();
                figura.setId(id);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al guardar la figura: " + e.getMessage());
        }
    }

    @Override
    public void guardarCuerpo(Cuerpo cuerpo) {
        try {
            Connection con = getConexion();
            con.setAutoCommit(false);
            try {
                int id = siguienteId(con, TABLAS_CUERPOS);
                insertarCuerpo(con, id, cuerpo);
                con.commit();
                cuerpo.setId(id);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al guardar el cuerpo: " + e.getMessage());
        }
    }

    // Como la figura puede cambiar de tipo (por ejemplo de Circulo a Rombo), se borra
    // el registro de la tabla anterior y se inserta en la tabla nueva con el mismo id
    @Override
    public void actualizarFigura(Figura figura) {
        try {
            Connection con = getConexion();
            con.setAutoCommit(false);
            try {
                if (borrarDeTablas(con, TABLAS_FIGURAS, figura.getId())) {
                    insertarFigura(con, figura.getId(), figura);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar la figura: " + e.getMessage());
        }
    }

    @Override
    public void actualizarCuerpo(Cuerpo cuerpo) {
        try {
            Connection con = getConexion();
            con.setAutoCommit(false);
            try {
                if (borrarDeTablas(con, TABLAS_CUERPOS, cuerpo.getId())) {
                    insertarCuerpo(con, cuerpo.getId(), cuerpo);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar el cuerpo: " + e.getMessage());
        }
    }

    @Override
    public ArrayList<Figura> obtenerFiguras() {
        ArrayList<Figura> lista = new ArrayList<>();
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT id, radio FROM circulos");
            while (rs.next()) {
                agregarFigura(lista, rs.getInt("id"), new Circulo(rs.getDouble("radio")));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, base, altura FROM rectangulos");
            while (rs.next()) {
                agregarFigura(lista, rs.getInt("id"),
                        new Rectangulo(rs.getDouble("base"), rs.getDouble("altura")));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, lado FROM cuadrados");
            while (rs.next()) {
                agregarFigura(lista, rs.getInt("id"), new Cuadrado(rs.getDouble("lado")));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, diagonalMayor, diagonalMenor FROM rombos");
            while (rs.next()) {
                agregarFigura(lista, rs.getInt("id"),
                        new Rombo(rs.getDouble("diagonalMayor"), rs.getDouble("diagonalMenor")));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, ladoA, ladoB, ladoC FROM triangulos");
            while (rs.next()) {
                agregarFigura(lista, rs.getInt("id"), Triangulo.crearTriangulo(
                        rs.getDouble("ladoA"), rs.getDouble("ladoB"), rs.getDouble("ladoC")));
            }
            rs.close();

            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al leer las figuras: " + e.getMessage());
        }
        // Se ordenan por id para que salgan en el orden en que se agregaron
        lista.sort(Comparator.comparingInt(Figura::getId));
        return lista;
    }

    @Override
    public ArrayList<Cuerpo> obtenerCuerpos() {
        ArrayList<Cuerpo> lista = new ArrayList<>();
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT id, arista FROM cubos");
            while (rs.next()) {
                agregarCuerpo(lista, rs.getInt("id"), new Cubo(new Cuadrado(rs.getDouble("arista"))));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, radio, altura FROM cilindros");
            while (rs.next()) {
                agregarCuerpo(lista, rs.getInt("id"),
                        new Cilindro(new Circulo(rs.getDouble("radio")), rs.getDouble("altura")));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, arista FROM tetraedros");
            while (rs.next()) {
                agregarCuerpo(lista, rs.getInt("id"), new Tetraedro(new Equilatero(rs.getDouble("arista"))));
            }
            rs.close();

            rs = st.executeQuery("SELECT id, radio FROM esferas");
            while (rs.next()) {
                agregarCuerpo(lista, rs.getInt("id"), new Esfera(rs.getDouble("radio")));
            }
            rs.close();

            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al leer los cuerpos: " + e.getMessage());
        }
        lista.sort(Comparator.comparingInt(Cuerpo::getId));
        return lista;
    }

    private void agregarFigura(ArrayList<Figura> lista, int id, Figura figura) {
        figura.setId(id);
        lista.add(figura);
    }

    private void agregarCuerpo(ArrayList<Cuerpo> lista, int id, Cuerpo cuerpo) {
        cuerpo.setId(id);
        lista.add(cuerpo);
    }

    @Override
    public boolean eliminarFigura(int id) {
        return eliminar(TABLAS_FIGURAS, id);
    }

    @Override
    public boolean eliminarCuerpo(int id) {
        return eliminar(TABLAS_CUERPOS, id);
    }

    private boolean eliminar(String[] tablas, int id) {
        try {
            Connection con = getConexion();
            boolean eliminado = borrarDeTablas(con, tablas, id);
            con.close();
            return eliminado;
        } catch (SQLException e) {
            System.out.println("Error al eliminar el registro: " + e.getMessage());
            return false;
        }
    }

    // Borra todos los registros de todas las tablas
    @Override
    public void borrarTodo() {
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();
            for (String tabla : TABLAS_FIGURAS) {
                st.executeUpdate("DELETE FROM " + tabla);
            }
            for (String tabla : TABLAS_CUERPOS) {
                st.executeUpdate("DELETE FROM " + tabla);
            }
            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al borrar los datos: " + e.getMessage());
        }
    }
}
