package autoreport;

import autoreport.scheduler.ConsoleInputHelper;
import autoreport.scheduler.ReportSystemFacade;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ReportSystemFacade system = new ReportSystemFacade("data/rekap_nilai.db");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                switch (scanner.nextLine().trim()) {
                    case "1" -> configureObservers(scanner, system);
                    case "2" -> system.exportAllReports();
                    case "3" -> system.startPeriodicSchedule(
                            ConsoleInputHelper.askPositiveInt(scanner, "Interval waktu (detik): "),
                            ConsoleInputHelper.askPositiveInt(scanner, "Jumlah siklus ekspor: "));
                    case "4" -> system.startTimedSchedule(
                            ConsoleInputHelper.askTime(scanner, "Jam target ekspor (HH:mm): "));
                    case "5" -> system.simulateEmptyDataset();
                    case "0" -> running = false;
                    default -> System.out.println("[Validasi] Pilih menu 0 sampai 5.");
                }
            }
            System.out.println("Program selesai.");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== SISTEM EKSPOR LAPORAN OTOMATIS ===");
        System.out.println("1. Atur Subscribe / Unsubscribe Observer");
        System.out.println("2. Ekspor Laporan Manual Sekarang");
        System.out.println("3. Jalankan Scheduler Otomatis (Interval Detik)");
        System.out.println("4. Jalankan Scheduler Otomatis (Set Jam HH:mm)");
        System.out.println("5. Simulasi Dataset Kosong (Validasi Template Method)");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu (0-5): ");
    }

    private static void configureObservers(Scanner scanner, ReportSystemFacade system) {
        System.out.println("\n--- Pengaturan Subscription ---");
        boolean dosen = ConsoleInputHelper.askYesNo(scanner, "Dosen (CSV) subscribe? (y/n): ");
        boolean timIt = ConsoleInputHelper.askYesNo(scanner, "Tim IT (JSON) subscribe? (y/n): ");
        boolean mhs = ConsoleInputHelper.askYesNo(scanner, "Mahasiswa (TXT) subscribe? (y/n): ");

        system.updateSubscriptions(dosen, timIt, mhs);
        System.out.printf("Status tersimpan -> Dosen: %s | Tim IT: %s | Mahasiswa: %s%n",
                dosen ? "SUB" : "UNSUB", timIt ? "SUB" : "UNSUB", mhs ? "SUB" : "UNSUB");
    }
}