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
import javafx.scene.control.Label;

public class FormEditController {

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
    private Label lblTituloExtra;

    @FXML
    private VBox vboxCampoEmpresa;

    @FXML
    private VBox vboxCampoRuc;

    @FXML
    private TextField txtRuc;

    @FXML
    private VBox vboxDetallesExtra;

    @FXML
    private ToggleButton btnFavorito;

    private String tipoSeleccionado = "Cliente";
    private PrincipalController controladorPrincipal;
    private Contacto contactoOriginal; // Contacto que estamos editando

    @FXML
    public void initialize() {
        // Configuración inicial se hará en cargarDatosContacto()
    }

    public void setControladorPrincipal(PrincipalController controlador) {
        this.controladorPrincipal = controlador;
    }


    public void cargarDatosContacto(Contacto contacto) {
        this.contactoOriginal = contacto;

        // Cargar datos básicos
        txtNuevoNombre.setText(contacto.getNombre());
        txtNuevoTel.setText(contacto.getTelefono());
        txtNuevoMail.setText(contacto.getCorreo());

        // Estado activo
        btnEstadoActivo.setSelected(contacto.isActivo());
        if (contacto.isActivo()) {
            btnEstadoActivo.setText("ACTIVO");
            btnEstadoActivo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        } else {
            btnEstadoActivo.setText("INACTIVO");
            btnEstadoActivo.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");
        }

        // Favorito
        btnFavorito.setSelected(contacto.isFavorito());
        if (contacto.isFavorito()) {
            btnFavorito.setText("★");
            btnFavorito.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        } else {
            btnFavorito.setText("☆");
            btnFavorito.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        }

        cardCliente.getStyleClass().remove("type-card-btn-active");
        cardProveedor.getStyleClass().remove("type-card-btn-active");

        // Determinar tipo y cargar campos específicos
        if (contacto instanceof Cliente) {
            tipoSeleccionado = "Cliente";
            Cliente cliente = (Cliente) contacto;

            lblTituloExtra.setText("DATOS DEL CLIENTE");

            vboxDetallesExtra.setVisible(true);
            vboxDetallesExtra.setManaged(true);

            // 2. Mostrar RUC, Ocultar Empresa
            vboxCampoRuc.setVisible(true);
            vboxCampoRuc.setManaged(true);
            vboxCampoEmpresa.setVisible(false);
            vboxCampoEmpresa.setManaged(false);

            // 3. Cargar el dato
            txtRuc.setText(cliente.getRuc());

            // Activar card de cliente
            cardCliente.getStyleClass().add("type-card-btn-active");
            cardProveedor.getStyleClass().remove("type-card-btn-active");

        } else if (contacto instanceof Proveedor) {
            tipoSeleccionado = "Proveedor";
            Proveedor proveedor = (Proveedor) contacto;

            // Cargar datos de proveedor
            lblTituloExtra.setText("DATOS DEL PROVEEDOR");

            vboxDetallesExtra.setVisible(true);
            vboxDetallesExtra.setManaged(true);

            // 2. Mostrar Empresa, Ocultar RUC
            vboxCampoEmpresa.setVisible(true);
            vboxCampoEmpresa.setManaged(true);
            vboxCampoRuc.setVisible(false);
            vboxCampoRuc.setManaged(false);

            // 3. Cargar el dato
            txtEmpresa.setText(proveedor.getEmpresa());

            // Activar card de proveedor
            cardProveedor.getStyleClass().add("type-card-btn-active");
            cardCliente.getStyleClass().remove("type-card-btn-active");
        }
    }

    @FXML
    void onCerrarModal(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void onGuardarCambios(ActionEvent event) {
        String nombre = txtNuevoNombre.getText().trim();
        String telefono = txtNuevoTel.getText().trim();
        String email = txtNuevoMail.getText().trim();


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


        boolean activo = btnEstadoActivo.isSelected();
        boolean favorito = btnFavorito.isSelected();
        Contacto contactoActualizado = null;

        if (tipoSeleccionado.equals("Cliente")) {
            String ruc = txtRuc.getText().trim();
            contactoActualizado = new Cliente(
                    contactoOriginal.getId(),
                    nombre,
                    telefono,
                    email,
                    activo,
                    ruc
            );

            if (ruc.isEmpty()) {
                mostrarError("El RUC es obligatorio para Clientes");
                txtRuc.requestFocus();
                return;
            }

            if (!Validaciones.esRucValido(ruc)) {
                mostrarError("RUC inválido\n\nDebe tener exactamente 13 dígitos");
                txtRuc.requestFocus();
                return;
            }

        } else if (tipoSeleccionado.equals("Proveedor")) {

            String empresa = txtEmpresa.getText().trim();
            // CORRECCIÓN 1: Agregar el punto y coma al final ;
            String rucOriginal = ((Proveedor) contactoOriginal).getRuc();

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

            // CORRECCIÓN 2: Agregar rucOriginal al final del constructor
            contactoActualizado = new Proveedor(
                    contactoOriginal.getId(),
                    nombre,
                    telefono,
                    email,
                    activo,
                    empresa,
                    rucOriginal // <--- No olvides pasarlo aquí para no perder el RUC en la BD
            );
        }

        if (contactoActualizado != null) {
            contactoActualizado.setFavorito(favorito);



            if (ContactoDAO.actualizarContacto(contactoActualizado)) {
                System.out.println("✅ Contacto actualizado: " + nombre);
                mostrarExito("Contacto actualizado exitosamente");

                // Recargar la lista en el controlador principal
                if (controladorPrincipal != null) {
                    controladorPrincipal.recargarContactos();
                }

                // Cerrar modal
                Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.close();

            } else {
                mostrarError("Error al actualizar el contacto en la base de datos");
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
    void onSelectCliente(MouseEvent event) {
        // No permitir cambiar el tipo al editar
        mostrarAdvertencia("No se puede cambiar el tipo de contacto al editar.\nElimina este contacto y crea uno nuevo si necesitas cambiar el tipo.");
    }

    @FXML
    void onSelectProveedor(MouseEvent event) {
        // No permitir cambiar el tipo al editar
        mostrarAdvertencia("No se puede cambiar el tipo de contacto al editar.\nElimina este contacto y crea uno nuevo si necesitas cambiar el tipo.");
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

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de Validación");
        alerta.setHeaderText("Datos Incorrectos");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarExito(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Éxito");
        alerta.setHeaderText("Operación Exitosa");
        alerta.setContentText(mensaje);
        alerta.show();
    }

    private void mostrarAdvertencia(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Advertencia");
        alerta.setHeaderText("Acción no permitida");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}