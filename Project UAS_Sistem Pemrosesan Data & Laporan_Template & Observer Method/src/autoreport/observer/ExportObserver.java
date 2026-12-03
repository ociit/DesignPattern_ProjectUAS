package autoreport.observer;

public interface ExportObserver {
    void onExportCompleted(String reportTitle, String format, boolean isSuccess, String message);
}