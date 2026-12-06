package autoreport.observer;

/**
 * Concrete Observer untuk penerima Dosen (khusus laporan format CSV).
 */
public class DosenObserver implements ReportSubscriber {
    private final String namaDosen;

    public DosenObserver(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    @Override
    public void update(String reportTitle, String format, String filePath, boolean isSuccess, String message) {
        if (isSuccess) {
            System.out.println("[Notifikasi -> Dosen (" + namaDosen + ")] Laporan \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") berhasil dikirim. File: " + filePath);
        } else {
            System.out.println("[Notifikasi -> Dosen (" + namaDosen + ")] Pengiriman laporan \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") GAGAL. Detail: " + message);
        }
    }
}
