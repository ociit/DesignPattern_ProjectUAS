package autoreport.observer;

/**
 * Concrete Observer untuk penerima Mahasiswa (khusus laporan format Text .txt).
 */
public class MahasiswaObserver implements ReportSubscriber {
    private final String penerima;

    public MahasiswaObserver(String penerima) {
        this.penerima = penerima;
    }

    @Override
    public void update(String reportTitle, String format, String filePath, boolean isSuccess, String message) {
        if (isSuccess) {
            System.out.println("[Notifikasi -> Mahasiswa (" + penerima + ")] Rekap laporan \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") siap dibaca. File: " + filePath);
        } else {
            System.out.println("[Notifikasi -> Mahasiswa (" + penerima + ")] Pengiriman rekap \"" + reportTitle
                    + "\" (" + format.toUpperCase() + ") GAGAL. Detail: " + message);
        }
    }
}
