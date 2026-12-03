package com.curugpanjang.controller;

import com.curugpanjang.dao.TiketKendaraanDAO;
import com.curugpanjang.model.TiketKendaraan;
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
 * Controller untuk subclass TiketKendaraan (TiketKendaraanView.fxml).
 */
public class TiketKendaraanController {

    @FXML private TextField txtKodeTiket;
    @FXML private TextField txtNamaTiket;
    @FXML private TextField txtHarga;
    @FXML private ComboBox<String> cbJenisKendaraan;

    @FXML private TableView<TiketKendaraan> tblTiketKendaraan;
    @FXML private TableColumn<TiketKendaraan, String> colKode;
    @FXML private TableColumn<TiketKendaraan, String> colNama;
    @FXML private TableColumn<TiketKendaraan, String> colJenis;
    @FXML private TableColumn<TiketKendaraan, Double> colHarga;

    private final TiketKendaraanDAO dao = new TiketKendaraanDAO();
    private final ObservableList<TiketKendaraan> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbJenisKendaraan.setItems(FXCollections.observableArrayList("R2", "R4"));

        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeTiket"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaTiket"));
        colJenis.setCellValueFactory(new PropertyValueFactory<>("jenisKendaraan"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));

        tblTiketKendaraan.setItems(dataList);
        tblTiketKendaraan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtKodeTiket.setText(selected.getKodeTiket());
                txtKodeTiket.setDisable(true);
                txtNamaTiket.setText(selected.getNamaTiket());
                cbJenisKendaraan.setValue(selected.getJenisKendaraan());
                txtHarga.setText(String.valueOf((int) selected.getHarga()));
            }
        });

        txtKodeTiket.setDisable(true);
        loadData();
        fillAutoKode();
    }

    private void fillAutoKode() {
        try {
            txtKodeTiket.setText(dao.generateNextKode());
        } catch (SQLException e) {
            txtKodeTiket.setText("TK001");
        }
    }

    @FXML
    public void handleSimpan() {
        if (tblTiketKendaraan.getSelectionModel().getSelectedItem() != null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Data ini sudah terpilih di tabel. Klik 'Ubah' untuk menyimpan perubahan, atau klik 'Reset' untuk menambah data baru.");
            return;
        }
        TiketKendaraan tk = buildFromInput();
        if (tk == null) return;
        try {
            dao.insert(tk);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Kendaraan berhasil disimpan.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbah() {
        if (tblTiketKendaraan.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tiket Kendaraan di tabel yang akan diubah.");
            return;
        }
        TiketKendaraan tk = buildFromInput();
        if (tk == null) return;
        try {
            dao.update(tk);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Kendaraan berhasil diperbarui.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mengubah data: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapus() {
        TiketKendaraan selected = tblTiketKendaraan.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tiket Kendaraan yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getKodeTiket());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Kendaraan berhasil dihapus.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus data: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        txtNamaTiket.clear();
        cbJenisKendaraan.setValue(null);
        txtHarga.clear();
        tblTiketKendaraan.getSelectionModel().clearSelection();
        txtKodeTiket.setDisable(true);
        fillAutoKode();
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAllKendaraan());
        } catch (SQLException e) {
            // Abaikan jika DB belum aktif
        }
    }

    private TiketKendaraan buildFromInput() {
        String kode = txtKodeTiket.getText().trim();
        String nama = txtNamaTiket.getText().trim();
        String jenis = cbJenisKendaraan.getValue();
        String hargaStr = txtHarga.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || jenis == null || hargaStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Nama Tiket, Jenis Kendaraan, dan Harga wajib diisi.");
            return null;
        }
        try {
            double harga = Double.parseDouble(hargaStr);
            if (harga < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Harga tidak boleh negatif.");
                return null;
            }
            return new TiketKendaraan(kode, nama, harga, 1, jenis);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Harga harus berupa angka.");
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
