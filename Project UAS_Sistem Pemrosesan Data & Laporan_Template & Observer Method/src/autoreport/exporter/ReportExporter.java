package autoreport.exporter;

import autoreport.observer.ExportObserver;
import autoreport.observer.ReportEventManager;
import autoreport.observer.ReportSubscriber;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class ReportExporter {
    private final List<ExportObserver> observers = new ArrayList<>();
    private ReportEventManager eventManager = new ReportEventManager();

    // Manajemen Observer (Publisher)
    public void setEventManager(ReportEventManager eventManager) {
        if (eventManager != null) {
            this.eventManager = eventManager;
        }
    }

    public ReportEventManager getEventManager() {
        return eventManager;
    }

    public void subscribe(String eventType, ReportSubscriber subscriber) {
        eventManager.subscribe(eventType, subscriber);
    }

    public void unsubscribe(String eventType, ReportSubscriber subscriber) {
        eventManager.unsubscribe(eventType, subscriber);
    }

    public void addObserver(ExportObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ExportObserver observer) {
        observers.remove(observer);
    }

    protected void notifyObservers(String reportTitle, boolean isSuccess, String message) {
        notifyObservers(reportTitle, null, isSuccess, message);
    }

    protected void notifyObservers(String reportTitle, String filePath, boolean isSuccess, String message) {
        String format = getFileExtension();
        for (ExportObserver observer : observers) {
            observer.onExportCompleted(reportTitle, format, isSuccess, message);
        }
        eventManager.notifySubscribers(format.toUpperCase(), reportTitle, format, filePath, isSuccess, message);
    }

    // -- Urutan langkah Utama (Template Method)
    public final void exportReport(String reportTitle, List<String[]> rawData) {
        System.out.println("\n[Template] Memulai proses eskpor: " + reportTitle + " (" + getFileExtension().toUpperCase() + ")");

        try {
            // Langkah 1: Validasi data (baku untuk semua format)
            validateData(rawData);

            // Langkah 2: format data
            String formattedContent = formatData(rawData);

            // Langkah 3: simpan ke file fisik (baku untuk semua format)
            String savedPath = saveToFile(reportTitle, formattedContent);

            // Langkah 4: memberitahu semua observer bahwa ekspor SUKSES
            notifyObservers(reportTitle, savedPath, true, "File berhasil dibuat di: " + savedPath);
        
        } catch (Exception e) {
            // Langkah 4 (Alternatif): Beri tahu semua Observer bahwa ekspor GAGAL
            notifyObservers(reportTitle, null, false, "Terjadi kesalahan: " + e.getMessage());
        }
    }

    // Konkret: Langkah 1 (sama untuk semua subclass)
    protected void validateData(List<String[]> rawData) {
        if (rawData == null || rawData.isEmpty()) {
            throw new IllegalArgumentException("Dataset laporan kosong, proses ekspor dibatalkan.");
        }
        System.out.println("[Step 1 - Validasi] Data valid (" + rawData.size() + " baris ditemukan).");
    }

    // Langkah Abstract
    protected abstract String formatData(List<String[]> rawData);
    protected abstract String getFileExtension();

    // Konkret: Langkah 2 (sama untuk semua subclass)
    protected String saveToFile(String reportTitle, String content) throws IOException {
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        String sanitizedName = reportTitle.toLowerCase().replaceAll("\\s+", "_");
        String filePath = "output/" + sanitizedName + "." + getFileExtension();

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(content);
        }

        System.out.println("[Step 3 - Simpan] Berhasil menulis file ke " + filePath);
        return filePath;
    }
}
