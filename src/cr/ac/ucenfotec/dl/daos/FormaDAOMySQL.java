package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.logica.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// DAO que guarda los datos en una base de datos MySQL
// Para que funcione hay que agregar el conector mysql-connector-j al proyecto
public class FormaDAOMySQL implements FormaDAO {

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
            st.execute("CREATE TABLE IF NOT EXISTS figuras ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, tipo VARCHAR(20), "
                    + "medida1 DOUBLE, medida2 DOUBLE, medida3 DOUBLE)");
            st.execute("CREATE TABLE IF NOT EXISTS cuerpos ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, tipo VARCHAR(20), "
                    + "medida1 DOUBLE, medida2 DOUBLE)");
            st.close();
            con.close();
            return true;
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a MySQL: " + e.getMessage());
            return false;
        }
    }

    // Devuelve el tipo de la figura como se guarda en la tabla
    private String tipoFigura(Figura figura) {
        if (figura instanceof Cuadrado) return "Cuadrado";
        if (figura instanceof Rectangulo) return "Rectangulo";
        if (figura instanceof Circulo) return "Circulo";
        if (figura instanceof Rombo) return "Rombo";
        if (figura instanceof Triangulo) return "Triangulo";
        return "";
    }

    // Devuelve las 3 medidas de la figura (las que no usa quedan en 0)
    private double[] medidasFigura(Figura figura) {
        double[] m = new double[3];
        if (figura instanceof Cuadrado) {
            m[0] = ((Cuadrado) figura).getLado();
        } else if (figura instanceof Rectangulo) {
            m[0] = ((Rectangulo) figura).getBase();
            m[1] = ((Rectangulo) figura).getAltura();
        } else if (figura instanceof Circulo) {
            m[0] = ((Circulo) figura).getRadio();
        } else if (figura instanceof Rombo) {
            m[0] = ((Rombo) figura).getDiagonalMayor();
            m[1] = ((Rombo) figura).getDiagonalMenor();
        } else if (figura instanceof Triangulo) {
            m[0] = ((Triangulo) figura).getLadoA();
            m[1] = ((Triangulo) figura).getLadoB();
            m[2] = ((Triangulo) figura).getLadoC();
        }
        return m;
    }

    // Devuelve el tipo del cuerpo como se guarda en la tabla
    private String tipoCuerpo(Cuerpo cuerpo) {
        if (cuerpo instanceof Cubo) return "Cubo";
        if (cuerpo instanceof Cilindro) return "Cilindro";
        if (cuerpo instanceof Tetraedro) return "Tetraedro";
        if (cuerpo instanceof Esfera) return "Esfera";
        return "";
    }

    // Devuelve las 2 medidas del cuerpo (las que no usa quedan en 0)
    private double[] medidasCuerpo(Cuerpo cuerpo) {
        double[] m = new double[2];
        if (cuerpo instanceof Cubo) {
            m[0] = ((Cubo) cuerpo).getArista();
        } else if (cuerpo instanceof Cilindro) {
            m[0] = ((Cilindro) cuerpo).getRadio();
            m[1] = ((Cilindro) cuerpo).getAltura();
        } else if (cuerpo instanceof Tetraedro) {
            m[0] = ((Tetraedro) cuerpo).getArista();
        } else if (cuerpo instanceof Esfera) {
            m[0] = ((Esfera) cuerpo).getRadio();
        }
        return m;
    }

    @Override
    public void guardarFigura(Figura figura) {
        double[] m = medidasFigura(figura);
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO figuras (tipo, medida1, medida2, medida3) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, tipoFigura(figura));
            ps.setDouble(2, m[0]);
            ps.setDouble(3, m[1]);
            ps.setDouble(4, m[2]);
            ps.executeUpdate();
            ResultSet claves = ps.getGeneratedKeys();
            if (claves.next()) {
                figura.setId(claves.getInt(1));
            }
            claves.close();
            ps.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al guardar la figura: " + e.getMessage());
        }
    }

    @Override
    public void guardarCuerpo(Cuerpo cuerpo) {
        double[] m = medidasCuerpo(cuerpo);
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO cuerpos (tipo, medida1, medida2) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, tipoCuerpo(cuerpo));
            ps.setDouble(2, m[0]);
            ps.setDouble(3, m[1]);
            ps.executeUpdate();
            ResultSet claves = ps.getGeneratedKeys();
            if (claves.next()) {
                cuerpo.setId(claves.getInt(1));
            }
            claves.close();
            ps.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al guardar el cuerpo: " + e.getMessage());
        }
    }

    @Override
    public void actualizarFigura(Figura figura) {
        double[] m = medidasFigura(figura);
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE figuras SET tipo = ?, medida1 = ?, medida2 = ?, medida3 = ? WHERE id = ?");
            ps.setString(1, tipoFigura(figura));
            ps.setDouble(2, m[0]);
            ps.setDouble(3, m[1]);
            ps.setDouble(4, m[2]);
            ps.setInt(5, figura.getId());
            ps.executeUpdate();
            ps.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al actualizar la figura: " + e.getMessage());
        }
    }

    @Override
    public void actualizarCuerpo(Cuerpo cuerpo) {
        double[] m = medidasCuerpo(cuerpo);
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE cuerpos SET tipo = ?, medida1 = ?, medida2 = ? WHERE id = ?");
            ps.setString(1, tipoCuerpo(cuerpo));
            ps.setDouble(2, m[0]);
            ps.setDouble(3, m[1]);
            ps.setInt(4, cuerpo.getId());
            ps.executeUpdate();
            ps.close();
            con.close();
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
            ResultSet rs = st.executeQuery("SELECT * FROM figuras");
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                double m1 = rs.getDouble("medida1");
                double m2 = rs.getDouble("medida2");
                double m3 = rs.getDouble("medida3");
                Figura figura = null;

                if (tipo.equals("Circulo")) {
                    figura = new Circulo(m1);
                } else if (tipo.equals("Rectangulo")) {
                    figura = new Rectangulo(m1, m2);
                } else if (tipo.equals("Cuadrado")) {
                    figura = new Cuadrado(m1);
                } else if (tipo.equals("Rombo")) {
                    figura = new Rombo(m1, m2);
                } else if (tipo.equals("Triangulo")) {
                    figura = Triangulo.crearTriangulo(m1, m2, m3);
                }
                if (figura != null) {
                    figura.setId(rs.getInt("id"));
                    lista.add(figura);
                }
            }
            rs.close();
            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al leer las figuras: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public ArrayList<Cuerpo> obtenerCuerpos() {
        ArrayList<Cuerpo> lista = new ArrayList<>();
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM cuerpos");
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                double m1 = rs.getDouble("medida1");
                double m2 = rs.getDouble("medida2");
                Cuerpo cuerpo = null;

                if (tipo.equals("Cubo")) {
                    cuerpo = new Cubo(new Cuadrado(m1));
                } else if (tipo.equals("Cilindro")) {
                    cuerpo = new Cilindro(new Circulo(m1), m2);
                } else if (tipo.equals("Tetraedro")) {
                    cuerpo = new Tetraedro(new Equilatero(m1));
                } else if (tipo.equals("Esfera")) {
                    cuerpo = new Esfera(m1);
                }
                if (cuerpo != null) {
                    cuerpo.setId(rs.getInt("id"));
                    lista.add(cuerpo);
                }
            }
            rs.close();
            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al leer los cuerpos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean eliminarFigura(int id) {
        return eliminarPorId("figuras", id);
    }

    @Override
    public boolean eliminarCuerpo(int id) {
        return eliminarPorId("cuerpos", id);
    }

    // Borra un registro de la tabla indicada segun su id
    private boolean eliminarPorId(String tabla, int id) {
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement("DELETE FROM " + tabla + " WHERE id = ?");
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            ps.close();
            con.close();
            return filas > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar el registro: " + e.getMessage());
            return false;
        }
    }

    // Borra todos los registros de las dos tablas
    @Override
    public void borrarTodo() {
        try {
            Connection con = getConexion();
            Statement st = con.createStatement();
            st.executeUpdate("DELETE FROM figuras");
            st.executeUpdate("DELETE FROM cuerpos");
            st.close();
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al borrar los datos: " + e.getMessage());
        }
    }
}
