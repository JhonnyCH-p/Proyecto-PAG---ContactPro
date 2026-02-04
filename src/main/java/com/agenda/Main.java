package com.agenda;

import com.agenda.Main;
import Model.Cliente;
import Model.Contacto;
import Model.Proveedor;
import java.io.IOException;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {
    private static Stage primaryStage;
    private static double xOffset = (double)0.0F;
    private static String ventanaActual = "";
    private static double yOffset = (double)0.0F;
    private static Stage modalStage;
    private static double prevX;
    private static double prevY;
    private static double prevWidth;
    private static double prevHeight;
    private static ObservableList<Contacto> masterData = FXCollections.observableArrayList();
    @FXML
    private TextField txtUser;
    @FXML
    private TextField txtNuevoNombre;
    @FXML
    private TextField txtNuevoTel;
    @FXML
    private TextField txtNuevoMail;
    @FXML
    private TextField txtEmpresa;
    @FXML
    private TextField txtRuc;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblError;
    @FXML
    private Label lblContador;
    @FXML
    private VBox cardCliente;
    @FXML
    private VBox cardProveedor;
    @FXML
    private VBox vboxDetallesExtra;
    @FXML
    private ToggleButton btnEstadoActivo;
    @FXML
    private Label lblDetalleNombre;
    @FXML
    private Label lblDetalleCategoria;
    @FXML
    private Label lblDetalleTel;
    @FXML
    private Label lblDetalleMail;
    @FXML
    private Label lblDetalleEstado;
    @FXML
    private Label lblDetalleExtra;
    @FXML
    private TableView<Contacto> tblContactos;
    @FXML
    private TableColumn<Contacto, String> colNombre;
    @FXML
    private TableColumn<Contacto, String> colTelefono;
    @FXML
    private TableColumn<Contacto, String> colCorreo;
    @FXML
    private ScrollPane paneDetalle;
    @FXML
    private VBox mainContentArea;

    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        primaryStage.initStyle(StageStyle.UNDECORATED);
        cambiarEscena("/com/agenda/view/login-view.fxml");
        primaryStage.show();
    }

    public static void cambiarEscena(String fxml) throws IOException {
        boolean estabaMaximizada = primaryStage.isMaximized();
        FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
        Parent nuevoRoot = (Parent)loader.load();
        if (!estabaMaximizada) {
            if (fxml.contains("principal-view")) {
                ventanaActual = "principal";
                if (!primaryStage.isMaximized()) {
                    primaryStage.setWidth(1150);
                    primaryStage.setHeight(750);
                } else {
                ventanaActual = "pequena"; // Para login o registro
                if (!primaryStage.isMaximized()) {
                    primaryStage.setWidth(550);
                    primaryStage.setHeight(650);
                }
            }
                primaryStage.setWidth((double)1150.0F);
                primaryStage.setHeight((double)750.0F);
            } else {
                primaryStage.setWidth((double)550.0F);
                primaryStage.setHeight((double)650.0F);
            }
        }

        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(nuevoRoot);
            String css = Main.class.getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(css);
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(nuevoRoot);
        }

        if (estabaMaximizada) {
            primaryStage.setMaximized(true);
        } else {
            primaryStage.centerOnScreen();
        }

        nuevoRoot.setOnMousePressed((e) -> {
            xOffset = e.getSceneX();
            yOffset = e.getSceneY();
        });
        nuevoRoot.setOnMouseDragged((e) -> {
            if (!primaryStage.isMaximized()) {
                primaryStage.setX(e.getScreenX() - xOffset);
                primaryStage.setY(e.getScreenY() - yOffset);
            }

        });
    }

    @FXML
    public void initialize() {
        if (this.tblContactos != null) {
            this.colNombre.setCellValueFactory(new PropertyValueFactory("nombre"));
            this.colTelefono.setCellValueFactory(new PropertyValueFactory("telefono"));
            this.colCorreo.setCellValueFactory(new PropertyValueFactory("correo"));
            if (masterData.isEmpty()) {
                masterData.addAll(new Contacto[]{new Cliente(1, "Jhonny Choez", "0954264990", "jhonnychoez87@gmail.com", true, "172456789001"), new Proveedor(2, "Kelvin Moran", "0912345678", "kelvinMoran@hotmail.com", true, "Suministros Moran S.A."), new Cliente(3, "Jandry Baque", "0912345678", "jandry@gmail.com", false, "0921456789001")});
            }

            this.tblContactos.setItems(masterData);
            this.tblContactos.setOnMouseClicked((event) -> {
                if (event.getClickCount() == 2) {
                    Contacto seleccionado = (Contacto)this.tblContactos.getSelectionModel().getSelectedItem();
                    if (seleccionado != null) {
                        this.paneDetalle.setVisible(true);
                        this.paneDetalle.setManaged(true);
                        this.lblDetalleNombre.setText(seleccionado.getNombre());
                        this.lblDetalleTel.setText(seleccionado.getTelefono());
                        this.lblDetalleMail.setText(seleccionado.getCorreo());
                        this.lblDetalleCategoria.setText(seleccionado.getCategoria().toUpperCase());
                        this.lblDetalleEstado.setText(seleccionado.isActivo() ? "✅ ACTIVO" : "⌛ INACTIVO");
                        if (seleccionado instanceof Cliente) {
                            this.lblDetalleExtra.setText("RUC: " + ((Cliente)seleccionado).getRuc());
                        } else if (seleccionado instanceof Proveedor) {
                            this.lblDetalleExtra.setText("Empresa: " + ((Proveedor)seleccionado).getEmpresa());
                        }
                    }
                }

            });
            this.mainContentArea.setOnMouseClicked((event) -> {
                if (event.getTarget() == this.mainContentArea) {
                    this.tblContactos.getSelectionModel().clearSelection();
                    this.paneDetalle.setVisible(false);
                    this.paneDetalle.setManaged(false);
                }

            });
        }

    }

    @FXML
    public static void onAbrirFormulario(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/agenda/view/form-view.fxml"));
        Parent root = (Parent)loader.load();
        modalStage = new Stage();
        modalStage.initStyle(StageStyle.TRANSPARENT);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.initOwner(primaryStage);
        modalStage.setX(primaryStage.getX());
        modalStage.setY(primaryStage.getY());
        modalStage.setWidth(primaryStage.getWidth());
        modalStage.setHeight(primaryStage.getHeight());
        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(Main.class.getResource("/css/styles.css").toExternalForm());
        modalStage.setScene(scene);
        modalStage.show();
    }

    @FXML
    void onCerrarModal(ActionEvent event) {
        Button btn = (Button)event.getSource();
        Stage stage = (Stage)btn.getScene().getWindow();
        stage.close();
    }

    @FXML
    void onLoginClick(ActionEvent event) throws IOException {
        if (this.txtUser.getText().equals("admin") && this.txtPassword.getText().equals("1234")) {
            cambiarEscena("/com/agenda/view/principal-view.fxml");
        } else {
            this.lblError.setText("⚠️ Credenciales incorrectas");
        }

    }

    @FXML
    void onGoToRegister(ActionEvent event) throws IOException {
        cambiarEscena("/com/agenda/view/register-view.fxml");
    }

    @FXML
    void onGoToLogin(ActionEvent event) throws IOException {
        cambiarEscena("/com/agenda/view/login-view.fxml");
    }

    @FXML
    void onRegisterClick(ActionEvent event) throws IOException {
        cambiarEscena("/com/agenda/view/login-view.fxml");
    }

    @FXML
    void onGuardarNuevo(ActionEvent event) {
        System.out.println("✅ Datos guardados en la BD");
        Stage stageActual = (Stage)((Button)event.getSource()).getScene().getWindow();
        stageActual.close();
    }

    @FXML
    void onLimpiar(ActionEvent event) {
        System.out.println("Formulario limpiado");
    }

    @FXML
    void onMostrarTodos(ActionEvent event) {
        System.out.println("Filtro: Todos");
    }

    @FXML
    void onMostrarFavoritos(ActionEvent event) {
        System.out.println("Filtro: Favoritos");
    }

    @FXML
    void onFiltrarClientes(ActionEvent event) {
        System.out.println("Filtro: Clientes");
    }

    @FXML
    void onFiltrarProveedores(ActionEvent event) {
        System.out.println("Filtro: Proveedores");
    }

    @FXML
    void onFiltrarActivos(ActionEvent event) {
        System.out.println("Filtro: Activos");
    }

    @FXML
    void onFiltrarInactivos(ActionEvent event) {
        System.out.println("Filtro: Inactivos");
    }

    @FXML
    void onExportarCSV(ActionEvent event) {
        System.out.println("Exportando CSV...");
    }

    @FXML
    void onExportarTXT(ActionEvent event) {
        System.out.println("Exportando TXT...");
    }

    @FXML
    void onEditarClick(ActionEvent event) {
        System.out.println("Editando...");
    }

    @FXML
    void onEliminarClick(ActionEvent event) {
        System.out.println("Eliminando...");
    }

    @FXML
    void onSelectCliente(MouseEvent event) {
        this.vboxDetallesExtra.setVisible(false);
        this.vboxDetallesExtra.setManaged(false);
        this.cardCliente.getStyleClass().add("type-card-btn-active");
        this.cardProveedor.getStyleClass().remove("type-card-btn-active");
    }

    @FXML
    void onSelectProveedor(MouseEvent event) {
        this.vboxDetallesExtra.setVisible(true);
        this.vboxDetallesExtra.setManaged(true);
        this.cardProveedor.getStyleClass().add("type-card-btn-active");
        this.cardCliente.getStyleClass().remove("type-card-btn-active");
    }

    @FXML
    void onToggleEstado(ActionEvent event) {
        System.out.println("DEBUG: Click en el botón de estado");
        if (this.btnEstadoActivo.isSelected()) {
            this.btnEstadoActivo.setText("ACTIVO");
            this.btnEstadoActivo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 20;");
        } else {
            this.btnEstadoActivo.setText("INACTIVO");
            this.btnEstadoActivo.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-background-radius: 20;");
        }

    }

    @FXML
    void onExitClick(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    public static void onMinimizeClick(ActionEvent event) {
        primaryStage.setIconified(true);
    }

    @FXML
    public static void onMaximizeClick(ActionEvent event) {
        if (primaryStage.isMaximized()) {
            primaryStage.setMaximized(false);

            // Usamos la variable segura que creamos
            if (ventanaActual.equals("principal")) {
                primaryStage.setWidth(1150);
                primaryStage.setHeight(750);
            } else {
                primaryStage.setWidth(550);
                primaryStage.setHeight(650);
            }

            primaryStage.centerOnScreen();
        } else {
            primaryStage.setMaximized(true);
        }

    }

    public static void main(String[] args) {
        launch(args);
    }
}
