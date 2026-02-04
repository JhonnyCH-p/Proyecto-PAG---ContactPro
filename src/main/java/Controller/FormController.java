package Controller;

import Database.ContactoDAO;
import Model.Cliente;
import Model.Contacto;
import Model.Proveedor;
import Util.Validaciones;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {

    @FXML
    private ToggleButton btnEstadoActivo;

    @FXML
    private VBox cardCliente;

    @FXML
    private VBox cardProveedor;

    @FXML
    private TextField txtEmpresa;

    @FXML
    private TextField txtNuevoMail;

    @FXML
    private TextField txtNuevoNombre;

    @FXML
    private TextField txtNuevoTel;

    @FXML
    private TextField txtRuc;

    @FXML private VBox vboxCliente;
    @FXML private VBox vboxProveedor;

    @FXML
    private ToggleButton btnFavorito;

    private String tipoSeleccionado = "Cliente"; // Por defecto Cliente

    // Referencia al controlador principal para recargar datos
    private PrincipalController controladorPrincipal;

    @FXML
    public void initialize() {
        // Ocultar campos adicionales al inicio (Cliente no necesita campos extra)
        vboxCliente.setVisible(true);
        vboxCliente.setManaged(true);

        vboxProveedor.setVisible(false);
        vboxProveedor.setManaged(false);

        // Cliente seleccionado por defecto
        cardCliente.getStyleClass().add("type-card-btn-active");

        // Estado activo por defecto
        btnEstadoActivo.setSelected(true);
        btnEstadoActivo.setText("ACTIVO");
        btnEstadoActivo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");

        // Favorito no seleccionado por defecto
        btnFavorito.setSelected(false);
        btnFavorito.setText("☆");
    }


    /**
     * Establece el controlador principal para poder recargar los datos
     */
    public void setControladorPrincipal(PrincipalController controlador) {
        this.controladorPrincipal = controlador;
    }

    @FXML
    void onCerrarModal(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void onGuardarNuevo(ActionEvent event) {
        String nombre = txtNuevoNombre.getText().trim();
        String telefono = txtNuevoTel.getText().trim();
        String email = txtNuevoMail.getText().trim();

        // ===== VALIDACIONES GENERALES =====

        if (nombre.isEmpty()) {
            mostrarError("El nombre es obligatorio");
            txtNuevoNombre.requestFocus();
            return;
        }

        if (nombre.length() < 3) {
            mostrarError("El nombre debe tener al menos 3 caracteres");
            txtNuevoNombre.requestFocus();
            return;
        }

        if (telefono.isEmpty()) {
            mostrarError("El teléfono es obligatorio");
            txtNuevoTel.requestFocus();
            return;
        }

        if (!Validaciones.esTelefonoValido(telefono)) {
            mostrarError("Teléfono inválido\n\nFormato: 09XXXXXXXX (10 dígitos)");
            txtNuevoTel.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            mostrarError("El email es obligatorio");
            txtNuevoMail.requestFocus();
            return;
        }

        if (!Validaciones.esEmailValido(email)) {
            mostrarError("Email inválido\n\nDebe usar: gmail.com, hotmail.com, outlook.com o yahoo.com");
            txtNuevoMail.requestFocus();
            return;
        }

        // ===== CREAR CONTACTO SEGÚN EL TIPO =====

        boolean activo = btnEstadoActivo.isSelected();
        boolean favorito = btnFavorito.isSelected();
        Contacto nuevoContacto = null;

        if (tipoSeleccionado.equals("Cliente")) {
            // CLIENTE: Solo necesita nombre, teléfono y correo
            // Se pasa RUC vacío porque el constructor lo requiere
            String ruc = txtRuc.getText().trim();
            nuevoContacto = new Cliente(0, nombre, telefono, email, activo, ruc);

            if (ruc.isEmpty()) {
                mostrarError("El RUC es obligatorio para clientes");
                txtRuc.requestFocus();
                return;
            }

            if (!Validaciones.esRucValido(ruc)) {
                mostrarError("RUC inválido\n\nDebe tener exactamente 13 dígitos");
                txtRuc.requestFocus();
                return;
            }

        } else if (tipoSeleccionado.equals("Proveedor")) {
            // VALIDACIONES ESPECÍFICAS DE PROVEEDOR
            String empresa = txtEmpresa.getText().trim();

            if (empresa.isEmpty()) {
                mostrarError("El nombre de la empresa es obligatorio para proveedores");
                txtEmpresa.requestFocus();
                return;
            }

            if (empresa.length() < 3) {
                mostrarError("El nombre de la empresa debe tener al menos 3 caracteres");
                txtEmpresa.requestFocus();
                return;
            }


            // Crear proveedor con empresa y RUC
            nuevoContacto = new Proveedor(0, nombre, telefono, email, activo, empresa);
        }

        // Establecer favorito
        if (nuevoContacto != null) {
            nuevoContacto.setFavorito(favorito);

            // ===== GUARDAR EN LA BASE DE DATOS =====

            if (ContactoDAO.insertarContacto(nuevoContacto)) {
                // Éxito
                System.out.println("✅ Contacto guardado: " + nombre);
                mostrarExito("Contacto guardado exitosamente");

                // Recargar la lista en el controlador principal
                if (controladorPrincipal != null) {
                    controladorPrincipal.recargarContactos();
                }

                // Cerrar modal
                Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.close();

            } else {
                mostrarError("Error al guardar el contacto en la base de datos");
            }
        }
    }

    @FXML
    void onToggleFavorito(ActionEvent event) {
        if (btnFavorito.isSelected()) {
            btnFavorito.setText("★");
            btnFavorito.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        } else {
            btnFavorito.setText("☆");
            btnFavorito.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        }
    }

    @FXML
    void onLimpiar(ActionEvent event) {
        limpiarFormulario();
    }

    @FXML
    void onSelectCliente(MouseEvent event) {
        tipoSeleccionado = "Cliente";

        // OCULTAR campos adicionales (Cliente no necesita nada extra)
        vboxCliente.setVisible(true);
        vboxCliente.setManaged(true);

        vboxProveedor.setVisible(false);
        vboxProveedor.setManaged(false);

        // Actualizar estilos
        cardCliente.getStyleClass().add("type-card-btn-active");
        cardProveedor.getStyleClass().remove("type-card-btn-active");

        // Limpiar campos de proveedor
        txtEmpresa.clear();
        txtRuc.clear();
    }

    @FXML
    private void onSelectProveedor(MouseEvent event) {
        tipoSeleccionado = "Proveedor";
        vboxProveedor.setVisible(true);
        vboxProveedor.setManaged(true);

        vboxCliente.setVisible(false);
        vboxCliente.setManaged(false);

        cardProveedor.getStyleClass().add("type-card-btn-active");
        cardCliente.getStyleClass().remove("type-card-btn-active");
    }


    @FXML
    void onToggleEstado(ActionEvent event) {
        if (btnEstadoActivo.isSelected()) {
            btnEstadoActivo.setText("ACTIVO");
            btnEstadoActivo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        } else {
            btnEstadoActivo.setText("INACTIVO");
            btnEstadoActivo.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");
        }
    }

    /**
     * Limpia todos los campos del formulario
     */
    private void limpiarFormulario() {
        txtNuevoNombre.clear();
        txtNuevoTel.clear();
        txtNuevoMail.clear();
        txtEmpresa.clear();
        txtRuc.clear();

        btnEstadoActivo.setSelected(true);
        btnEstadoActivo.setText("ACTIVO");
        btnEstadoActivo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");

        btnFavorito.setSelected(false);
        btnFavorito.setText("☆");
        btnFavorito.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");

        // Volver a cliente por defecto
        onSelectCliente(null);
    }

    /**
     * Muestra un mensaje de error
     */
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de Validación");
        alerta.setHeaderText("Datos Incorrectos");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Muestra un mensaje de éxito
     */
    private void mostrarExito(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Éxito");
        alerta.setHeaderText("Operación Exitosa");
        alerta.setContentText(mensaje);
        alerta.show(); // Usar show() en lugar de showAndWait() para que no bloquee
    }
}