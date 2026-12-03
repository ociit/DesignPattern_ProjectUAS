package autoreport.exporter;

import java.util.List;

public class TxtReportExporter extends ReportExporter {

    @Override 
    protected String formatData(List<String[]> rawData) {
        System.out.println("[Step 2 - Format] Mengonversi baris data ke format TXT tabel teks...");
        
        int colCount = rawData.get(0).length;
        int[] colWidths = new int[colCount];

        // Cari panjang karakter maksimal untuk setiap kolom
        for (String[] row : rawData) {
            for (int i = 0; i < colCount; i++) {
                if (i < row.length && row[i] != null) {
                    colWidths[i] = Math.max(colWidths[i], row[i].length());
                }
            }
        }

        // Hitung panjang total garis pemisah (termasuk " | " = 3 karakter per pemisah)
        int totalWidth = (colCount - 1) * 3;
        for (int w : colWidths) {
            totalWidth += w;
        }
        String border = "=".repeat(totalWidth);
        String headerLine = "-".repeat(totalWidth);

        // Susun setiap baris dengan padding otomatis
        StringBuilder sb = new StringBuilder();
        sb.append(border).append("\n");

        for (int r = 0; r < rawData.size(); r++) {
            String[] row = rawData.get(r);
            for (int c = 0; c < colCount; c++) {
                String cell = (c < row.length && row[c] != null) ? row[c] : "";
                sb.append(String.format("%-" + colWidths[c] + "s", cell));
                if (c < colCount - 1) {
                    sb.append(" | ");
                }
            }
            sb.append("\n");

            // Garis pemisah tipis di bawah header (baris pertama)
            if (r == 0) {
                sb.append(headerLine).append("\n");
            }
        }

        sb.append(border).append("\n");
        return sb.toString();
    }

    @Override 
    protected String getFileExtension() {
        return "txt";
    }
}
