package autoreport.scheduler;

import autoreport.DatabaseSource;
import autoreport.exporter.*;
import autoreport.observer.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

public final class ReportSystemFacade  {
    private final DatabaseSource dbSource;
    private final ReportEventManager eventManager;
    private final ReportExporter csvExporter;
    private final ReportExporter jsonExporter;
    private final ReportExporter txtExporter;
    private final ReportScheduler scheduler;

    private final ReportSubscriber dosen = new DosenObserver("Dosen Pengampu");
    private final ReportSubscriber timIt = new TimItObserver("Tim IT Kampus");
    private final ReportSubscriber mahasiswa = new MahasiswaObserver("Mahasiswa Kelas PPL");

    public ReportSystemFacade(String dbPath) {
        this.dbSource = new DatabaseSource(dbPath);
        this.eventManager = new ReportEventManager("CSV", "JSON", "TXT");

        this.csvExporter = attachManager(new CsvReportExporter());
        this.jsonExporter = attachManager(new JsonReportExporter());
        this.txtExporter = attachManager(new TxtReportExporter());
        this.scheduler = new ReportScheduler(this::exportAllReports);

        updateSubscriptions(true, true, true);
    }

    private ReportExporter attachManager(ReportExporter exporter) {
        exporter.setEventManager(eventManager);
        return exporter;
    }

    public void updateSubscriptions(boolean dosenSub, boolean timItSub, boolean mhsSub) {
        toggle("CSV", dosen, dosenSub);
        toggle("JSON", timIt, timItSub);
        toggle("TXT", mahasiswa, mhsSub);
    }

    private void toggle(String format, ReportSubscriber observer, boolean subscribe) {
        if (subscribe) eventManager.subscribe(format, observer);
        else eventManager.unsubscribe(format, observer);
    }

    public void exportAllReports() {
        try {
            List<String[]> data = dbSource.loadData();
            csvExporter.exportReport("Rekap Nilai CSV", data);
            jsonExporter.exportReport("Rekap Nilai JSON", data);
            txtExporter.exportReport("Rekap Nilai TXT", data);
        } catch (SQLException e) {
            System.err.println("[ERROR DATABASE] " + e.getMessage());
        }
    }

    public void simulateEmptyDataset() {
        jsonExporter.exportReport("Laporan Kosong", Collections.emptyList());
    }

    public void startPeriodicSchedule(int intervalSeconds, int cycles) {
        scheduler.runPeriodic(intervalSeconds, cycles);
    }

    public void startTimedSchedule(LocalTime targetTime) {
        scheduler.runAtTime(targetTime);
    }
}