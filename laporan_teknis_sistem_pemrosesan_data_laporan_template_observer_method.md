# Laporan Teknis: Sistem Pemrosesan Data & Laporan Otomatis (*Template Method* & *Observer Pattern*)

---

## 1. Ringkasan Eksekutif Proyek

Proyek ini merupakan sistem pemrosesan dan ekspor laporan data akademik mahasiswa berbasis bahasa pemrograman **Java** yang terintegrasi dengan database relasional ringan **SQLite**. Sistem ini dirancang untuk mengotomatiskan pengambilan data nilai mahasiswa dari database dan mengekspornya ke dalam berbagai format dokumen terstruktur (**CSV**, **JSON**, dan **TXT**).

Secara arsitektural, proyek ini mengimplementasikan dua pola desain perangkat lunak (*Design Patterns*) utama dari kategori *Behavioral Design Patterns*:
1. **Template Method Pattern:** Menstandarkan kerangka kerja (*skeleton*) algoritma pemrosesan laporan (validasi $\rightarrow$ pemformatan $\rightarrow$ penyimpanan file $\rightarrow$ notifikasi) pada kelas abstrak induk, sembari mendelegasikan logika spesifik pemformatan data kepada masing-masing kelas turunan (*subclass*).
2. **Observer Pattern:** Membangun mekanisme *publish-subscribe* yang memisahkan (*decoupling*) proses inti pembuatan laporan dari sistem pemantauan/notifikasi status eksekusi (berhasil atau gagal).

---

## 2. Struktur Direktori & Komponen Sistem

Berikut adalah peta struktur direktori beserta fungsi masing-masing komponen di dalam proyek:

```text
Project UAS_Sistem Pemrosesan Data & Laporan_Template & Observer Method/
├── data/
│   └── rekap_nilai.db                  # File database fisik SQLite
├── lib/
│   ├── slf4j-api.jar                   # Dependensi API logging untuk driver JDBC
│   ├── slf4j-nop.jar                   # Implementasi no-operation logger (menekan warning SLF4J)
│   └── sqlite-jdbc.jar                 # Driver JDBC resmi untuk koneksi Java ke SQLite
├── output/
│   ├── rekap_nilai_csv.csv             # Hasil ekspor format Comma-Separated Values
│   ├── rekap_nilai_json.json           # Hasil ekspor format JavaScript Object Notation
│   └── rekap_nilai_txt.txt             # Hasil ekspor format Tabel Teks (ASCII)
├── src/autoreport/
│   ├── exporter/
│   │   ├── ReportExporter.java         # [Abstract Class] Template Method & Subject/Publisher
│   │   ├── CsvReportExporter.java      # [Concrete Class] Implementasi format CSV
│   │   ├── JsonReportExporter.java     # [Concrete Class] Implementasi format JSON
│   │   └── TxtReportExporter.java      # [Concrete Class] Implementasi format TXT
│   ├── observer/
│   │   └── ExportObserver.java         # [Interface] Kontrak penerima notifikasi (Subscriber)
│   ├── scheduler/
│   │   └── ReportScheduler.java        # [Placeholder] Rancangan penjadwalan otomatis
│   ├── DatabaseSource.java             # Pengelola koneksi, inisialisasi, dan kueri SQLite
│   ├── Main.java                       # Entry point utama aplikasi (stub/kerangka awal)
│   └── TestExporterMandiri.java        # Driver/Runner pengujian seluruh fitur ekspor & observer
└── run.bat                             # Skrip otomatisasi kompilasi dan eksekusi (Windows)
```

---

## 3. Arsitektur & Keterkaitan Antar File (*Class & Flow Diagram*)

### 3.1. Diagram Relasi Kelas (UML Class Representation)

```text
+-----------------------------------+
|         DatabaseSource            |
+-----------------------------------+
| - jdbcUrl: String                 |
+-----------------------------------+
| + DatabaseSource(dbFilePath)      |
| - initDatabaseIfEmpty(): void     |
| + loadData(): List<String[]>      |
+-----------------------------------+
                  |
                  | menyuplai List<String[]>
                  v
+-----------------------------------+         notifies         +-----------------------------------+
|       TestExporterMandiri         | -----------------------> |      <<interface>>                |
|        (Client / Runner)          |                          |      ExportObserver               |
+-----------------------------------+                          +-----------------------------------+
                  |                                            | + onExportCompleted(title,        |
                  | menginstansiasi & memicu                   |   format, isSuccess, message)     |
                  v                                            +-----------------------------------+
+-----------------------------------------------------------+                    ^
|                    <<abstract>>                           |                    | observes
|                   ReportExporter                          |--------------------+
|        (Template Class & Observer Subject)                |
+-----------------------------------------------------------+
| - observers: List<ExportObserver>                         |
+-----------------------------------------------------------+
| + addObserver(observer: ExportObserver): void             |
| + removeObserver(observer: ExportObserver): void          |
| # notifyObservers(title, isSuccess, msg): void            |
| + exportReport(title, rawData): void  <<TEMPLATE METHOD>> |
| # validateData(rawData): void                             |
| # formatData(rawData): String         <<ABSTRACT>>        |
| # getFileExtension(): String          <<ABSTRACT>>        |
| # saveToFile(title, content): String                      |
+-----------------------------------------------------------+
              ^                   ^                   ^
              | extends           | extends           | extends
  +-----------+-------+   +-------+-----------+   +---+---------------+
  | CsvReportExporter |   | JsonReportExporter|   | TxtReportExporter |
  +-------------------+   +-------------------+   +-------------------+
  | # formatData()    |   | # formatData()    |   | # formatData()    |
  | # getFileExt()    |   | # getFileExt()    |   | # getFileExt()    |
  +-------------------+   +-------------------+   +-------------------+
```

### 3.2. Alur Eksekusi Lintas File (*End-to-End Flow*)
1. **Inisiasi Skrip (`run.bat`):** Mengompilasi seluruh berkas `.java` di dalam paket `autoreport` dan mengeksekusi `TestExporterMandiri` dengan menyertakan pustaka SQLite JDBC pada *classpath*.
2. **Akuisisi Data (`TestExporterMandiri` $\leftrightarrow$ `DatabaseSource`):** `TestExporterMandiri` memanggil `DatabaseSource`. Jika file `data/rekap_nilai.db` belum ada, `DatabaseSource` otomatis membuat tabel `rekap_nilai_mahasiswa` beserta 5 data awal (*seeding*), lalu mengembalikannya dalam struktur `List<String[]>` di mana indeks ke-`0` adalah *header* kolom.
3. **Registrasi Observer (`TestExporterMandiri` $\rightarrow$ `ReportExporter` & `ExportObserver`):** Klien membuat objek *concrete exporter* (`CsvReportExporter`, `TxtReportExporter`, atau `JsonReportExporter`) dan mendaftarkan objek `ExportObserver` melalui `addObserver()`.
4. **Eksekusi Template Method (`ReportExporter.exportReport`):**
   - Menjalankan `validateData()` (konkret di induk).
   - Memanggil `formatData()` (polimorfik; dieksekusi oleh *subclass* terkait).
   - Menjalankan `saveToFile()` (konkret di induk; menulis ke folder `output/`).
   - Memanggil `notifyObservers()` untuk memberi tahu seluruh `ExportObserver` apakah proses berhasil atau melempar eksepsi.

---

## 4. Bedah Kode Secara Rinci Per File & Per Blok

### 4.1. `src/autoreport/observer/ExportObserver.java`
File ini mendefinisikan kontrak antarmuka (*interface*) dalam **Observer Pattern** untuk komponen yang ingin menerima pemberitahuan setiap kali proses ekspor selesai.

```java
package autoreport.observer;

public interface ExportObserver {
    void onExportCompleted(String reportTitle, String format, boolean isSuccess, String message);
}
```
* **Blok Deklarasi & Metode Tunggal (`onExportCompleted`):**
  * Bertindak sebagai *Functional Interface* (memiliki tepat satu metode abstrak), sehingga memudahkan klien mengimplementasikannya menggunakan ekspresi *Lambda* di Java.
  * **Parameter:**
    * `reportTitle`: Judul laporan yang sedang diproses.
    * `format`: Ekstensi format file (`csv`, `json`, atau `txt`).
    * `isSuccess`: Status keberhasilan ekspor (`true` jika berhasil, `false` jika terjadi kegagalan/eksepsi).
    * `message`: Pesan detail berupa lokasi penyimpanan file atau deskripsi pesan galat (*error*).

---

### 4.2. `src/autoreport/exporter/ReportExporter.java`
Kelas abstrak ini adalah inti dari arsitektur proyek yang menggabungkan peran **Abstract Class (Template Method)** dan **Subject/Publisher (Observer Pattern)**.

#### A. Blok Manajemen Observer (*Publisher*)
```java
private final List<ExportObserver> observers = new ArrayList<>();

public void addObserver(ExportObserver observer) {
    observers.add(observer);
}

public void removeObserver(ExportObserver observer) {
    observers.remove(observer);
}

protected void notifyObservers(String reportTitle, boolean isSuccess, String message) {
    for (ExportObserver observer : observers) {
        observer.onExportCompleted(reportTitle, getFileExtension(), isSuccess, message);
    }
}
```
* **Penjelasan:** Menyimpan daftar *subscriber* dalam `List<ExportObserver>`. Metode `addObserver` dan `removeObserver` memungkinkan pendaftaran/penghapusan pendengar secara dinamis saat *runtime*. Metode `notifyObservers` melakukan iterasi ke seluruh *observer* terdaftar dan menyiarkan hasil eksekusi beserta ekstensi file yang diambil dari metode abstrak `getFileExtension()`.

#### B. Blok Kerangka Algoritma (*Template Method*)
```java
public final void exportReport(String reportTitle, List<String[]> rawData) {
    System.out.println("\n[Template] Memulai proses eskpor: " + reportTitle + " (" + getFileExtension().toUpperCase() + ")");

    try {
        // Langkah 1: Validasi data (baku untuk semua format)
        validateData(rawData);

        // Langkah 2: format data
        String formattedContent = formatData(rawData);

        // Langkah 3: simpan ke file fisik (baku untuk semua format)
        String savedPath = saveToFile(reportTitle, formattedContent);

        // Langkah 4: memberitahu semua observer bahwa ekspor SUKSES
        notifyObservers(reportTitle, true, "File berhasil dibuat di: " + savedPath);
    
    } catch (Exception e) {
        // Langkah 4 (Alternatif): Beri tahu semua Observer bahwa ekspor GAGAL
        notifyObservers(reportTitle, false, "Terjadi kesalahan: " + e.getMessage());
    }
}
```
* **Penjelasan:**
  * Kata kunci `final` pada `exportReport` adalah ciri khas **Template Method Pattern**. Ini mencegah *subclass* mengubah urutan langkah algoritma baku.
  * Blok `try-catch` membungkus seluruh tahapan sehingga apabila terjadi kegagalan pada tahap validasi (misal data kosong) maupun tahap penyimpanan I/O, sistem tidak langsung *crash*, melainkan menangkap eksepsi dan mengabarkannya ke seluruh *observer* dengan status `false`.

#### C. Blok Langkah Konkret & Hook Abstrak
```java
protected void validateData(List<String[]> rawData) {
    if (rawData == null || rawData.isEmpty()) {
        throw new IllegalArgumentException("Dataset laporan kosong, proses ekspor dibatalkan.");
    }
    System.out.println("[Step 1 - Validasi] Data valid (" + rawData.size() + " baris ditemukan).");
}

protected abstract String formatData(List<String[]> rawData);
protected abstract String getFileExtension();

protected String saveToFile(String reportTitle, String content) throws IOException {
    File outputDir = new File("output");
    if (!outputDir.exists()) {
        outputDir.mkdirs();
    }

    String sanitizedName = reportTitle.toLowerCase().replaceAll("\\s+", "_");
    String filePath = "output/" + sanitizedName + "." + getFileExtension();

    try (FileWriter writer = new FileWriter(filePath)) {
        writer.write(content);
    }

    System.out.println("[Step 3 - Simpan] Berhasil menulis file ke " + filePath);
    return filePath;
}
```
* **Penjelasan:**
  * `validateData`: Langkah standar (*invariant step*) yang memastikan dataset tidak `null` dan memiliki minimal satu baris.
  * `formatData` & `getFileExtension`: Metode abstrak (*variant steps*) yang wajib di-override oleh setiap *subclass* format laporan.
  * `saveToFile`: Langkah standar penulisan I/O. Secara otomatis membuat direktori `output/` jika belum ada, menormalisasi judul laporan menjadi *snake_case* huruf kecil (`replaceAll("\\s+", "_")`), dan menggunakan blok *try-with-resources* (`FileWriter`) untuk menjamin *stream* file tertutup dengan aman setelah penulisan selesai.

---

### 4.3. `src/autoreport/exporter/CsvReportExporter.java`
*Concrete subclass* yang mengimplementasikan pemformatan berbasis nilai terpisah koma (*Comma-Separated Values*).

```java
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
```
* **Penjelasan:** Melakukan iterasi pada setiap elemen array `String[]` di dalam `rawData` (termasuk baris indeks `0` sebagai *header* CSV), menggabungkan setiap sel dengan pembatas koma menggunakan `String.join(",", row)`, dan menutup setiap baris dengan karakter *newline* (`\n`).

---

### 4.4. `src/autoreport/exporter/JsonReportExporter.java`
*Concrete subclass* yang mengonversi data tabular menjadi array objek JSON tanpa memerlukan pustaka eksternal (seperti Jackson atau Gson).

```java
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
```
* **Penjelasan:**
  * **Ekstraksi Key (`headers = rawData.get(0)`):** Mengambil baris pertama sebagai nama properti (*key*) pada setiap objek JSON.
  * **Iterasi Baris Data (`r = 1` hingga `size - 1`):** Membentuk objek JSON `{ ... }` untuk setiap record mahasiswa.
  * **Sanitasi Karakter (`replace("\"", "\\\"")`):** Melakukan *escaping* terhadap tanda kutip ganda di dalam nilai data agar sintaks JSON yang dihasilkan tetap valid dan tidak rusak.
  * **Manajemen Koma Otomatis:** Memeriksa kondisi indeks (`c < headers.length - 1` dan `r < rawData.size() - 1`) untuk memastikan tidak ada *trailing comma* yang melanggar standar spesifikasi JSON.

---

### 4.5. `src/autoreport/exporter/TxtReportExporter.java`
*Concrete subclass* yang menyusun laporan dalam bentuk tabel ASCII yang rapi dengan perhitungan lebar kolom dinamis.

```java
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
```
* **Blok Kalkulasi Lebar Kolom & Garis Pembatas:** Melakukan pemindaian awal (*first pass*) terhadap seluruh baris (termasuk *header*) untuk mencari panjang string terpanjang pada tiap kolom (`colWidths[i]`). Lebar total tabel dihitung dari jumlah seluruh lebar maksimum kolom ditambah 3 karakter pemisah (`" | "`) antar-kolom untuk membuat garis atas/bawah (`=`) dan pemisah *header* (`-`).

```java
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

    if (r == 0) {
        sb.append(headerLine).append("\n");
    }
}
```
* **Blok Pemformatan Rata Kiri (*Left-Padding*):** Menggunakan `String.format("%-" + colWidths[c] + "s", cell)` untuk menyisipkan spasi otomatis di sebelah kanan teks sehingga seluruh kolom sejajar secara vertikal. Setelah baris indeks `0` (*header*), garis pemisah `headerLine` disisipkan.

---

### 4.6. `src/autoreport/DatabaseSource.java`
Kelas lapisan akses data (*Data Access Layer*) yang bertanggung jawab atas koneksi SQLite, inisialisasi skema tabel, dan pengambilan dataset.

#### A. Blok Konstruktor & Pemuatan Driver JDBC
```java
public DatabaseSource(String dbFilePath) {
    this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
    try {
        Class.forName("org.sqlite.JDBC");
    } catch (ClassNotFoundException e) {
        System.err.println("[DRIVER ERROR] File lib/sqlite-jdbc.jar tidak terbaca: " + e.getMessage());
    }
    initDatabaseIfEmpty();
}
```
* **Penjelasan:** Membangun string koneksi JDBC SQLite, memuat kelas driver `org.sqlite.JDBC` ke dalam memori JVM, dan langsung memanggil `initDatabaseIfEmpty()` untuk menjamin kesiapan database sebelum digunakan.

#### B. Blok Auto-Seeding Database (`initDatabaseIfEmpty`)
```java
File dataDir = new File("data");
if (!dataDir.exists()) {
    dataDir.mkdirs();
}
// ... eksekusi CREATE TABLE IF NOT EXISTS rekap_nilai_mahasiswa ...
ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM rekap_nilai_mahasiswa");
if (rs.next() && rs.getInt(1) == 0) {
    stmt.executeUpdate("INSERT INTO rekap_nilai_mahasiswa VALUES ('3126640024', 'Rasyid Ridho', 'Pemodelan Perangkat Lunak', 90, 94, 92, 'A')");
    // ... 4 data mahasiswa lainnya ...
}
```
* **Penjelasan:** Membuat sistem bersifat *self-contained* (mandiri). Jika folder `data/` atau tabel `rekap_nilai_mahasiswa` belum ada, sistem akan membuatnya. Jika tabel masih kosong (`COUNT(*) == 0`), sistem menyuntikkan 5 baris data sampel mahasiswa mata kuliah *Pemodelan Perangkat Lunak*.

#### C. Blok Ekstraksi Data Dinamis (`loadData`)
```java
ResultSetMetaData metaData = rs.getMetaData();
int columnCount = metaData.getColumnCount();
String[] headers = new String[columnCount];

for (int i = 1; i <= columnCount; i++) {
    headers[i - 1] = metaData.getColumnName(i);
}
rawData.add(headers);

while (rs.next()) {
    String[] row = new String[columnCount];
    for (int i = 1; i <= columnCount; i++) {
        row[i - 1] = rs.getString(i);
    }
    rawData.add(row);
}
```
* **Penjelasan:** Memanfaatkan `ResultSetMetaData` untuk membaca nama kolom tabel database secara dinamis dan menyimpannya pada indeks `0` dari `List<String[]>`. Seluruh baris hasil kueri `SELECT *` kemudian dikonversi menjadi array string dan ditambahkan ke dalam daftar. Pendekatan ini membuat lapisan *exporter* tidak bergantung pada struktur kolom yang di-*hardcode*.

---

### 4.7. `src/autoreport/TestExporterMandiri.java`
Kelas utama penggerak (*test runner*) yang mendemonstrasikan integrasi antara sumber data, seluruh variasi *exporter*, dan mekanisme notifikasi *observer*.

```java
// Observer tiruan (dummy) untuk memverifikasi pemicu notifikasi
ExportObserver dummyObserver = (judul, format, sukses, pesan) -> {
    String status = sukses ? "BERHASIL" : "GAGAL";
    System.out.println("[DUMMY NOTIF - " + status + "] " + judul + " (" + format + ") -> " + pesan);
};
```
* **Blok Implementasi Observer:** Menggunakan ekspresi *Lambda* untuk mengimplementasikan `ExportObserver`, yang mencetak log status `BERHASIL` atau `GAGAL` ke konsol setiap kali proses ekspor selesai.

```java
// --- UJI 1: Ekspor ke format CSV ---
ReportExporter csvExporter = new CsvReportExporter();
csvExporter.addObserver(dummyObserver);
csvExporter.exportReport("Rekap Nilai CSV", dataMahasiswa);

// --- UJI 2: Ekspor ke format TXT ---
// --- UJI 3: Ekspor ke format JSON ---

// --- UJI 4: Simulasi Gagal (Data Kosong) ---
List<String[]> dataKosong = new ArrayList<>();
jsonExporter.exportReport("Laporan Kosong", dataKosong);
```
* **Blok Skenario Pengujian Polimorfik:**
  * Menggunakan tipe referensi abstrak `ReportExporter` untuk menampung instansiasi `CsvReportExporter`, `TxtReportExporter`, dan `JsonReportExporter` (demonstrasi **Polimorfisme**).
  * **Uji 1–3:** Mengekspor dataset valid dari SQLite ke dalam file `output/rekap_nilai_csv.csv`, `output/rekap_nilai_txt.txt`, dan `output/rekap_nilai_json.json`.
  * **Uji 4 (Negative Test Case):** Mengirimkan `dataKosong` untuk menguji ketahanan metode `validateData()` dan memastikan *observer* menerima notifikasi kegagalan (`[DUMMY NOTIF - GAGAL]`).

---

### 4.8. `run.bat` (Skrip Otomatisasi Eksekusi)
```bat
@echo off

javac src/autoreport/observer/*.java src/autoreport/exporter/*.java src/autoreport/scheduler/*.java src/autoreport/*.java

if %errorlevel% equ 0 (
    java -cp "src;lib/*" autoreport.TestExporterMandiri
)
```
* **Penjelasan:**
  * `javac ...`: Mengompilasi seluruh kode sumber secara berurutan mulai dari paket dependensi (`observer`, `exporter`, `scheduler`) hingga paket utama `autoreport`.
  * `if %errorlevel% equ 0`: Memeriksa apakah proses kompilasi sukses tanpa galat (kode keluar `0`).
  * `java -cp "src;lib/*" autoreport.TestExporterMandiri`: Menjalankan program utama dengan menyertakan direktori `src` serta seluruh berkas `.jar` di dalam folder `lib/` (khususnya `sqlite-jdbc.jar` dan `slf4j`) ke dalam *classpath* JVM.

---

## 5. Evaluasi Keunggulan Arsitektur (*Design Pattern Benefits*)

| Aspek Kualitas | Implementasi pada Proyek | Manfaat Teknis |
| :--- | :--- | :--- |
| **Open/Closed Principle (OCP)** | Penambahan format baru (misal: `XmlReportExporter` atau `HtmlReportExporter`) | Cukup membuat *subclass* baru turunan `ReportExporter` dan mengimplementasikan `formatData()` serta `getFileExtension()` tanpa menyentuh kode validasi, penyimpanan file, maupun sistem notifikasi. |
| **Don't Repeat Yourself (DRY)** | Sentralisasi logika I/O dan validasi di `ReportExporter` | Menghilangkan duplikasi kode pembacaan/penulisan file (`FileWriter`) dan penanganan *exception* di setiap kelas format. |
| **Loose Coupling** | Pemisahan `ReportExporter` dengan `ExportObserver` | Logika pembuatan laporan tidak perlu mengetahui apakah notifikasi dikirim ke konsol, antarmuka GUI, log file, atau API eksternal (misal: Email/Telegram). |