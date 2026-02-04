package Controller;

import Database.UsuarioDAO;
import Util.Validaciones;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML
    private Button btnClose;

    @FXML
    private Button btnMaximize;

    @FXML
    private Button btnMinimize;

    @FXML
    private Button btnRegister;

    @FXML
    private CheckBox chkTerms;

    @FXML
    private Hyperlink linkLogin;

    @FXML
    private PasswordField txtConfirmPass;

    @FXML
    private TextField txtEmail;

    @FXML
    private Label lblError;

    @FXML
    private TextField txtFullName;

    @FXML
    private PasswordField txtPass;

    @FXML
    private TextField txtUsername;  // NUEVO CAMPO PARA USUARIO

    @FXML
    void onExitClick(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onGoToLogin(ActionEvent event) {
        try {
            com.agenda.Main.cambiarEscena("/com/agenda/view/login-view.fxml");
        } catch (Exception e) {
            e.printStackTrace();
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
    void onRegisterClick(ActionEvent event) {
        String nombre = txtFullName.getText().trim();
        String usuario = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = txtPass.getText();
        String confirmPass = txtConfirmPass.getText();

        // Limpiar mensaje de error previo
        lblError.setText("");
        lblError.setVisible(false);

        // Validación 1: Campos vacíos
        if (nombre.isEmpty()) {
            mostrarError("⚠️ El nombre es obligatorio");
            txtFullName.requestFocus();
            return;
        }

        if (usuario.isEmpty()) {
            mostrarError("⚠️ El nombre de usuario es obligatorio");
            txtUsername.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            mostrarError("⚠️ El email es obligatorio");
            txtEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            mostrarError("⚠️ La contraseña es obligatoria");
            txtPass.requestFocus();
            return;
        }

        if (confirmPass.isEmpty()) {
            mostrarError("⚠️ Debe confirmar la contraseña");
            txtConfirmPass.requestFocus();
            return;
        }

        // Validación 2: Usuario debe tener al menos 4 caracteres
        if (usuario.length() < 4) {
            mostrarError("⚠️ El usuario debe tener al menos 4 caracteres");
            txtUsername.requestFocus();
            return;
        }

        // Validación 3: Usuario no debe contener espacios
        if (usuario.contains(" ")) {
            mostrarError("⚠️ El usuario no puede contener espacios");
            txtUsername.requestFocus();
            return;
        }

        // Validación 4: Contraseñas coinciden
        if (!password.equals(confirmPass)) {
            mostrarError("⚠️ Las contraseñas no coinciden");
            txtConfirmPass.clear();
            txtConfirmPass.requestFocus();
            return;
        }

        // Validación 5: Longitud de contraseña
        if (password.length() < 6) {
            mostrarError("⚠️ La contraseña debe tener al menos 6 caracteres");
            txtPass.requestFocus();
            return;
        }

        // Validación 6: Email válido
        if (!Validaciones.esEmailValido(email)) {
            mostrarError("⚠️ Email inválido. Use: gmail, hotmail, outlook o yahoo");
            txtEmail.requestFocus();
            return;
        }

        // Validación 7: Términos aceptados
        if (!chkTerms.isSelected()) {
            mostrarError("⚠️ Debe aceptar los términos y condiciones");
            return;
        }

        // Validación 8: Usuario ya existe
        if (UsuarioDAO.usuarioExiste(usuario)) {
            mostrarError("⚠️ Este nombre de usuario ya está registrado");
            txtUsername.requestFocus();
            return;
        }

        // Validación 9: Email ya existe
        if (UsuarioDAO.emailExiste(email)) {
            mostrarError("⚠️ Este email ya está registrado");
            txtEmail.requestFocus();
            return;
        }

        // Registrar usuario en la base de datos
        boolean registrado = UsuarioDAO.registrarUsuario(nombre, usuario, email, password);

        if (registrado) {
            // Mostrar mensaje de éxito
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Registro Exitoso");
            alerta.setHeaderText("¡Cuenta creada!");
            alerta.setContentText("Usuario registrado correctamente.\n\nUsuario: " + usuario + "\nAhora puede iniciar sesión.");
            alerta.showAndWait();

            // Regresar al login
            try {
                com.agenda.Main.cambiarEscena("/com/agenda/view/login-view.fxml");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            mostrarError("❌ Error al registrar usuario. Intente nuevamente");
        }
    }

    /**
     * Método auxiliar para mostrar mensajes de error
     */
    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setStyle("-fx-text-fill: #e74c3c;");
    }

    @FXML
    public void initialize() {
        // Ocultar mensaje de error al inicio
        if (lblError != null) {
            lblError.setVisible(false);
        }
    }
}