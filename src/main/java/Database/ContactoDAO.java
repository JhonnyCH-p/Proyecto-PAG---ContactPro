package Database;

import Model.Cliente;
import Model.Contacto;
import Model.Proveedor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class ContactoDAO {

    private static int idUsuarioActual = 1; // Se debe asignar después del login

    public static void setIdUsuarioActual(int idUsuario) {
        idUsuarioActual = idUsuario;
    }

    public static ObservableList<Contacto> obtenerTodosLosContactos() {
        ObservableList<Contacto> contactos = FXCollections.observableArrayList();

        String sql = "SELECT c.id_contacto, c.nombres, c.telefono, c.email, c.empresa, c.ruc, " +
                "t.nombre as tipo, e.nombre as estado, c.favorito " +
                "FROM contacto c " +
                "INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo " +
                "INNER JOIN estado e ON c.id_estado = e.id_estado " +
                "WHERE c.id_usuario = ? " +
                "ORDER BY c.nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuarioActual);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_contacto");
                String nombre = rs.getString("nombres");
                String telefono = rs.getString("telefono");
                String email = rs.getString("email");
                String tipo = rs.getString("tipo");
                boolean activo = rs.getString("estado").equals("Activo");
                boolean favorito = rs.getBoolean("favorito");

                Contacto contacto;

                if (tipo.equals("Cliente")) {
                    String ruc = rs.getString("ruc");
                    contacto = new Cliente(id, nombre, telefono, email, activo, ruc);
                } else {
                    String empresa = rs.getString("empresa");
                    String ruc = rs.getString("ruc");
                    contacto = new Proveedor(id, nombre, telefono, email, activo, empresa, ruc);
                }

                contacto.setFavorito(favorito);
                contactos.add(contacto);
            }

            System.out.println("✅ Se cargaron " + contactos.size() + " contactos");

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener contactos");
            e.printStackTrace();
        }

        return contactos;
    }

    public static boolean insertarContacto(Contacto contacto) {
        String sql = "INSERT INTO contacto (nombres, telefono, email, empresa, ruc, id_tipo, id_estado, id_usuario, favorito) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, contacto.getNombre());
            pstmt.setString(2, contacto.getTelefono());
            pstmt.setString(3, contacto.getCorreo());

            // Determinar tipo y campos específicos
            int idTipo;
            String empresa = "";
            String ruc = "";

            if (contacto instanceof Cliente) {
                idTipo = 1; // Cliente
                ruc = ((Cliente) contacto).getRuc();
            } else if (contacto instanceof Proveedor) {
                idTipo = 2; // Proveedor
                empresa = ((Proveedor) contacto).getEmpresa();
                ruc = ((Proveedor) contacto).getRuc();
            } else {
                idTipo = 1; // Por defecto Cliente
            }

            pstmt.setString(4, empresa);
            pstmt.setString(5, ruc);
            pstmt.setInt(6, idTipo);
            pstmt.setInt(7, contacto.isActivo() ? 1 : 2); // 1=Activo, 2=Inactivo
            pstmt.setInt(8, idUsuarioActual);
            pstmt.setBoolean(9, contacto.isFavorito());

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Contacto insertado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar contacto");
            e.printStackTrace();
        }

        return false;
    }


    public static boolean actualizarContacto(Contacto contacto) {
        String sql = "UPDATE contacto SET nombres = ?, telefono = ?, email = ?, empresa = ?, ruc = ?, " +
                "id_tipo = ?, id_estado = ?, favorito = ? WHERE id_contacto = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, contacto.getNombre());
            pstmt.setString(2, contacto.getTelefono());
            pstmt.setString(3, contacto.getCorreo());

            // Determinar tipo y campos específicos
            int idTipo;
            String empresa = "";
            String ruc = "";

            if (contacto instanceof Cliente) {
                idTipo = 1;
                ruc = ((Cliente) contacto).getRuc();
            } else if (contacto instanceof Proveedor) {
                idTipo = 2;
                empresa = ((Proveedor) contacto).getEmpresa();
                ruc = ((Proveedor) contacto).getRuc();
            } else {
                idTipo = 1;
            }

            pstmt.setString(4, empresa);
            pstmt.setString(5, ruc);
            pstmt.setInt(6, idTipo);
            pstmt.setInt(7, contacto.isActivo() ? 1 : 2);
            pstmt.setBoolean(8, contacto.isFavorito());
            pstmt.setInt(9, contacto.getId());

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Contacto actualizado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar contacto");
            e.printStackTrace();
        }

        return false;
    }


    public static boolean eliminarContacto(int idContacto) {
        String sql = "DELETE FROM contacto WHERE id_contacto = ? AND id_usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idContacto);
            pstmt.setInt(2, idUsuarioActual);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Contacto eliminado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar contacto");
            e.printStackTrace();
        }

        return false;
    }


    public static ObservableList<Contacto> filtrarPorTipo(String tipo) {
        ObservableList<Contacto> contactos = FXCollections.observableArrayList();

        String sql = "SELECT c.id_contacto, c.nombres, c.telefono, c.email, c.empresa, c.ruc, " +
                "t.nombre as tipo, e.nombre as estado, c.favorito " +
                "FROM contacto c " +
                "INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo " +
                "INNER JOIN estado e ON c.id_estado = e.id_estado " +
                "WHERE c.id_usuario = ? AND t.nombre = ? " +
                "ORDER BY c.nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuarioActual);
            pstmt.setString(2, tipo);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_contacto");
                String nombre = rs.getString("nombres");
                String telefono = rs.getString("telefono");
                String email = rs.getString("email");
                boolean activo = rs.getString("estado").equals("Activo");
                boolean favorito = rs.getBoolean("favorito");

                Contacto contacto;

                if (tipo.equals("Cliente")) {
                    String ruc = rs.getString("ruc");
                    contacto = new Cliente(id, nombre, telefono, email, activo, ruc);
                } else {
                    String empresa = rs.getString("empresa");
                    String ruc = rs.getString("ruc");
                    contacto = new Proveedor(id, nombre, telefono, email, activo, empresa, ruc);
                }

                contacto.setFavorito(favorito);
                contactos.add(contacto);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al filtrar contactos por tipo");
            e.printStackTrace();
        }

        return contactos;
    }


    public static ObservableList<Contacto> filtrarPorEstado(boolean activo) {
        ObservableList<Contacto> contactos = FXCollections.observableArrayList();
        String estadoNombre = activo ? "Activo" : "Inactivo";

        String sql = "SELECT c.id_contacto, c.nombres, c.telefono, c.email, c.empresa, c.ruc, " +
                "t.nombre as tipo, e.nombre as estado, c.favorito " +
                "FROM contacto c " +
                "INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo " +
                "INNER JOIN estado e ON c.id_estado = e.id_estado " +
                "WHERE c.id_usuario = ? AND e.nombre = ? " +
                "ORDER BY c.nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuarioActual);
            pstmt.setString(2, estadoNombre);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_contacto");
                String nombre = rs.getString("nombres");
                String telefono = rs.getString("telefono");
                String email = rs.getString("email");
                String tipo = rs.getString("tipo");
                boolean favorito = rs.getBoolean("favorito");

                Contacto contacto;

                if (tipo.equals("Cliente")) {
                    String ruc = rs.getString("ruc");
                    contacto = new Cliente(id, nombre, telefono, email, activo, ruc);
                } else {
                    String empresa = rs.getString("empresa");
                    String ruc = rs.getString("ruc");
                    contacto = new Proveedor(id, nombre, telefono, email, activo, empresa, ruc);
                }

                contacto.setFavorito(favorito);
                contactos.add(contacto);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al filtrar contactos por estado");
            e.printStackTrace();
        }

        return contactos;
    }


    public static ObservableList<Contacto> obtenerFavoritos() {
        ObservableList<Contacto> contactos = FXCollections.observableArrayList();

        String sql = "SELECT c.id_contacto, c.nombres, c.telefono, c.email, c.empresa, c.ruc, " +
                "t.nombre as tipo, e.nombre as estado, c.favorito " +
                "FROM contacto c " +
                "INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo " +
                "INNER JOIN estado e ON c.id_estado = e.id_estado " +
                "WHERE c.id_usuario = ? AND c.favorito = true " +
                "ORDER BY c.nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuarioActual);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_contacto");
                String nombre = rs.getString("nombres");
                String telefono = rs.getString("telefono");
                String email = rs.getString("email");
                String tipo = rs.getString("tipo");
                boolean activo = rs.getString("estado").equals("Activo");

                Contacto contacto;

                if (tipo.equals("Cliente")) {
                    String ruc = rs.getString("ruc");
                    contacto = new Cliente(id, nombre, telefono, email, activo, ruc);
                } else {
                    String empresa = rs.getString("empresa");
                    String ruc = rs.getString("ruc");
                    contacto = new Proveedor(id, nombre, telefono, email, activo, empresa, ruc);
                }

                contacto.setFavorito(true);
                contactos.add(contacto);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener favoritos");
            e.printStackTrace();
        }

        return contactos;
    }


    public static ObservableList<Contacto> buscarContactos(String termino) {
        ObservableList<Contacto> contactos = FXCollections.observableArrayList();

        String sql = "SELECT c.id_contacto, c.nombres, c.telefono, c.email, c.empresa, c.ruc, " +
                "t.nombre as tipo, e.nombre as estado, c.favorito " +
                "FROM contacto c " +
                "INNER JOIN tipo_contacto t ON c.id_tipo = t.id_tipo " +
                "INNER JOIN estado e ON c.id_estado = e.id_estado " +
                "WHERE c.id_usuario = ? AND " +
                "(LOWER(c.nombres) LIKE LOWER(?) OR LOWER(c.telefono) LIKE LOWER(?) OR LOWER(c.email) LIKE LOWER(?)) " +
                "ORDER BY c.nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String patron = "%" + termino + "%";
            pstmt.setInt(1, idUsuarioActual);
            pstmt.setString(2, patron);
            pstmt.setString(3, patron);
            pstmt.setString(4, patron);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_contacto");
                String nombre = rs.getString("nombres");
                String telefono = rs.getString("telefono");
                String email = rs.getString("email");
                String tipo = rs.getString("tipo");
                boolean activo = rs.getString("estado").equals("Activo");
                boolean favorito = rs.getBoolean("favorito");

                Contacto contacto;

                if (tipo.equals("Cliente")) {
                    String ruc = rs.getString("ruc");
                    contacto = new Cliente(id, nombre, telefono, email, activo, ruc);
                } else {
                    String empresa = rs.getString("empresa");
                    String ruc = rs.getString("ruc");
                    contacto = new Proveedor(id, nombre, telefono, email, activo, empresa, ruc);
                }

                contacto.setFavorito(favorito);
                contactos.add(contacto);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar contactos");
            e.printStackTrace();
        }

        return contactos;
    }
}