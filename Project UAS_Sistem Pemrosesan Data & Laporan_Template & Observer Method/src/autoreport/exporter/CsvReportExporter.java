package autoreport.exporter;

import java.util.List;

public class CsvReportExporter extends ReportExporter {
    
    @Override 
    protected String formatData(List<String[]> rawData) {
        System.out.println("[Step 2 - Format] Mengonversi baris data ke format CSV (pemisah koma)...");
        StringBuilder sb = new StringBuilder();

        for (String[] row : rawData) {
            sb.append(String.join(",", row)).append("\n");
        }
        return sb.toString();
    }

    @Override 
    protected String getFileExtension() {
        return "csv";
    }
}
