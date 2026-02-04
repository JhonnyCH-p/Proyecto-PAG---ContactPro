package Controller;

import Database.ContactoDAO;
import Database.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML
    private Button btnClose;

    @FXML
    private Button btnLogin;

    @FXML
    private Button btnMaximize;

    @FXML
    private Button btnMinimize1;

    @FXML
    private Label lblError;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUser;

    @FXML
    void onExitClick(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onGoToRegister(ActionEvent event) {
        try {
            com.agenda.Main.cambiarEscena("/com/agenda/view/register-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error al cargar la vista de registro: " + e.getMessage());
        }
    }

    @FXML
    void onMaximizeClick(ActionEvent event) {
        com.agenda.Main.onMaximizeClick(event);
    }

    @FXML
    void onMinimizeClick(ActionEvent event) {
        com.agenda.Main.onMinimizeClick(event);
    }

    @FXML
    void onLoginClick(ActionEvent event) {
        String usuario = txtUser.getText().trim();
        String password = txtPassword.getText();

        // Validar que los campos no estén vacíos
        if (usuario.isEmpty() || password.isEmpty()) {
            lblError.setText("⚠️ Complete todos los campos");
            lblError.setVisible(true);
            return;
        }

        // Validar credenciales con la base de datos
        // AHORA USA USUARIO EN LUGAR DE EMAIL
        int idUsuario = UsuarioDAO.validarCredencialesPorUsuario(usuario, password);

        if (idUsuario != -1) {
            // Login exitoso
            System.out.println("✅ Login exitoso - Usuario ID: " + idUsuario);

            // Establecer el usuario actual en ContactoDAO
            ContactoDAO.setIdUsuarioActual(idUsuario);

            try {
                // Cambiar a la vista principal
                com.agenda.Main.cambiarEscena("/com/agenda/view/principal-view.fxml");
            } catch (IOException e) {
                e.printStackTrace();
                lblError.setText("❌ Error al cargar la aplicación");
                lblError.setVisible(true);
            }
        } else {
            // Login fallido
            lblError.setText("⚠️ Usuario o contraseña incorrectos");
            lblError.setVisible(true);

            // Limpiar contraseña
            txtPassword.clear();
        }
    }

    @FXML
    public void initialize() {
        // Ocultar mensaje de error al inicio
        if (lblError != null) {
            lblError.setVisible(false);
        }

        // Probar conexión a la base de datos al iniciar
        System.out.println("🔌 Probando conexión a la base de datos...");
    }
}