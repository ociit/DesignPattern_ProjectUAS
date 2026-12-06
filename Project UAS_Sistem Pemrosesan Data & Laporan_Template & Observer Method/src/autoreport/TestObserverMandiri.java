package autoreport;

import autoreport.exporter.CsvReportExporter;
import autoreport.exporter.JsonReportExporter;
import autoreport.exporter.ReportExporter;
import autoreport.exporter.TxtReportExporter;
import autoreport.observer.DosenObserver;
import autoreport.observer.MahasiswaObserver;
import autoreport.observer.ReportEventManager;
import autoreport.observer.ReportSubscriber;
import autoreport.observer.TimItObserver;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Pengujian mandiri interaktif untuk bagian Observer Pattern tanpa mengubah Main.java.
 */
public class TestObserverMandiri {
    public static void main(String[] args) {
        DatabaseSource dbSource = new DatabaseSource("data/rekap_nilai.db");

        // 1. Siapkan Event Manager dan ketiga Concrete Observer
        ReportEventManager eventManager = new ReportEventManager("CSV", "JSON", "TXT");

        ReportSubscriber dosenObserver = new DosenObserver("Dosen Pengampu");
        ReportSubscriber timItObserver = new TimItObserver("Tim IT Kampus");
        ReportSubscriber mahasiswaObserver = new MahasiswaObserver("Mahasiswa Kelas PPL");

        // 2. Hubungkan Event Manager ke masing-masing Exporter (Template Method)
        ReportExporter csvExporter = new CsvReportExporter();
        csvExporter.setEventManager(eventManager);

        ReportExporter jsonExporter = new JsonReportExporter();
        jsonExporter.setEventManager(eventManager);

        ReportExporter txtExporter = new TxtReportExporter();
        txtExporter.setEventManager(eventManager);

        try (Scanner scanner = new Scanner(System.in)) {
            List<String[]> dataMahasiswa = dbSource.loadData();

            boolean lanjut = true;
            while (lanjut) {
                System.out.println("\n=== PENGATURAN SUBSCRIBE / UNSUBSCRIBE OBSERVER ===");
                boolean dosenSub = askSubscribe(scanner, "Dosen (Format CSV)");
                boolean timItSub = askSubscribe(scanner, "Tim IT (Format JSON)");
                boolean mahasiswaSub = askSubscribe(scanner, "Mahasiswa (Format TXT)");

                updateSubscription(eventManager, "CSV", dosenObserver, dosenSub);
                updateSubscription(eventManager, "JSON", timItObserver, timItSub);
                updateSubscription(eventManager, "TXT", mahasiswaObserver, mahasiswaSub);

                System.out.println("\n--- Status Validasi Subscription ---");
                System.out.println("Dosen (CSV)     : " + (dosenSub ? "SUBSCRIBE" : "UNSUBSCRIBE"));
                System.out.println("Tim IT (JSON)   : " + (timItSub ? "SUBSCRIBE" : "UNSUBSCRIBE"));
                System.out.println("Mahasiswa (TXT) : " + (mahasiswaSub ? "SUBSCRIBE" : "UNSUBSCRIBE"));

                System.out.println("\n=== MENJALANKAN PROSES EKSPOR LAPORAN ===");
                csvExporter.exportReport("Rekap Nilai CSV", dataMahasiswa);
                jsonExporter.exportReport("Rekap Nilai JSON", dataMahasiswa);
                txtExporter.exportReport("Rekap Nilai TXT", dataMahasiswa);

                lanjut = askYesNo(scanner, "\nIngin uji ulang ubah subscribe/unsubscribe? (y/n): ");
            }

            System.out.println("Pengujian Observer selesai.");
        } catch (SQLException e) {
            System.err.println("[ERROR DATABASE] Gagal membaca SQLite: " + e.getMessage());
        }
    }

    private static boolean askSubscribe(Scanner scanner, String label) {
        while (true) {
            System.out.print("Apakah " + label + " ingin subscribe notifikasi? (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("sub") || input.equals("subscribe")) {
                return true;
            }
            if (input.equals("n") || input.equals("unsub") || input.equals("unsubscribe")) {
                return false;
            }
            System.out.println("[Validasi] Input tidak valid. Ketik 'y' (subscribe) atau 'n' (unsubscribe).");
        }
    }

    private static boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y")) {
                return true;
            }
            if (input.equals("n")) {
                return false;
            }
            System.out.println("[Validasi] Input tidak valid. Ketik 'y' atau 'n'.");
        }
    }

    private static void updateSubscription(ReportEventManager manager, String format,
                                           ReportSubscriber observer, boolean shouldSubscribe) {
        if (shouldSubscribe) {
            manager.subscribe(format, observer);
        } else {
            manager.unsubscribe(format, observer);
        }
    }
}
