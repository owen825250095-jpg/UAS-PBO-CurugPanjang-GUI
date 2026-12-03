package com.curugpanjang.controller;

import com.curugpanjang.dao.PembayaranDAO;
import com.curugpanjang.model.Pembayaran;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

/**
 * Controller untuk class Pembayaran (PembayaranView.fxml).
 */
public class PembayaranController {

    @FXML private TextField txtIdPembayaran;
    @FXML private ComboBox<String> cbMetode;
    @FXML private TextField txtJumlah;

    @FXML private TableView<Pembayaran> tblPembayaran;
    @FXML private TableColumn<Pembayaran, String> colId;
    @FXML private TableColumn<Pembayaran, String> colMetode;
    @FXML private TableColumn<Pembayaran, Double> colJumlah;

    private final PembayaranDAO dao = new PembayaranDAO();
    private final ObservableList<Pembayaran> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbMetode.setItems(FXCollections.observableArrayList("Cash", "QRIS", "Debit", "Transfer"));
        cbMetode.setEditable(true);

        colId.setCellValueFactory(new PropertyValueFactory<>("idPembayaran"));
        colMetode.setCellValueFactory(new PropertyValueFactory<>("metode"));
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));

        tblPembayaran.setItems(dataList);
        tblPembayaran.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtIdPembayaran.setText(selected.getIdPembayaran());
                txtIdPembayaran.setDisable(true);
                cbMetode.setValue(selected.getMetode());
                txtJumlah.setText(String.valueOf((int) selected.getJumlah()));
            }
        });

        txtIdPembayaran.setDisable(true);
        loadData();
        fillAutoId();
    }

    private void fillAutoId() {
        try {
            txtIdPembayaran.setText(dao.generateNextId());
        } catch (SQLException e) {
            txtIdPembayaran.setText("PB001");
        }
    }

    @FXML
    public void handleSimpan() {
        if (tblPembayaran.getSelectionModel().getSelectedItem() != null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Data ini sudah terpilih di tabel. Klik 'Ubah' untuk menyimpan perubahan, atau klik 'Reset' untuk menambah data baru.");
            return;
        }
        Pembayaran p = buildFromInput();
        if (p == null) return;
        try {
            dao.insert(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pembayaran berhasil disimpan.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbah() {
        if (tblPembayaran.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data pembayaran di tabel yang akan diubah.");
            return;
        }
        Pembayaran p = buildFromInput();
        if (p == null) return;
        try {
            dao.update(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pembayaran berhasil diperbarui.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mengubah data: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapus() {
        Pembayaran selected = tblPembayaran.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data pembayaran yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getIdPembayaran());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pembayaran berhasil dihapus.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus data: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        cbMetode.setValue(null);
        cbMetode.getEditor().clear();
        txtJumlah.clear();
        tblPembayaran.getSelectionModel().clearSelection();
        txtIdPembayaran.setDisable(true);
        fillAutoId();
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAll());
        } catch (SQLException e) {
            // Abaikan jika DB belum aktif
        }
    }

    private Pembayaran buildFromInput() {
        String id = txtIdPembayaran.getText().trim();
        String editorText = cbMetode.getEditor().getText() != null ? cbMetode.getEditor().getText().trim() : "";
        String valueText = cbMetode.getValue() != null ? cbMetode.getValue().trim() : "";
        String metode = !editorText.isEmpty() ? editorText : valueText;
        String jumlahStr = txtJumlah.getText().trim();

        if (id.isEmpty() || metode.isEmpty() || jumlahStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Semua field pembayaran wajib diisi.");
            return null;
        }
        try {
            double jumlah = Double.parseDouble(jumlahStr);
            if (jumlah < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Jumlah tidak boleh negatif.");
                return null;
            }
            Pembayaran p = new Pembayaran(id, metode, 0);
            p.bayar(jumlah);
            return p;
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Jumlah harus berupa angka.");
            return null;
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
