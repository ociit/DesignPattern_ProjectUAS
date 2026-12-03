package autoreport.exporter;

import java.util.List;

public class JsonReportExporter extends ReportExporter {

    @Override 
    protected String formatData(List<String[]> rawData) {
        System.out.println("[Step 2 - Format] Mengonversi baris data ke format JSON...");
        
        String[] headers = rawData.get(0);
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        // Mulai dari index 1 (index 0 adalah header atau key JSON)
        for (int r = 1; r < rawData.size(); r++) {
            String[] row = rawData.get(r);
            sb.append(" {\n");

            for (int c = 0; c < headers.length; c++) {
                String key = headers[c];
                String value = (c < row.length && row[c] != null) ? row[c].replace("\"", "\\\"") : "";
                sb.append("    \"").append(key).append("\": \"").append(value).append("\"");

                if (c < headers.length - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }

            sb.append("  }");
            if (r < rawData.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }

        sb.append("]\n");
        return sb.toString();
    }

    @Override 
    protected String getFileExtension() {
        return "json";
    }
}
