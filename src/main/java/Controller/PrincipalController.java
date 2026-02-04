package Controller;

import Database.ContactoDAO;
import Model.Cliente;
import Model.Contacto;
import Model.Proveedor;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private Button btnClose;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnExportarCSV;

    @FXML
    private Button btnExportarTXT;

    @FXML
    private Button btnFavoritos;

    @FXML
    private Button btnFiltrarActivos;

    @FXML
    private Button btnFiltrarClientes;

    @FXML
    private Button btnFiltrarInactivos;

    @FXML
    private Button btnFiltrarProveedores;

    @FXML
    private Button btnMaximize;

    @FXML
    private Button btnMinimize1;

    @FXML
    private Button btnTodosContactos;

    @FXML
    private TableColumn<Contacto, String> colCorreo;

    @FXML
    private TableColumn<Contacto, String> colNombre;

    @FXML
    private TableColumn<Contacto, String> colTelefono;

    @FXML
    private Label lblContador;

    @FXML
    private Label lblDetalleCategoria;

    @FXML
    private Label lblDetalleEstado;

    @FXML
    private Label lblDetalleExtra;

    @FXML
    private Label lblDetalleMail;

    @FXML
    private Label lblDetalleNombre;

    @FXML
    private Label lblDetalleTel;

    @FXML
    private VBox mainContentArea;

    @FXML
    private ScrollPane paneDetalle;

    @FXML
    private TableView<Contacto> tblContactos;

    @FXML
    private TextField txtBusqueda;

    @FXML
    public void initialize() {
        // Configurar columnas de la tabla
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        // Ocultar panel de detalles al inicio
        paneDetalle.setVisible(false);
        paneDetalle.setManaged(false);

        // Cargar contactos desde la base de datos
        cargarContactos();

        // Configurar búsqueda en tiempo real
        txtBusqueda.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                cargarContactos();
            } else {
                buscarContactos(newValue);
            }
        });

        // Configurar doble clic para ver detalles
        tblContactos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                mostrarDetalleContacto();
            }
        });

        // Ocultar detalles al hacer clic fuera de la tabla
        mainContentArea.setOnMouseClicked(event -> {
            if (event.getTarget() == mainContentArea) {
                tblContactos.getSelectionModel().clearSelection();
                paneDetalle.setVisible(false);
                paneDetalle.setManaged(false);
            }
        });
    }

    /**
     * Carga todos los contactos desde la base de datos
     */
    private void cargarContactos() {
        ObservableList<Contacto> contactos = ContactoDAO.obtenerTodosLosContactos();
        tblContactos.setItems(contactos);
        actualizarContador(contactos.size());
    }

    /**
     * Método público para recargar contactos (llamado desde FormController)
     */
    public void recargarContactos() {
        System.out.println("🔄 Recargando lista de contactos...");
        cargarContactos();

        // Limpiar búsqueda si existe
        if (txtBusqueda != null) {
            txtBusqueda.clear();
        }

        // Ocultar panel de detalles
        if (paneDetalle != null) {
            paneDetalle.setVisible(false);
            paneDetalle.setManaged(false);
        }
    }

    /**
     * Muestra los detalles del contacto seleccionado
     */
    private void mostrarDetalleContacto() {
        Contacto seleccionado = tblContactos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            paneDetalle.setVisible(true);
            paneDetalle.setManaged(true);

            lblDetalleNombre.setText(seleccionado.getNombre());
            lblDetalleTel.setText(seleccionado.getTelefono());
            lblDetalleMail.setText(seleccionado.getCorreo());
            lblDetalleCategoria.setText(seleccionado.getCategoria().toUpperCase());
            lblDetalleEstado.setText(seleccionado.isActivo() ? "✅ ACTIVO" : "⏸ INACTIVO");

            if (seleccionado instanceof Cliente) {
                String ruc = ((Cliente) seleccionado).getRuc();
                lblDetalleExtra.setText("RUC: " + (ruc == null || ruc.isEmpty() ? "N/A" : ruc));
            } else if (seleccionado instanceof Proveedor) {
                Proveedor prov = (Proveedor) seleccionado;
                String rucProv = (prov.getRuc() == null || prov.getRuc().isEmpty()) ? "N/A" : prov.getRuc();
                lblDetalleExtra.setText("Empresa: " + prov.getEmpresa());
            }
        }
    }

    /**
     * Actualiza el contador de contactos
     */
    private void actualizarContador(int cantidad) {
        lblContador.setText(cantidad + " contacto" + (cantidad != 1 ? "s" : ""));
    }

    /**
     * Busca contactos por término
     */
    private void buscarContactos(String termino) {
        ObservableList<Contacto> resultados = ContactoDAO.buscarContactos(termino);
        tblContactos.setItems(resultados);
        actualizarContador(resultados.size());
    }

    @FXML
    void onAbrirFormulario(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/agenda/view/form-view.fxml"));
            Parent root = loader.load();

            // Obtener el controlador del formulario y pasarle la referencia de este controlador
            FormController formController = loader.getController();
            formController.setControladorPrincipal(this);

            Stage modalStage = new Stage();
            modalStage.initStyle(StageStyle.TRANSPARENT);
            modalStage.initModality(Modality.APPLICATION_MODAL);

            // Obtener el stage principal
            Stage primaryStage = (Stage) btnClose.getScene().getWindow();
            modalStage.initOwner(primaryStage);
            modalStage.setX(primaryStage.getX());
            modalStage.setY(primaryStage.getY());
            modalStage.setWidth(primaryStage.getWidth());
            modalStage.setHeight(primaryStage.getHeight());

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            modalStage.setScene(scene);
            modalStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir el formulario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void onEditarClick(ActionEvent event) {
        Contacto seleccionado = tblContactos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Advertencia", "Seleccione un contacto para editar", Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/agenda/view/form-edit-view.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y cargar los datos del contacto
            FormEditController editController = loader.getController();
            editController.setControladorPrincipal(this);
            editController.cargarDatosContacto(seleccionado);

            Stage modalStage = new Stage();
            modalStage.initStyle(StageStyle.TRANSPARENT);
            modalStage.initModality(Modality.APPLICATION_MODAL);

            Stage primaryStage = (Stage) btnClose.getScene().getWindow();
            modalStage.initOwner(primaryStage);
            modalStage.setX(primaryStage.getX());
            modalStage.setY(primaryStage.getY());
            modalStage.setWidth(primaryStage.getWidth());
            modalStage.setHeight(primaryStage.getHeight());

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            modalStage.setScene(scene);
            modalStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir el editor: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void onEliminarClick(ActionEvent event) {
        Contacto seleccionado = tblContactos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta("Advertencia", "Seleccione un contacto para eliminar", Alert.AlertType.WARNING);
            return;
        }

        // Confirmar eliminación
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar contacto?");
        confirmacion.setContentText("¿Está seguro de eliminar a " + seleccionado.getNombre() + "?\n\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (ContactoDAO.eliminarContacto(seleccionado.getId())) {
                System.out.println("✅ Contacto eliminado: " + seleccionado.getNombre());
                cargarContactos();
                paneDetalle.setVisible(false);
                paneDetalle.setManaged(false);
                mostrarAlerta("Éxito", "Contacto eliminado correctamente", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el contacto", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void onExitClick(ActionEvent event) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Salir");
        confirmacion.setHeaderText("¿Cerrar aplicación?");
        confirmacion.setContentText("¿Está seguro de que desea salir?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    @FXML
    void onExportarCSV(ActionEvent event) {
        ObservableList<Contacto> contactos = tblContactos.getItems();

        if (contactos.isEmpty()) {
            mostrarAlerta("Advertencia", "No hay contactos para exportar", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar archivo CSV");
        fileChooser.setInitialFileName("contactos_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );

        Stage stage = (Stage) btnExportarCSV.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                // Encabezados
                writer.write("Nombre,Teléfono,Email,Tipo,Estado,Favorito,RUC,Empresa");
                writer.newLine();

                // Datos
                for (Contacto c : contactos) {
                    String ruc = "";
                    String empresa = "";

                    if (c instanceof Cliente) {
                        ruc = ((Cliente) c).getRuc();
                    } else if (c instanceof Proveedor) {
                        empresa = ((Proveedor) c).getEmpresa();
                        ruc = ((Proveedor) c).getRuc();
                    }

                    writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                            c.getNombre(),
                            c.getTelefono(),
                            c.getCorreo(),
                            c.getCategoria(),
                            c.isActivo() ? "Activo" : "Inactivo",
                            c.isFavorito() ? "Sí" : "No",
                            ruc,
                            empresa
                    ));
                    writer.newLine();
                }

                System.out.println("✅ CSV exportado: " + file.getAbsolutePath());
                mostrarAlerta("Éxito", "Archivo CSV exportado correctamente a:\n" + file.getAbsolutePath(),
                        Alert.AlertType.INFORMATION);

            } catch (IOException e) {
                e.printStackTrace();
                mostrarAlerta("Error", "No se pudo exportar el archivo:\n" + e.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void onExportarTXT(ActionEvent event) {
        ObservableList<Contacto> contactos = tblContactos.getItems();

        if (contactos.isEmpty()) {
            mostrarAlerta("Advertencia", "No hay contactos para exportar", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar reporte TXT");
        fileChooser.setInitialFileName("reporte_contactos_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos de texto", "*.txt")
        );

        Stage stage = (Stage) btnExportarTXT.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                // Encabezado del reporte
                writer.write("═══════════════════════════════════════════════════════════════");
                writer.newLine();
                writer.write("              REPORTE DE CONTACTOS - CONTACTPRO");
                writer.newLine();
                writer.write("═══════════════════════════════════════════════════════════════");
                writer.newLine();
                writer.write("Fecha de generación: " +
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                writer.newLine();
                writer.write("Total de contactos: " + contactos.size());
                writer.newLine();
                writer.write("═══════════════════════════════════════════════════════════════");
                writer.newLine();
                writer.newLine();

                // Estadísticas
                long clientes = contactos.stream().filter(c -> c instanceof Cliente).count();
                long proveedores = contactos.stream().filter(c -> c instanceof Proveedor).count();
                long activos = contactos.stream().filter(Contacto::isActivo).count();
                long favoritos = contactos.stream().filter(Contacto::isFavorito).count();

                writer.write("ESTADÍSTICAS:");
                writer.newLine();
                writer.write("  • Clientes: " + clientes);
                writer.newLine();
                writer.write("  • Proveedores: " + proveedores);
                writer.newLine();
                writer.write("  • Activos: " + activos);
                writer.newLine();
                writer.write("  • Favoritos: " + favoritos);
                writer.newLine();
                writer.newLine();
                writer.write("───────────────────────────────────────────────────────────────");
                writer.newLine();
                writer.newLine();

                // Listado de contactos
                writer.write("LISTADO DETALLADO:");
                writer.newLine();
                writer.newLine();

                int contador = 1;
                for (Contacto c : contactos) {
                    writer.write("─── CONTACTO #" + contador + " ───");
                    writer.newLine();
                    writer.write("Nombre:    " + c.getNombre());
                    writer.newLine();
                    writer.write("Tipo:      " + c.getCategoria());
                    writer.newLine();
                    writer.write("Teléfono:  " + c.getTelefono());
                    writer.newLine();
                    writer.write("Email:     " + c.getCorreo());
                    writer.newLine();
                    writer.write("Estado:    " + (c.isActivo() ? "✓ ACTIVO" : "✗ INACTIVO"));
                    writer.newLine();
                    writer.write("Favorito:  " + (c.isFavorito() ? "★ Sí" : "☆ No"));
                    writer.newLine();

                    if (c instanceof Cliente) {
                        String ruc = ((Cliente) c).getRuc();
                        if (!ruc.isEmpty()) {
                            writer.write("RUC:       " + ruc);
                            writer.newLine();
                        }
                    } else if (c instanceof Proveedor) {
                        Proveedor p = (Proveedor) c;
                        writer.write("Empresa:   " + p.getEmpresa());
                        writer.newLine();
                        writer.write("RUC:       " + p.getRuc());
                        writer.newLine();
                    }

                    writer.newLine();
                    contador++;
                }

                writer.write("═══════════════════════════════════════════════════════════════");
                writer.newLine();
                writer.write("              FIN DEL REPORTE");
                writer.newLine();
                writer.write("═══════════════════════════════════════════════════════════════");

                System.out.println("✅ TXT exportado: " + file.getAbsolutePath());
                mostrarAlerta("Éxito", "Reporte TXT generado correctamente en:\n" + file.getAbsolutePath(),
                        Alert.AlertType.INFORMATION);

            } catch (IOException e) {
                e.printStackTrace();
                mostrarAlerta("Error", "No se pudo generar el reporte:\n" + e.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void onFiltrarActivos(ActionEvent event) {
        ObservableList<Contacto> activos = ContactoDAO.filtrarPorEstado(true);
        tblContactos.setItems(activos);
        actualizarContador(activos.size());
        System.out.println("Filtro aplicado: Activos (" + activos.size() + ")");
    }

    @FXML
    void onFiltrarClientes(ActionEvent event) {
        ObservableList<Contacto> clientes = ContactoDAO.filtrarPorTipo("Cliente");
        tblContactos.setItems(clientes);
        actualizarContador(clientes.size());
        System.out.println("Filtro aplicado: Clientes (" + clientes.size() + ")");
    }

    @FXML
    void onFiltrarInactivos(ActionEvent event) {
        ObservableList<Contacto> inactivos = ContactoDAO.filtrarPorEstado(false);
        tblContactos.setItems(inactivos);
        actualizarContador(inactivos.size());
        System.out.println("Filtro aplicado: Inactivos (" + inactivos.size() + ")");
    }

    @FXML
    void onFiltrarProveedores(ActionEvent event) {
        ObservableList<Contacto> proveedores = ContactoDAO.filtrarPorTipo("Proveedor");
        tblContactos.setItems(proveedores);
        actualizarContador(proveedores.size());
        System.out.println("Filtro aplicado: Proveedores (" + proveedores.size() + ")");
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
    void onMostrarFavoritos(ActionEvent event) {
        ObservableList<Contacto> favoritos = ContactoDAO.obtenerFavoritos();
        tblContactos.setItems(favoritos);
        actualizarContador(favoritos.size());
        System.out.println("Filtro aplicado: Favoritos (" + favoritos.size() + ")");
    }

    @FXML
    void onMostrarTodos(ActionEvent event) {
        cargarContactos();
        System.out.println("Mostrando todos los contactos");
    }

    /**
     * Método auxiliar para mostrar alertas
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}