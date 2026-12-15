package cl.duoc.gym.controller;

import cl.duoc.gym.config.ConexionBD;
import cl.duoc.gym.dao.MembresiaDaoMySQL;
import cl.duoc.gym.dao.PersistenciaException;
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
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import cl.duoc.gym.model.*;

public class MainController {

    private static final double PRECIO_BASE_BASICA = 25000;
    private static final double PRECIO_BASE_PREMIUM = 40000;
    private static final double COSTO_MATRICULA_BASICA = 10000;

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
    @FXML private Label lblTotal;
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

            txtPrecio.setEditable(false);
            txtMatricula.setEditable(false);

            cmbTipo.setOnAction(e -> actualizarCalculoMembresia());
            chkEntrenador.setOnAction(e -> actualizarCalculoMembresia());
            txtMeses.textProperty().addListener((obs, anterior, nuevo) -> actualizarCalculoMembresia());

            colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
            colSocio.setCellValueFactory(new PropertyValueFactory<>("socio"));
            colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
            colMeses.setCellValueFactory(new PropertyValueFactory<>("meses"));
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

            cargarSociosCombo();
            cargarTablaMembresias();
            actualizarCalculoMembresia();
        }
    }

    @FXML
    public void irAMenu(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gym/view/menu-view.fxml");
    }

    @FXML
    public void irASocios(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gym/view/socios-view.fxml");
    }

    @FXML
    public void irAMembresias(ActionEvent event) throws IOException {
        cambiarVista(event, "/cl/duoc/gym/view/membresias-view.fxml");
    }

    private void cambiarVista(ActionEvent event, String rutaFxml) throws IOException {
        Parent vista = FXMLLoader.load(getClass().getResource(rutaFxml));
        Stage ventana = (Stage) ((Node) event.getSource()).getScene().getWindow();
        ventana.setScene(new Scene(vista));
        ventana.show();
    }

    @FXML
    public void guardarSocio() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarMensaje("Debe completar todos los campos.");
            return;
        }

        try {
            if (existeRut(rut)) {
                mostrarMensaje("Ya existe un socio registrado con el RUT " + rut + ".");
                return;
            }

            String sql = "INSERT INTO socios (rut, nombre, telefono) VALUES (?, ?, ?)";
            try (Connection conn = ConexionBD.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, rut);
                ps.setString(2, nombre);
                ps.setString(3, telefono);
                ps.executeUpdate();
            }

            mostrarMensaje("Socio guardado correctamente.");
            txtRut.clear();
            txtNombre.clear();
            txtTelefono.clear();
            cargarTablaSocios();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("El RUT ingresado ya está registrado en la base de datos.");
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar socio: " + e.getMessage());
        }
    }

    private boolean existeRut(String rut) throws SQLException {
        String rutNormalizado = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        String sql = "SELECT COUNT(*) FROM socios WHERE REPLACE(REPLACE(UPPER(rut), '.', ''), '-', '') = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @FXML
    public void eliminarSocio() {
        SocioTabla seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un socio de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar al socio " + seleccionado.getNombre() + "?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM socios WHERE id_socio = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, seleccionado.getId());
            ps.executeUpdate();
            mostrarMensaje("Socio eliminado correctamente.");
            cargarTablaSocios();
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("No se puede eliminar este socio porque tiene membresías registradas. Elimine sus membresías primero.");
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar socio: " + e.getMessage());
        }
    }

    private void cargarTablaSocios() {
        ObservableList<SocioTabla> lista = FXCollections.observableArrayList();
        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM socios")) {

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

    private void actualizarCalculoMembresia() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) return;

        if ("BASICA".equals(tipo)) {
            txtPrecio.setText(String.valueOf((int) PRECIO_BASE_BASICA));
            txtMatricula.setText(String.valueOf((int) COSTO_MATRICULA_BASICA));
            chkEntrenador.setSelected(false);
            chkEntrenador.setDisable(true);
        } else {
            txtPrecio.setText(String.valueOf((int) PRECIO_BASE_PREMIUM));
            txtMatricula.setText("0");
            chkEntrenador.setDisable(false);
        }

        try {
            int meses = Integer.parseInt(txtMeses.getText().trim());
            Membresia simulacion = crearObjetoMembresia("TEMP", tipo, meses, 1, chkEntrenador.isSelected());
            double total = simulacion.calcularCostoFinal();
            lblTotal.setText(String.format("Total a pagar: $%,.0f", total));
        } catch (IllegalArgumentException e) {
            lblTotal.setText("Total a pagar: ingrese meses (1 a 24)");
        }
    }

    private Membresia crearObjetoMembresia(String codigo, String tipo, int meses, int idSocio, boolean incluyeEntrenador) {
        if ("BASICA".equalsIgnoreCase(tipo)) {
            return new MembresiaBasica(codigo, PRECIO_BASE_BASICA, meses, true, idSocio, COSTO_MATRICULA_BASICA);
        } else {
            return new MembresiaPremium(codigo, PRECIO_BASE_PREMIUM, meses, true, idSocio, incluyeEntrenador);
        }
    }

    private void cargarSociosCombo() {
        cmbSocio.getItems().clear();
        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_socio, nombre FROM socios")) {

            while (rs.next()) {
                cmbSocio.getItems().add(rs.getInt("id_socio") + " - " + rs.getString("nombre"));
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar lista de socios: " + e.getMessage());
        }
    }

    private boolean socioYaTieneMembresia(int idSocio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM membresias WHERE id_socio = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean existeCodigoMembresia(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM membresias WHERE UPPER(codigo) = UPPER(?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @FXML
    public void guardarMembresia() {
        if (cmbSocio.getValue() == null || txtCodigo.getText().isBlank() || txtMeses.getText().isBlank()) {
            mostrarMensaje("Complete socio, código y cantidad de meses.");
            return;
        }

        try {
            int idSocio = Integer.parseInt(cmbSocio.getValue().split(" - ")[0]);
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String tipo = cmbTipo.getValue();
            int meses = Integer.parseInt(txtMeses.getText().trim());
            boolean entrenador = "PREMIUM".equals(tipo) && chkEntrenador.isSelected();

            if (existeCodigoMembresia(codigo)) {
                mostrarMensaje("Ya existe una membresía registrada con el código " + codigo + ".");
                return;
            }

            if (socioYaTieneMembresia(idSocio)) {
                mostrarMensaje("Este socio ya tiene una membresía registrada.");
                return;
            }

            Membresia nuevaMembresia = crearObjetoMembresia(codigo, tipo, meses, idSocio, entrenador);

            String sql = "INSERT INTO membresias (codigo, tipo_membresia, precio_base, duracion_meses, activa, costo_matricula, incluye_entrenador, id_socio) " +
                    "VALUES (?, ?, ?, ?, TRUE, ?, ?, ?)";

            try (Connection conn = ConexionBD.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, nuevaMembresia.getCodigo());
                ps.setString(2, tipo);
                ps.setDouble(3, nuevaMembresia.getPrecioBase());
                ps.setInt(4, nuevaMembresia.getDuracionMeses());

                if (nuevaMembresia instanceof MembresiaBasica basica) {
                    ps.setDouble(5, basica.getCostoMatricula());
                    ps.setBoolean(6, false);
                } else {
                    ps.setDouble(5, 0);
                    ps.setBoolean(6, entrenador);
                }
                ps.setInt(7, nuevaMembresia.getIdSocio());
                ps.executeUpdate();
            }

            mostrarMensaje(String.format("Membresía registrada con éxito.\nTotal calculado: $%,.0f",
                    nuevaMembresia.calcularCostoFinal()));
            txtCodigo.clear();
            txtMeses.setText("1");
            chkEntrenador.setSelected(false);
            actualizarCalculoMembresia();
            cargarTablaMembresias();

        } catch (NumberFormatException e) {
            mostrarMensaje("La cantidad de meses debe ser un número entero válido.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarMensaje("No se pudo registrar: el código o el socio ya tienen un registro duplicado.");
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar membresía: " + e.getMessage());
        }
    }

    private void cargarTablaMembresias() {
        ObservableList<MembresiaTabla> lista = FXCollections.observableArrayList();
        String sql = "SELECT m.id_membresia, m.codigo, s.nombre, m.tipo_membresia, m.precio_base, " +
                "m.duracion_meses, m.activa, m.costo_matricula, m.incluye_entrenador, m.id_socio " +
                "FROM membresias m INNER JOIN socios s ON m.id_socio = s.id_socio";

        try (Connection conn = ConexionBD.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String tipo = rs.getString("tipo_membresia");
                double precioBase = rs.getDouble("precio_base");
                int meses = rs.getInt("duracion_meses");
                boolean activa = rs.getBoolean("activa");
                int idSocio = rs.getInt("id_socio");
                double costoMatricula = rs.getDouble("costo_matricula");
                boolean incluyeEntrenador = rs.getBoolean("incluye_entrenador");

                Membresia m = "BASICA".equalsIgnoreCase(tipo)
                        ? new MembresiaBasica(rs.getString("codigo"), precioBase, meses, activa, idSocio, costoMatricula)
                        : new MembresiaPremium(rs.getString("codigo"), precioBase, meses, activa, idSocio, incluyeEntrenador);

                String estado = activa ? "ACTIVA" : "INACTIVA";
                lista.add(new MembresiaTabla(
                        rs.getInt("id_membresia"),
                        m.getCodigo(),
                        rs.getString("nombre"),
                        tipo,
                        m.calcularCostoFinal(),
                        meses,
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
        String sql = "UPDATE membresias SET activa = ? WHERE id_membresia = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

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

        String sql = "DELETE FROM membresias WHERE id_membresia = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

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