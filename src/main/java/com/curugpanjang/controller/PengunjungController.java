package com.curugpanjang.controller;

import com.curugpanjang.dao.PengunjungDAO;
import com.curugpanjang.model.Pengunjung;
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
 * Controller untuk class Pengunjung (PengunjungView.fxml).
 */
public class PengunjungController {

    @FXML private TextField txtIdPengunjung;
    @FXML private TextField txtNama;
    @FXML private ComboBox<String> cbJenisKelamin;
    @FXML private TextField txtCari;

    @FXML private TableView<Pengunjung> tblPengunjung;
    @FXML private TableColumn<Pengunjung, String> colId;
    @FXML private TableColumn<Pengunjung, String> colNama;
    @FXML private TableColumn<Pengunjung, String> colJenisKelamin;

    private final PengunjungDAO dao = new PengunjungDAO();
    private final ObservableList<Pengunjung> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbJenisKelamin.setItems(FXCollections.observableArrayList("Pria", "Wanita"));

        colId.setCellValueFactory(new PropertyValueFactory<>("idPengunjung"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colJenisKelamin.setCellValueFactory(new PropertyValueFactory<>("jenisKelamin"));

        tblPengunjung.setItems(dataList);
        tblPengunjung.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtIdPengunjung.setText(selected.getIdPengunjung());
                txtIdPengunjung.setDisable(true);
                txtNama.setText(selected.getNama());
                cbJenisKelamin.setValue(selected.getJenisKelamin());
            }
        });

        txtIdPengunjung.setDisable(true);
        loadData();
        fillAutoId();
    }

    private void fillAutoId() {
        try {
            txtIdPengunjung.setText(dao.generateNextId());
        } catch (SQLException e) {
            txtIdPengunjung.setText("PG001");
        }
    }

    @FXML
    public void handleSimpan() {
        if (tblPengunjung.getSelectionModel().getSelectedItem() != null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Data ini sudah terpilih di tabel. Klik 'Ubah' untuk menyimpan perubahan, atau klik 'Reset' untuk menambah data baru.");
            return;
        }
        if (!validateInput()) return;
        Pengunjung p = new Pengunjung(
                txtIdPengunjung.getText().trim(),
                txtNama.getText().trim(),
                cbJenisKelamin.getValue()
        );
        try {
            dao.insert(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pengunjung berhasil disimpan.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbah() {
        if (tblPengunjung.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data pengunjung di tabel yang akan diubah.");
            return;
        }
        if (!validateInput()) return;
        Pengunjung p = new Pengunjung(
                txtIdPengunjung.getText().trim(),
                txtNama.getText().trim(),
                cbJenisKelamin.getValue()
        );
        try {
            dao.update(p);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pengunjung berhasil diperbarui.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mengubah data: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapus() {
        Pengunjung selected = tblPengunjung.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data pengunjung yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getIdPengunjung());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data pengunjung berhasil dihapus.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus data: " + e.getMessage());
        }
    }

    @FXML
    public void handleCari() {
        String keyword = txtCari.getText() == null ? "" : txtCari.getText().trim();
        try {
            if (keyword.isEmpty()) {
                dataList.setAll(dao.findAll());
            } else {
                dataList.setAll(dao.search(keyword));
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mencari data: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        txtNama.clear();
        cbJenisKelamin.setValue(null);
        txtCari.clear();
        tblPengunjung.getSelectionModel().clearSelection();
        txtIdPengunjung.setDisable(true);
        fillAutoId();
        loadData();
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAll());
        } catch (SQLException e) {
            // Biarkan tabel kosong jika DB belum aktif saat membuka view
        }
    }

    private boolean validateInput() {
        if (txtIdPengunjung.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || cbJenisKelamin.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "ID Pengunjung, Nama, dan Jenis Kelamin wajib diisi.");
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
