package autoreport;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import autoreport.observer.*;
import autoreport.exporter.*;

public class TestExporterMandiri {
    public static void main(String[] args) {
        
        // Inisiasi sumber data dari folder data/
        DatabaseSource dbSource = new DatabaseSource("data/rekap_nilai.db");

        // Observer tiruan (dummy) untuk memverifikasi pemicu notifikasi
        ExportObserver dummyObserver = (judul, format, sukses, pesan) -> {
            String status = sukses ? "BERHASIL" : "GAGAL";
            System.out.println("[DUMMY NOTIF - " + status + "] " + judul + " (" + format + ") -> " + pesan);
        };

        try {
            // Baca data mentah dari file databse
            List<String[]> dataMahasiswa = dbSource.loadData();
            
            // --- UJI 1: Ekspor ke format CSV ---
            ReportExporter csvExporter = new CsvReportExporter();
            csvExporter.addObserver(dummyObserver);
            csvExporter.exportReport("Rekap Nilai CSV", dataMahasiswa);

            // --- UJI 2: Ekspor ke format TXT ---
            ReportExporter txtExporter = new TxtReportExporter();
            txtExporter.addObserver(dummyObserver);
            txtExporter.exportReport("Rekap Nilai TXT", dataMahasiswa);

            // --- UJI 3: Ekspor ke format JSON ---
            ReportExporter jsonExporter = new JsonReportExporter();
            jsonExporter.addObserver(dummyObserver);
            jsonExporter.exportReport("Rekap Nilai JSON", dataMahasiswa);

            // --- UJI 4: Simulasi Gagal (Data Kosong) ---
            List<String[]> dataKosong = new ArrayList<>();
            jsonExporter.exportReport("Laporan Kosong", dataKosong);

        } catch (SQLException e) {
            System.err.println("[ERROR DATABASE] Gagal membaca SQLite: " + e.getMessage());
        }
    }
}
