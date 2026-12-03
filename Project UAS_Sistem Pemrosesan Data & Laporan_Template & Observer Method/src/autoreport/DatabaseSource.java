package autoreport;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseSource {
    private final String jdbcUrl;

    public DatabaseSource(String dbFilePath) {
        this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[DRIVER ERROR] File lib/sqlite-jdbc.jar tidak terbaca: " + e.getMessage());
        }
        initDatabaseIfEmpty();
    }

    // Buat database otomatis kalau belum ada
    private void initDatabaseIfEmpty() {
        File dataDir = new File("data");
        
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        String createTableSql = """
            CREATE TABLE IF NOT EXISTS rekap_nilai_mahasiswa (
                NRP TEXT PRIMARY KEY,
                Nama TEXT NOT NULL,
                Mata_Kuliah TEXT NOT NULL,
                UTS INTEGER,
                UAS INTEGER,
                Nilai_Akhir INTEGER,
                Grade TEXT
            );
            """;
        
            try (Connection conn = DriverManager.getConnection(jdbcUrl);
                Statement stmt = conn.createStatement()) {
                    
                    stmt.execute(createTableSql);

                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM rekap_nilai_mahasiswa");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640024', 'Rasyid Ridho', 'Pemodelan Perangkat Lunak', 90, 94, 92, 'A')");
                stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640034', 'Zhulva Priya Abhipraya', 'Pemodelan Perangkat Lunak', 82, 86, 84, 'AB')");
                stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640057', 'Muhammad Bagas Prayogi', 'Pemodelan Perangkat Lunak', 78, 80, 79, 'B')");
                stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640002', 'Andi Pratama', 'Pemodelan Perangkat Lunak', 88, 92, 90, 'A')");
                stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640014', 'Dewi Lestari', 'Pemodelan Perangkat Lunak', 70, 74, 72, 'BC')");
            }
        } catch (SQLException e) {
            System.err.println("[DB INIT ERROR] Gagal menyiapkan database SQLite: " + e.getMessage());
        }
    }

    // Mengambil data terbaru dengan kueri SELECT *
    public List<String[]> loadData() throws SQLException {
        List<String[]> rawData = new ArrayList<>();
        String query = "SELECT * FROM rekap_nilai_mahasiswa";

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {

                // Ambil nama kolom tabel sebagai header
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                String[] headers = new String[columnCount];

                for (int i = 1; i <= columnCount; i++) {
                    headers[i - 1] = metaData.getColumnName(i);
                }
                rawData.add(headers);

                // Ambil seluruh baris data
                while (rs.next()) {
                    String[] row = new String[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        row[i - 1] = rs.getString(i);
                    }

                    rawData.add(row);
                }
            }
        return rawData;
    }
}
