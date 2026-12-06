package autoreport.observer;

/**
 * Interface Observer (Subscriber) untuk menerima notifikasi hasil ekspor laporan.
 */
public interface ReportSubscriber {
    void update(String reportTitle, String format, String filePath, boolean isSuccess, String message);
}
