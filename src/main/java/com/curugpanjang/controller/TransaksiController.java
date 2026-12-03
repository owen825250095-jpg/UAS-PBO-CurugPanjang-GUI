package com.curugpanjang.controller;

import com.curugpanjang.dao.PembayaranDAO;
import com.curugpanjang.dao.PengunjungDAO;
import com.curugpanjang.dao.PetugasDAO;
import com.curugpanjang.dao.TiketDAO;
import com.curugpanjang.dao.TransaksiDAO;
import com.curugpanjang.model.Pembayaran;
import com.curugpanjang.model.Pengunjung;
import com.curugpanjang.model.Petugas;
import com.curugpanjang.model.Tiket;
import com.curugpanjang.model.TiketKendaraan;
import com.curugpanjang.model.TiketWisata;
import com.curugpanjang.model.Transaksi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controller Loket Kasir & Cetak Struk untuk class Transaksi (TransaksiView.fxml).
 * Petugas cukup menginput Nama Pengunjung, Jenis Kelamin, Jumlah Tiket, dan Metode Pembayaran.
 * ID Pengunjung, ID Pembayaran, dan No Transaksi dibuat otomatis dan disimpan sekaligus ke PostgreSQL.
 */
public class TransaksiController {

    private static final String LOKASI_DEFAULT = "Curug Panjang";

    @FXML private ComboBox<Petugas> cbPetugas;
    @FXML private Label lblAutoInfo;

    @FXML private TextField txtNamaPengunjung;
    @FXML private ComboBox<String> cbJenisKelamin;
    @FXML private ComboBox<String> cbMetodeBayar;

    @FXML private VBox boxTiketWisata;
    @FXML private VBox boxTiketKendaraan;
    @FXML private Label lblTotal;

    @FXML private TextField txtCari;
    @FXML private TableView<Transaksi> tblTransaksi;
    @FXML private TableColumn<Transaksi, String> colNoTrx;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colJam;
    @FXML private TableColumn<Transaksi, String> colPengunjung;
    @FXML private TableColumn<Transaksi, String> colPetugas;
    @FXML private TableColumn<Transaksi, String> colMetode;
    @FXML private TableColumn<Transaksi, Double> colTotal;

    @FXML private TextArea txtStruk;

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final PengunjungDAO pengunjungDAO = new PengunjungDAO();
    private final PetugasDAO petugasDAO = new PetugasDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final TiketDAO tiketDAO = new TiketDAO();

    private final ObservableList<Transaksi> transaksiList = FXCollections.observableArrayList();
    private final List<TicketRow> ticketRows = new ArrayList<>();
    private final NumberFormat rupiahFormat = NumberFormat.getIntegerInstance(new Locale("id", "ID"));

    private static class TicketRow {
        final Tiket template;
        final Spinner<Integer> spinner;

        TicketRow(Tiket template, Spinner<Integer> spinner) {
            this.template = template;
            this.spinner = spinner;
        }
    }

    @FXML
    public void initialize() {
        cbJenisKelamin.setItems(FXCollections.observableArrayList("Pria", "Wanita"));
        cbJenisKelamin.setValue("Pria");

        cbMetodeBayar.setItems(FXCollections.observableArrayList("QRIS", "Cash", "Debit", "Transfer"));
        cbMetodeBayar.setValue("QRIS");

        colNoTrx.setCellValueFactory(new PropertyValueFactory<>("noTransaksi"));
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        colJam.setCellValueFactory(new PropertyValueFactory<>("jam"));
        colPengunjung.setCellValueFactory(new PropertyValueFactory<>("namaPengunjung"));
        colPetugas.setCellValueFactory(new PropertyValueFactory<>("namaPetugas"));
        colMetode.setCellValueFactory(new PropertyValueFactory<>("metodePembayaran"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        tblTransaksi.setItems(transaksiList);

        tblTransaksi.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                txtStruk.setText(selected.generateStrukText());
            }
        });

        loadMasterData();
        loadTransaksiData();
        updateNextAutoBadge();
    }

    private void loadMasterData() {
        try {
            List<Petugas> petugasList = petugasDAO.findAll();
            cbPetugas.setItems(FXCollections.observableArrayList(petugasList));
            if (!petugasList.isEmpty()) {
                cbPetugas.getSelectionModel().selectFirst();
            }

            // Muat semua tiket dari DB secara polimorfik ke panel quick-input
            boxTiketWisata.getChildren().clear();
            boxTiketKendaraan.getChildren().clear();
            ticketRows.clear();

            List<Tiket> semuaTiket = tiketDAO.findAll();
            for (Tiket tiket : semuaTiket) {
                HBox rowNode = createTicketInputRow(tiket);
                if (tiket instanceof TiketWisata) {
                    boxTiketWisata.getChildren().add(rowNode);
                } else if (tiket instanceof TiketKendaraan) {
                    boxTiketKendaraan.getChildren().add(rowNode);
                }
            }

            if (boxTiketWisata.getChildren().isEmpty()) {
                boxTiketWisata.getChildren().add(new Label("Belum ada data Tiket Wisata."));
            }
            if (boxTiketKendaraan.getChildren().isEmpty()) {
                boxTiketKendaraan.getChildren().add(new Label("Belum ada data Tiket Kendaraan."));
            }

            updateTotalLabel();
        } catch (SQLException e) {
            boxTiketWisata.getChildren().setAll(new Label("Database belum terhubung."));
            boxTiketKendaraan.getChildren().setAll(new Label("Database belum terhubung."));
        }
    }

    private HBox createTicketInputRow(Tiket tiket) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("ticket-item-row");

        VBox infoBox = new VBox(1);
        Label lblNama = new Label(tiket.getNamaTiket());
        lblNama.getStyleClass().add("ticket-item-name");
        Label lblHarga = new Label("Rp " + rupiahFormat.format((long) tiket.getHarga()));
        lblHarga.getStyleClass().add("ticket-item-price");
        infoBox.getChildren().addAll(lblNama, lblHarga);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Spinner<Integer> spinner = new Spinner<>();
        SpinnerValueFactory.IntegerSpinnerValueFactory vf =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 99, 0);
        spinner.setValueFactory(vf);
        spinner.setEditable(true);
        spinner.setPrefWidth(74);

        spinner.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            if (newText == null || newText.isBlank()) {
                vf.setValue(0);
                return;
            }
            if (!newText.matches("\\d+")) {
                spinner.getEditor().setText(oldText);
                return;
            }
            try {
                int val = Math.min(99, Math.max(0, Integer.parseInt(newText)));
                vf.setValue(val);
            } catch (NumberFormatException ignored) {
            }
        });
        spinner.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && (spinner.getEditor().getText() == null || spinner.getEditor().getText().isBlank())) {
                spinner.getEditor().setText("0");
                vf.setValue(0);
            }
        });

        spinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalLabel());

        ticketRows.add(new TicketRow(tiket, spinner));
        row.getChildren().addAll(infoBox, spacer, spinner);
        return row;
    }

    private void updateTotalLabel() {
        double total = 0;
        for (TicketRow tr : ticketRows) {
            int qty = tr.spinner.getValue() != null ? tr.spinner.getValue() : 0;
            total += tr.template.getHarga() * qty;
        }
        lblTotal.setText("Rp " + rupiahFormat.format((long) total));
    }

    private void updateNextAutoBadge() {
        try {
            lblAutoInfo.setText(transaksiDAO.generateNextNoTransaksi());
        } catch (SQLException e) {
            lblAutoInfo.setText("AUTO");
        }
    }

    @FXML
    public void handleSimpanTransaksi() {
        String namaPengunjung = txtNamaPengunjung.getText() == null ? "" : txtNamaPengunjung.getText().trim();
        String jenisKelamin = cbJenisKelamin.getValue();
        Petugas petugas = cbPetugas.getValue();
        String metode = cbMetodeBayar.getValue();

        if (namaPengunjung.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Nama Pengunjung wajib diisi.");
            txtNamaPengunjung.requestFocus();
            return;
        }
        if (petugas == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Data Petugas belum tersedia. Pastikan database terhubung.");
            return;
        }
        if (metode == null || metode.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Pilih Metode Pembayaran terlebih dahulu.");
            return;
        }

        // Kumpulkan semua tiket yang jumlahnya > 0 secara polimorfik
        List<Tiket> selectedTickets = new ArrayList<>();
        for (TicketRow tr : ticketRows) {
            int qty = tr.spinner.getValue() != null ? tr.spinner.getValue() : 0;
            if (qty > 0) {
                if (tr.template instanceof TiketWisata tw) {
                    selectedTickets.add(new TiketWisata(
                            tw.getKodeTiket(), tw.getNamaTiket(), tw.getHarga(), qty, tw.getKategori()));
                } else if (tr.template instanceof TiketKendaraan tk) {
                    selectedTickets.add(new TiketKendaraan(
                            tk.getKodeTiket(), tk.getNamaTiket(), tk.getHarga(), qty, tk.getJenisKendaraan()));
                }
            }
        }

        if (selectedTickets.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi",
                    "Minimal pilih 1 tiket (Tiket Wisata atau Tiket Kendaraan) dengan jumlah > 0.");
            return;
        }

        try {
            // Semua ID di-generate otomatis oleh sistem!
            String idPengunjung = pengunjungDAO.generateNextId();
            String idPembayaran = pembayaranDAO.generateNextId();
            String noTransaksi = transaksiDAO.generateNextNoTransaksi();

            LocalDateTime now = LocalDateTime.now();
            String tanggal = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String jam = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));

            Pengunjung pengunjung = new Pengunjung(idPengunjung, namaPengunjung, jenisKelamin);

            Transaksi trx = new Transaksi(noTransaksi, tanggal, jam, LOKASI_DEFAULT, 0);
            trx.setPengunjung(pengunjung);
            trx.setPetugas(petugas);
            for (Tiket t : selectedTickets) {
                trx.addTiket(t);
            }
            double total = trx.hitungTotal();

            Pembayaran pembayaran = new Pembayaran(idPembayaran, metode, total);
            trx.setPembayaran(pembayaran);

            // Simpan otomatis sekaligus ke pengunjung, pembayaran, transaksi, transaksi_tiket
            transaksiDAO.insertOtomatis(trx);

            // Jalankan interface CetakStruk (console) + tampilkan di panel struk GUI
            trx.cetakStruk();
            txtStruk.setText(trx.generateStrukText());

            showAlert(Alert.AlertType.INFORMATION, "Transaksi Berhasil",
                    "Data otomatis tersimpan ke database!\n\n"
                    + "No Transaksi : " + noTransaksi + "\n"
                    + "Pengunjung   : " + namaPengunjung + " (" + idPengunjung + ")\n"
                    + "Total Bayar  : Rp " + rupiahFormat.format((long) total) + " (" + metode + ")");

            handleReset();
            loadTransaksiData();
            updateNextAutoBadge();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menyimpan transaksi: " + e.getMessage());
        }
    }

    @FXML
    public void handleCari() {
        String keyword = txtCari.getText() == null ? "" : txtCari.getText().trim();
        try {
            transaksiList.setAll(transaksiDAO.search(keyword));
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal mencari transaksi: " + e.getMessage());
        }
    }

    @FXML
    public void handleCetakStruk() {
        Transaksi selected = tblTransaksi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih transaksi di tabel untuk mencetak ulang struk.");
            return;
        }
        selected.cetakStruk();
        txtStruk.setText(selected.generateStrukText());
        showAlert(Alert.AlertType.INFORMATION, "Cetak Struk", "Struk ditampilkan di panel kanan dan dicetak ke console.");
    }

    @FXML
    public void handleHapusTransaksi() {
        Transaksi selected = tblTransaksi.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih transaksi yang akan dihapus.");
            return;
        }
        try {
            transaksiDAO.delete(selected.getNoTransaksi());
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Transaksi berhasil dihapus.");
            txtStruk.clear();
            loadTransaksiData();
            updateNextAutoBadge();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error Database", "Gagal menghapus transaksi: " + e.getMessage());
        }
    }

    @FXML
    public void handleReset() {
        txtNamaPengunjung.clear();
        cbJenisKelamin.setValue("Pria");
        cbMetodeBayar.setValue("QRIS");
        for (TicketRow tr : ticketRows) {
            tr.spinner.getValueFactory().setValue(0);
        }
        updateTotalLabel();
        txtNamaPengunjung.requestFocus();
    }

    private void loadTransaksiData() {
        try {
            transaksiList.setAll(transaksiDAO.findAll());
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
