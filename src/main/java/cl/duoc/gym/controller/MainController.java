package cl.duoc.gym.controller;

import cl.duoc.gym.config.ConexionBD;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;

public class MainController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TableView<SocioTabla> tablaSocios;
    @FXML private TableColumn<SocioTabla, Integer> colIdSocio;
    @FXML private TableColumn<SocioTabla, String> colRut;
    @FXML private TableColumn<SocioTabla, String> colNombre;
    @FXML private TableColumn<SocioTabla, String> colTelefono;

    @FXML private ComboBox<String> cmbSocio;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtMeses;
    @FXML private TextField txtMatricula;
    @FXML private CheckBox chkEntrenador;
    @FXML private TableView<MembresiaTabla> tablaMembresias;
    @FXML private TableColumn<MembresiaTabla, String> colCodigo;
    @FXML private TableColumn<MembresiaTabla, String> colSocio;
    @FXML private TableColumn<MembresiaTabla, String> colTipo;
    @FXML private TableColumn<MembresiaTabla, Double> colPrecio;
    @FXML private TableColumn<MembresiaTabla, Integer> colMeses;
    @FXML private TableColumn<MembresiaTabla, String> colEstado;

    @FXML
    public void initialize() {
        if (tablaSocios != null) {
            colIdSocio.setCellValueFactory(new PropertyValueFactory<>("id"));
            colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
            colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
            cargarTablaSocios();
        }


        if (tablaMembresias != null) {
            cmbTipo.getItems().addAll("BASICA", "PREMIUM");
            cmbTipo.setValue("BASICA");

            colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
            colSocio.setCellValueFactory(new PropertyValueFactory<>("socio"));
            colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
            colMeses.setCellValueFactory(new PropertyValueFactory<>("meses"));
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

            cargarSociosCombo();
            cargarTablaMembresias();
        }
    }


    @FXML
    public void irAMenu(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gimnasio/view/menu-view.fxml");
    }

    @FXML
    public void irASocios(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gimnasio/view/socios-view.fxml");
    }

    @FXML
    public void irAMembresias(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gimnasio/view/membresias-view.fxml");
    }

    private void cambiarVista(ActionEvent event, String rutaFxml) throws IOException {
        Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
        Stage ventana = (Stage) ((Node) event.getSource()).getScene().getWindow();
        ventana.setScene(new Scene(vista));
        ventana.show();
    }


    @FXML
    public void guardarSocio() {
        String rut = txtRut.getText();
        String nombre = txtNombre.getText();
        String telefono = txtTelefono.getText();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("Debe completar todos los campos.");
            return;
        }

        try {
            Connection conn = ConexionBD.getConnection();
            String sql = "INSERT INTO socios (rut, nombre, telefono) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, rut);
            ps.setString(2, nombre);
            ps.setString(3, telefono);
            ps.executeUpdate();

            mostrarMensaje("Socio guardado correctamente.");
            txtRut.clear();
            txtNombre.clear();
            txtTelefono.clear();
            cargarTablaSocios();
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar socio: " + e.getMessage());
        }
    }

    private void cargarTablaSocios() {
        ObservableList<SocioTabla> lista = FXCollections.observableArrayList();
        try {
            Connection conn = ConexionBD.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM socios");

            while (rs.next()) {
                lista.add(new SocioTabla(
                        rs.getInt("id_socio"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
            tablaSocios.setItems(lista);
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar socios: " + e.getMessage());
        }
    }


    private void cargarSociosCombo() {
        try {
            Connection conn = ConexionBD.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_socio, nombre FROM socios");

            while (rs.next()) {
                cmbSocio.getItems().add(rs.getInt("id_socio") + " - " + rs.getString("nombre"));
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar lista de socios: " + e.getMessage());
        }
    }

    @FXML
    public void guardarMembresia() {
        if (cmbSocio.getValue() == null || txtCodigo.getText().isEmpty() || txtPrecio.getText().isEmpty()) {
            mostrarMensaje("Complete los campos obligatorios.");
            return;
        }

        try {
            int idSocio = Integer.parseInt(cmbSocio.getValue().split(" - ")[0]);
            String codigo = txtCodigo.getText();
            String tipo = cmbTipo.getValue();
            double precio = Double.parseDouble(txtPrecio.getText());
            int meses = Integer.parseInt(txtMeses.getText());
            double matricula = Double.parseDouble(txtMatricula.getText());
            boolean entrenador = chkEntrenador.isSelected();

            Connection conn = ConexionBD.getConnection();
            String sql = "INSERT INTO membresias (codigo, tipo_membresia, precio_base, duracion_meses, activa, costo_matricula, incluye_entrenador, id_socio) VALUES (?, ?, ?, ?, TRUE, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            ps.setString(2, tipo);
            ps.setDouble(3, precio);
            ps.setInt(4, meses);
            ps.setDouble(5, matricula);
            ps.setBoolean(6, entrenador);
            ps.setInt(7, idSocio);
            ps.executeUpdate();

            mostrarMensaje("Membresía registrada con éxito.");
            txtCodigo.clear();
            txtPrecio.clear();
            txtMeses.clear();
            cargarTablaMembresias();
        } catch (Exception e) {
            mostrarMensaje("Error al guardar membresía: " + e.getMessage());
        }
    }

    private void cargarTablaMembresias() {
        ObservableList<MembresiaTabla> lista = FXCollections.observableArrayList();
        String sql = "SELECT m.id_membresia, m.codigo, s.nombre, m.tipo_membresia, m.precio_base, m.duracion_meses, m.activa " +
                "FROM membresias m INNER JOIN socios s ON m.id_socio = s.id_socio";
        try {
            Connection conn = ConexionBD.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                String estado = rs.getBoolean("activa") ? "ACTIVA" : "INACTIVA";
                lista.add(new MembresiaTabla(
                        rs.getInt("id_membresia"),
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("tipo_membresia"),
                        rs.getDouble("precio_base"),
                        rs.getInt("duracion_meses"),
                        estado
                ));
            }
            tablaMembresias.setItems(lista);
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar membresías: " + e.getMessage());
        }
    }

    @FXML
    public void cambiarEstado() {
        MembresiaTabla seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una membresía de la tabla.");
            return;
        }

        boolean nuevoEstado = seleccionada.getEstado().equals("INACTIVA");
        try {
            Connection conn = ConexionBD.getConnection();
            String sql = "UPDATE membresias SET activa = ? WHERE id_membresia = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setBoolean(1, nuevoEstado);
            ps.setInt(2, seleccionada.getId());
            ps.executeUpdate();
            cargarTablaMembresias();
        } catch (SQLException e) {
            mostrarMensaje("Error al cambiar estado: " + e.getMessage());
        }
    }

    @FXML
    public void eliminarMembresia() {
        MembresiaTabla seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una membresía para eliminar.");
            return;
        }

        try {
            Connection conn = ConexionBD.getConnection();
            String sql = "DELETE FROM membresias WHERE id_membresia = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, seleccionada.getId());
            ps.executeUpdate();
            cargarTablaMembresias();
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String texto) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }


    public static class SocioTabla {
        private int id;
        private String rut;
        private String nombre;
        private String telefono;

        public SocioTabla(int id, String rut, String nombre, String telefono) {
            this.id = id;
            this.rut = rut;
            this.nombre = nombre;
            this.telefono = telefono;
        }
        public int getId() { return id; }
        public String getRut() { return rut; }
        public String getNombre() { return nombre; }
        public String getTelefono() { return telefono; }
    }

    public static class MembresiaTabla {
        private int id;
        private String codigo;
        private String socio;
        private String tipo;
        private double precio;
        private int meses;
        private String estado;

        public MembresiaTabla(int id, String codigo, String socio, String tipo, double precio, int meses, String estado) {
            this.id = id;
            this.codigo = codigo;
            this.socio = socio;
            this.tipo = tipo;
            this.precio = precio;
            this.meses = meses;
            this.estado = estado;
        }
        public int getId() { return id; }
        public String getCodigo() { return codigo; }
        public String getSocio() { return socio; }
        public String getTipo() { return tipo; }
        public double getPrecio() { return precio; }
        public int getMeses() { return meses; }
        public String getEstado() { return estado; }
    }
}