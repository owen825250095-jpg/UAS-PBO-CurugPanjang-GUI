package com.curugpanjang.controller;

import com.curugpanjang.dao.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Controller utama untuk navigasi sidebar antar halaman FXML.
 */
public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Label lblDbStatus;

    @FXML private Button btnTransaksi;
    @FXML private Button btnPengunjung;
    @FXML private Button btnPetugas;
    @FXML private Button btnPembayaran;
    @FXML private Button btnTiket;
    @FXML private Button btnTiketWisata;
    @FXML private Button btnTiketKendaraan;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = List.of(
                btnTransaksi, btnPengunjung, btnPetugas, btnPembayaran,
                btnTiket, btnTiketWisata, btnTiketKendaraan
        );

        updateDbStatus();
        showTransaksi();
    }

    private void updateDbStatus() {
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            lblDbStatus.setText("● DB Terhubung");
            lblDbStatus.getStyleClass().removeAll("status-error");
            if (!lblDbStatus.getStyleClass().contains("status-ok")) {
                lblDbStatus.getStyleClass().add("status-ok");
            }
        } else {
            lblDbStatus.setText("● DB Terputus");
            lblDbStatus.getStyleClass().removeAll("status-ok");
            if (!lblDbStatus.getStyleClass().contains("status-error")) {
                lblDbStatus.getStyleClass().add("status-error");
            }
        }
    }

    @FXML
    public void handleRefreshDb() {
        boolean connected = DatabaseConnection.testConnection();
        updateDbStatus();

        Alert alert = new Alert(connected ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alert.setTitle("Status Koneksi Database");
        alert.setHeaderText(connected ? "Koneksi PostgreSQL Berhasil!" : "Koneksi PostgreSQL Gagal");
        if (connected) {
            alert.setContentText("Berhasil terhubung ke:\n" + DatabaseConnection.getUrl());
        } else {
            alert.setContentText("Gagal terhubung ke:\n" + DatabaseConnection.getUrl()
                    + "\n\nDetail error:\n" + DatabaseConnection.getLastError());
        }
        alert.showAndWait();
    }

    @FXML
    public void showTransaksi() {
        loadView("/com/curugpanjang/fxml/TransaksiView.fxml", btnTransaksi);
    }

    @FXML
    public void showPengunjung() {
        loadView("/com/curugpanjang/fxml/PengunjungView.fxml", btnPengunjung);
    }

    @FXML
    public void showPetugas() {
        loadView("/com/curugpanjang/fxml/PetugasView.fxml", btnPetugas);
    }

    @FXML
    public void showPembayaran() {
        loadView("/com/curugpanjang/fxml/PembayaranView.fxml", btnPembayaran);
    }

    @FXML
    public void showTiket() {
        loadView("/com/curugpanjang/fxml/TiketView.fxml", btnTiket);
    }

    @FXML
    public void showTiketWisata() {
        loadView("/com/curugpanjang/fxml/TiketWisataView.fxml", btnTiketWisata);
    }

    @FXML
    public void showTiketKendaraan() {
        loadView("/com/curugpanjang/fxml/TiketKendaraanView.fxml", btnTiketKendaraan);
    }

    private void loadView(String fxmlPath, Button activeButton) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Node view = loader.load();
            contentPane.getChildren().setAll(view);

            for (Button btn : navButtons) {
                btn.getStyleClass().remove("nav-button-active");
            }
            if (activeButton != null && !activeButton.getStyleClass().contains("nav-button-active")) {
                activeButton.getStyleClass().add("nav-button-active");
            }
        } catch (IOException e) {
            e.printStackTrace();
            Label errorLabel = new Label("Gagal memuat halaman: " + fxmlPath + "\n" + e.getMessage());
            errorLabel.getStyleClass().add("status-error");
            contentPane.getChildren().setAll(errorLabel);
        }
    }
}
