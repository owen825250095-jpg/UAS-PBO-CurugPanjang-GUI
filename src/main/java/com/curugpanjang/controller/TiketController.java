package com.curugpanjang.controller;

import com.curugpanjang.dao.TiketDAO;
import com.curugpanjang.model.Tiket;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

/**
 * Controller untuk abstract class Tiket (TiketView.fxml).
 * Menampilkan semua tiket (TiketWisata dan TiketKendaraan) secara polimorfik
 * dari tabel induk tiket + join ke tabel anak.
 */
public class TiketController {

    @FXML private TableView<Tiket> tblTiket;
    @FXML private TableColumn<Tiket, String> colKode;
    @FXML private TableColumn<Tiket, String> colTipe;
    @FXML private TableColumn<Tiket, String> colNama;
    @FXML private TableColumn<Tiket, Double> colHarga;
    @FXML private TableColumn<Tiket, Integer> colJumlah;
    @FXML private TableColumn<Tiket, String> colDetail;
    @FXML private TableColumn<Tiket, Double> colSubtotal;
    @FXML private TextArea txtInfoPolimorfik;

    private final TiketDAO dao = new TiketDAO();
    private final ObservableList<Tiket> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeTiket"));
        colTipe.setCellValueFactory(new PropertyValueFactory<>("tipeTiket"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("namaTiket"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colDetail.setCellValueFactory(new PropertyValueFactory<>("detailKhusus"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        tblTiket.setItems(dataList);
        tblTiket.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                selected.tampilkanInfo(); // Polymorphic call ke console
                txtInfoPolimorfik.setText(
                        "Class Konkret : " + selected.getClass().getSimpleName() + "\n"
                        + "Kode Tiket    : " + selected.getKodeTiket() + "\n"
                        + "Tipe          : " + selected.getTipeTiket() + "\n"
                        + "Nama Tiket    : " + selected.getNamaTiket() + "\n"
                        + "Detail Khusus : " + selected.getDetailKhusus() + "\n"
                        + "Harga         : Rp " + (int) selected.getHarga() + "\n"
                        + "Jumlah Default: " + selected.getJumlah() + "\n"
                        + "Subtotal      : Rp " + (int) selected.getSubtotal()
                );
            }
        });

        loadData();
    }

    @FXML
    public void handleRefresh() {
        loadData();
    }

    @FXML
    public void handleHapus() {
        Tiket selected = tblTiket.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih tiket yang akan dihapus.");
            return;
        }
        try {
            dao.delete(selected.getKodeTiket());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data tiket berhasil dihapus.");
            txtInfoPolimorfik.clear();
            loadData();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus tiket: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            dataList.setAll(dao.findAll());
        } catch (SQLException e) {
            // Abaikan jika DB belum aktif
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
