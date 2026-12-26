# LabaKu Frontend (Java Swing — Pure Frontend dengan HttpClient)

Lanjutan proyek **utsmodul8 (Modul 8)** yang telah dimodifikasi mengikuti **Modul 2–3, Modul 5–7, Modul 9, dan Modul 15**.

## Perubahan Utama
- Menghapus `DatabaseConnection.java`, `TransactionRepository.java`, dan dependency `mysql-connector-j`.
- Menambahkan `config/ApiConfig.java` + `api.properties` untuk URL backend terpusat.
- Mengubah `service/TransactionService.java` agar memanggil REST API menggunakan `java.net.http.HttpClient`.
- Mengekstrak logika ekspor PDF dari `MainFrame` ke `export/ReportExporter.java` (interface) dan `export/PdfReportExporter.java` (**OCP & Strategy Pattern — Modul 5 & SRS SOLID-02**).
- Mengganti `e.printStackTrace()` dengan `java.util.logging.Logger` (**SonarQube Clean Code — Modul 9**).

## Cara Menjalankan
1. Jalankan **labaku-backend** terlebih dahulu hingga aktif di `http://localhost:8080`.
2. Jalankan proyek ini di NetBeans atau lewat terminal:
   ```bash
   mvn compile exec:java
   ```
