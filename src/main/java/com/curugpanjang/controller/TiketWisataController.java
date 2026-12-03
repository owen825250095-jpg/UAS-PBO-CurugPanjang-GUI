package com.curugpanjang.controller;

import com.curugpanjang.dao.TiketWisataDAO;
import com.curugpanjang.model.TiketWisata;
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
 * Controller untuk subclass TiketWisata (TiketWisataView.fxml).
 */
public class TiketWisataController {

    @FXML private TextField txtKodeTiket;
    @FXML private TextField txtNamaTiket;
    @FXML private TextField txtHarga;
    @FXML private ComboBox<String> cbKategori;

    @FXML private TableView<TiketWisata> tblTiketWisata;
    @FXML private TableColumn<TiketWisata, String> colKode;
    @FXML private TableColumn<TiketWisata, String> colNama;
    @FXML private TableColumn<TiketWisata, String> colKategori;
    @FXML private TableColumn<TiketWisata, Double> colHarga;

    private final TiketWisataDAO dao = new TiketWisataDAO();
    private final ObservableList<TiketWisata> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbKategori.setItems(FXCollections.observableArrayList("WNI", "WNA"));

        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeTiket"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaTiket"));
        colKategori.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));

        tblTiketWisata.setItems(dataList);
        tblTiketWisata.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtKodeTiket.setText(selected.getKodeTiket());
                txtKodeTiket.setDisable(true);
                txtNamaTiket.setText(selected.getNamaTiket());
                cbKategori.setValue(selected.getKategori());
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
            txtKodeTiket.setText("TW001");
        }
    }

    @FXML
    public void handleSimpan() {
        if (tblTiketWisata.getSelectionModel().getSelectedItem() != null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Data ini sudah terpilih di tabel. Klik 'Ubah' untuk menyimpan perubahan, atau klik 'Reset' untuk menambah data baru.");
            return;
        }
        TiketWisata tw = buildFromInput();
        if (tw == null) return;
        try {
            dao.insert(tw);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Wisata berhasil disimpan.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbah() {
        if (tblTiketWisata.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tiket Wisata di tabel yang akan diubah.");
            return;
        }
        TiketWisata tw = buildFromInput();
        if (tw == null) return;
        try {
            dao.update(tw);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Wisata berhasil diperbarui.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mengubah data: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapus() {
        TiketWisata selected = tblTiketWisata.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data Tiket Wisata yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getKodeTiket());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data Tiket Wisata berhasil dihapus.");
            handleReset();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus data: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        txtNamaTiket.clear();
        cbKategori.setValue(null);
        txtHarga.clear();
        tblTiketWisata.getSelectionModel().clearSelection();
        txtKodeTiket.setDisable(true);
        fillAutoKode();
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAllWisata());
        } catch (SQLException e) {
            // Abaikan jika DB belum aktif
        }
    }

    private TiketWisata buildFromInput() {
        String kode = txtKodeTiket.getText().trim();
        String nama = txtNamaTiket.getText().trim();
        String kategori = cbKategori.getValue();
        String hargaStr = txtHarga.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || kategori == null || hargaStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Nama Tiket, Kategori, dan Harga wajib diisi.");
            return null;
        }
        try {
            double harga = Double.parseDouble(hargaStr);
            if (harga < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Harga tidak boleh negatif.");
                return null;
            }
            return new TiketWisata(kode, nama, harga, 1, kategori);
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
