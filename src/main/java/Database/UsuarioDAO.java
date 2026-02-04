package Database;

import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public class UsuarioDAO {


    public static boolean registrarUsuario(String nombres, String usuario, String email, String contrasena) {
        String sql = "INSERT INTO usuario (nombres, usuario, email, contrasena) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombres);
            pstmt.setString(2, usuario);
            pstmt.setString(3, email);
            pstmt.setString(4, encriptarPassword(contrasena));

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Usuario registrado correctamente");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al registrar usuario");
            e.printStackTrace();
        }

        return false;
    }

    public static int validarCredencialesPorUsuario(String usuario, String contrasena) {
        String sql = "SELECT id_usuario, contrasena FROM usuario WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String contrasenaDB = rs.getString("contrasena");
                String contrasenaEncriptada = encriptarPassword(contrasena);

                if (contrasenaDB.equals(contrasenaEncriptada)) {
                    int idUsuario = rs.getInt("id_usuario");
                    System.out.println("✅ Login exitoso - ID Usuario: " + idUsuario);
                    return idUsuario;
                } else {
                    System.out.println("⚠️ Contraseña incorrecta");
                }
            } else {
                System.out.println("⚠️ Usuario no encontrado");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al validar credenciales");
            e.printStackTrace();
        }

        return -1;
    }


    public static int validarCredenciales(String email, String contrasena) {
        String sql = "SELECT id_usuario, contrasena FROM usuario WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String contrasenaDB = rs.getString("contrasena");
                String contrasenaEncriptada = encriptarPassword(contrasena);

                if (contrasenaDB.equals(contrasenaEncriptada)) {
                    int idUsuario = rs.getInt("id_usuario");
                    System.out.println("✅ Login exitoso - ID Usuario: " + idUsuario);
                    return idUsuario;
                } else {
                    System.out.println("⚠️ Contraseña incorrecta");
                }
            } else {
                System.out.println("⚠️ Usuario no encontrado");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al validar credenciales");
            e.printStackTrace();
        }

        return -1;
    }

    public static boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al verificar email");
            e.printStackTrace();
        }

        return false;
    }


    public static boolean usuarioExiste(String usuario) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al verificar usuario");
            e.printStackTrace();
        }

        return false;
    }


    public static String obtenerNombreUsuario(int idUsuario) {
        String sql = "SELECT nombres FROM usuario WHERE id_usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("nombres");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener nombre de usuario");
            e.printStackTrace();
        }

        return null;
    }

    private static String encriptarPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password;
        }
    }
}
