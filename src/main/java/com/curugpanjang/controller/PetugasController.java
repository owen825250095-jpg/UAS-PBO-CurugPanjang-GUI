package com.curugpanjang.controller;

import com.curugpanjang.dao.PetugasDAO;
import com.curugpanjang.model.Petugas;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

/**
 * Controller untuk class Petugas (PetugasView.fxml).
 */
public class PetugasController {

    @FXML private TextField txtIdPetugas;
    @FXML private TextField txtNama;
    @FXML private TextField txtLoket;

    @FXML private TableView<Petugas> tblPetugas;
    @FXML private TableColumn<Petugas, String> colId;
    @FXML private TableColumn<Petugas, String> colNama;
    @FXML private TableColumn<Petugas, String> colLoket;

    private final PetugasDAO dao = new PetugasDAO();
    private final ObservableList<Petugas> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idPetugas"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colLoket.setCellValueFactory(new PropertyValueFactory<>("loket"));

        tblPetugas.setItems(dataList);
        tblPetugas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtIdPetugas.setText(selected.getIdPetugas());
                txtIdPetugas.setDisable(true);
                txtNama.setText(selected.getNama());
                txtLoket.setText(selected.getLoket());
            }
        });

        txtIdPetugas.setDisable(true);
        loadData();
        fillAutoId();
    }

    private void fillAutoId() {
        try {
            txtIdPetugas.setText(dao.generateNextId());
        } catch (SQLException e) {
            txtIdPetugas.setText("PT001");
        }
    }

    @FXML
    public void handleSimpan() {
        if (tblPetugas.getSelectionModel().getSelectedItem() != null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Data ini sudah terpilih di tabel. Klik 'Ubah' untuk menyimpan perubahan, atau klik 'Reset' untuk menambah data baru.");
            return;
        }
        if (!validateInput()) return;
        Petugas p = new Petugas(
                txtIdPetugas.getText().trim(),
                txtNama.getText().trim(),
                txtLoket.getText().trim()
        );
        try {
            dao.insert(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data petugas berhasil disimpan.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbah() {
        if (tblPetugas.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data petugas di tabel yang akan diubah.");
            return;
        }
        if (!validateInput()) return;
        Petugas p = new Petugas(
                txtIdPetugas.getText().trim(),
                txtNama.getText().trim(),
                txtLoket.getText().trim()
        );
        try {
            dao.update(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data petugas berhasil diperbarui.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mengubah data: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapus() {
        Petugas selected = tblPetugas.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data petugas yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getIdPetugas());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data petugas berhasil dihapus.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus data: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        txtNama.clear();
        txtLoket.clear();
        tblPetugas.getSelectionModel().clearSelection();
        txtIdPetugas.setDisable(true);
        fillAutoId();
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAll());
        } catch (SQLException e) {
            // Abaikan jika DB belum aktif
        }
    }

    private boolean validateInput() {
        if (txtIdPetugas.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || txtLoket.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "ID Petugas, Nama, dan Loket wajib diisi.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
