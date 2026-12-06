package autoreport.observer;

/**
 * Concrete Observer untuk penerima Tim IT (khusus laporan format JSON).
 */
public class TimItObserver implements ReportSubscriber {
    private final String timId;

    public TimItObserver(String timId) {
        this.timId = timId;
    }

    @Override
    public void update(String reportTitle, String format, String filePath, boolean isSuccess, String message) {
        if (isSuccess) {
            System.out.println("[Notifikasi -> Tim IT (" + timId + ")] Payload/Laporan \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") telah diterima untuk integrasi sistem. File: " + filePath);
        } else {
            System.out.println("[Notifikasi -> Tim IT (" + timId + ")] Ekspor laporan \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") GAGAL. Detail: " + message);
        }
    }
}
