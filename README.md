# RetroQuest

Aplikasi desktop gamifikasi pembelajaran dan pengelolaan tugas praktikum PBO. Dibangun dari proposal RetroQuest dalam folder ini, dengan Java 21, JavaFX 21, Maven, JDBC, dan arsitektur MVC + Service + DAO.

## Jalankan di Windows

Jika paket Windows sudah tersedia, buka **`dist/RetroQuest/RetroQuest.exe`**. Runtime Java sudah disertakan, sehingga tidak memerlukan instalasi Java atau Maven. Mode paket menyimpan data default di `%LOCALAPPDATA%/RetroQuest/data`. `config.properties` opsional diletakkan di sebelah executable.

1. Gunakan **JDK 21**. Jika sudah tersedia di `.tools/jdk21/`, skrip memilihnya secara otomatis. Tidak perlu mengubah Java global komputer.
2. Klik dua kali **`run.cmd`**. Maven dan dependency diunduh pada pemakaian pertama, sehingga perlu internet.
3. Klik **Demo mahasiswa** atau **Demo dosen** untuk mencoba data contoh. Anda juga dapat mendaftarkan akun sendiri.

Data lokal disimpan permanen di `data/`. Tutup aplikasi sebelum menyalin folder ini untuk cadangan. Maven tidak perlu dipasang secara global.

```powershell
.\mvnw.cmd test          # Pengujian aturan bisnis dan integrasi JDBC
.\mvnw.cmd package       # JAR beserta library di target/lib
java -jar target/retroquest-1.0.0.jar
.\scripts\package-windows.ps1 # Buat ulang paket Windows dengan runtime Java
```

JAR harus disertai direktori `lib/` di sebelahnya. JavaFX memerlukan lingkungan desktop. Hasil build Windows membawa library JavaFX Windows; build ulang di OS lain untuk library OS tersebut.

## Validasi akun akademik

- **Mahasiswa** memakai NIM unik 10 digit dan alamat pada subdomain `student`, seperti `nama@student.kampus.ac.id`.
- **Dosen** memakai alamat langsung pada domain kampus, seperti `nama@kampus.ac.id`, dan ID yang cocok dengan daftar dosen. Isi `auth.lecturers=nama@kampus.ac.id=1234567890` pada `config.properties`. Pisahkan beberapa pasangan email dan ID dengan koma.
- Untuk mengunci domain kedua peran, isi `auth.email.domain=kampus.ac.id` dengan domain dasar kampus. Aplikasi memeriksa domain dasar untuk dosen dan menambahkan awalan `student.` untuk mahasiswa.
- **Akun lama** dengan format email sebelumnya dapat masuk memakai email dan kata sandi lama, lalu mengisi formulir **Lengkapi identitas akun** dengan alamat baru serta NIM atau ID dosen yang sama. Data kelas, tugas, dan EXP terhubung ke akun tersebut. Untuk dosen, perbarui alamat pada `auth.lecturers` sebelum memindahkan akun.

Validasi ini memakai daftar dosen lokal dan pemeriksaan format serta keunikan NIM. Verifikasi kepemilikan email melalui OTP atau layanan kampus belum terhubung.

## Alur dosen

1. Daftar sebagai **Dosen / Game Master**, masuk, lalu **Buat kelas**.
2. Bagikan kode guild kepada mahasiswa.
3. **Materi → Unggah / tulis materi**: pilih PDF/DOCX, periksa teks, lalu klik **Susun draf dengan AI** untuk membuat kartu belajar, instruksi quest, dan rubrik. Tinjau hasilnya sebelum menyimpan atau menerbitkan.
4. **Quest Board → Buat quest** atau **Tinjau draf**: lengkapi instruksi, tenggat, format berkas, EXP, dan rubrik dengan total bobot 100%.
5. Centang pernyataan tinjauan untuk menerbitkan. Tanpa centang, quest tetap DRAFT dan tidak terlihat mahasiswa.
6. **Verification Center**: baca berkas asli, pratinjau teks, rubrik, dan rekomendasi AI bila tersedia. Minta revisi dengan catatan atau tetapkan nilai 0–100 dan setujui.

Tombol **Buka berkas asli** untuk PDF menampilkan dokumen langsung dalam pembaca RetroQuest, dengan navigasi halaman, zoom, dan **Simpan salinan PDF**. Berkas sumber tidak diubah. Pembaca PDF tidak bergantung pada asosiasi browser Windows.

## Alur mahasiswa

1. Daftar sebagai **Mahasiswa / Player**, gabung menggunakan kode kelas, dan pilih arketipe.
2. Pelajari kartu NPC di **Materi**, lalu buka quest dan rubriknya.
3. Di **Quest Board**, lihat label prioritas dan pilih **Belum dimulai**, **Sedang dikerjakan**, atau **Selesai**, lalu klik **Simpan status**. Tugas aktif yang belum selesai muncul dari tenggat terdekat, disusul tugas lewat tenggat dan tugas selesai. Tugas dalam 48 jam berlabel **Mendesak** dan tugas setelah 48 jam hingga 7 hari berlabel **Tinggi**. Status ini dicatat per mahasiswa dan quest.
4. Unggah tugas sesuai format dan sebelum tenggat. Batas ukuran 20 MB.
5. Pantau **Riwayat Tugas**. EXP diberikan setelah persetujuan dosen. Rekomendasi AI dapat diminta secara opsional.
6. Jika dosen meminta revisi, unggah lagi sebagai versi baru. Versi lama tetap tersimpan.
7. Lihat **Profil** dan **Leaderboard**. Level = `1 + EXP / 100` (pembagian bulat), dengan tier 1 untuk level 1–3, tier 2 untuk 4–7, tier 3 untuk 8–10, dan tier 4 mulai level 11.

## Akun demonstrasi

| Peran | Email | Password |
|---|---|---|
| Dosen | `dosen@retroquest.demo` | `RetroQuest123!` |
| Mahasiswa | `mahasiswa@retroquest.demo` | `RetroQuest123!` |
| Anggota pembanding | `rifqi@retroquest.demo` | `RetroQuest123!` |

Akun dibuat hanya ketika tombol demo dipilih. Data mencakup dua quest terbit, satu draf, satu contoh tugas menunggu tinjauan, dan satu contoh tugas yang telah disetujui. Akun mahasiswa utama mulai dari 0 EXP. Gunakan akun pribadi untuk data sebenarnya.

## MySQL, AI, dan OCR

AI lokal memakai Ollama dengan model `qwen2.5:3b`. Untuk penyiapan di komputer lain, jalankan `powershell -ExecutionPolicy Bypass -File scripts/setup-ai.ps1` satu kali. Skrip memasang runtime jika diperlukan, mengunduh model, dan menulis pengaturan AI pada source serta paket Windows yang tersedia. Unduhan runtime dan model memerlukan beberapa GB ruang penyimpanan. Setelah model tersedia, pemrosesan lokal dapat digunakan tanpa API key.

Setelah masuk ke RetroQuest, klik **Periksa AI** untuk memeriksa server dan ketersediaan model. Server lokal otomatis dimulai ketika diperlukan. Dosen dapat menyusun draf lewat **Materi → Unggah / tulis materi → Susun draf dengan AI**. Pada **Verification Center**, buka pengumpulan yang menunggu tinjauan lalu klik **Minta rekomendasi AI (opsional)**. Hasil berisi usulan skor dan catatan. Dosen menetapkan nilai akhir.

Salin `config.example.properties` menjadi `config.properties`, kemudian sesuaikan. Rahasia konfigurasi dikecualikan dari Git. Semua properti dapat diatur melalui environment dengan awalan `RETROQUEST_`, misalnya `RETROQUEST_AI_KEY`, `RETROQUEST_DB_URL`, dan `RETROQUEST_OCR_COMMAND`.

- **Database default:** H2 persisten, tersedia langsung untuk demonstrasi. **MySQL:** buat database kosong terlebih dahulu; skema dibuat otomatis pada startup. Contoh JDBC dan akun ada di konfigurasi.
- **AI lokal:** `ai.provider=ollama`, `ai.endpoint=http://127.0.0.1:11434/api/chat`, `ai.model=qwen2.5:3b`. Permintaan memakai API native Ollama dengan JSON Schema. Maksimal 36.000 karakter termasuk instruksi dan rubrik, dengan waktu tunggu hingga lima menit. Teks diproses pada server lokal setelah pengguna menyetujui dialog. Log server yang dimulai aplikasi tersimpan di `data/ai/ollama.log`.
- **AI API:** penyedia kompatibel Chat Completions tetap didukung melalui `ai.provider=openai`, endpoint lengkap, model, dan API key penyedia. Permintaan memakai `response_format: json_object`. Konfigurasi lama dengan endpoint yang terisi tetap dikenali sebagai API ketika `ai.provider` belum ditentukan.
- **OCR:** pasang Tesseract secara terpisah, lalu isi path executable dan bahasa yang terpasang. PDF tanpa teks dirender per halaman untuk OCR. Gambar PNG/JPG/JPEG juga didukung. Maksimal 40 halaman untuk PDF OCR, timeout 60 detik per halaman.
- **Berkas tugas:** PDF, DOCX, Java, TXT, PNG, JPG, JPEG sesuai format quest. Kode Java dibaca sebagai teks; tidak dikompilasi atau dijalankan oleh aplikasi.
- **Jika layanan gagal:** pesan kegagalan evaluasi disimpan; tugas tetap dapat diperiksa dan dinilai manual.

Untuk beberapa komputer, gunakan MySQL yang sama dan direktori `data.directory` yang dapat diakses semua klien melalui path bersama yang konsisten. Database menyimpan path lampiran, sehingga koneksi MySQL saja belum cukup untuk berbagi berkas. H2 lokal untuk satu proses aplikasi; berpindah peran dapat dilakukan dengan Keluar lalu masuk akun lain.

## Isi proyek

| Lokasi | Isi |
|---|---|
| `src/main/java/id/ac/pens/retroquest/model` | User abstrak, Lecturer, Student, Progress, Rubric |
| `.../dao` | Database, transaksi JDBC, prepared-statement DAO |
| `.../service` | Autentikasi, quest, EXP, dokumen, OCR, AI, dan data demo |
| `.../ui` | Controller JavaFX dan factory avatar pixel |
| `src/main/resources/ui` | Shell FXML dan tema CSS |
| `src/main/resources/db/schema.sql` | Skema database, termasuk tabel identitas akun dan progres pengerjaan |
| `src/test/java` | Pengujian positif, negatif, konkurensi, dan rollback |
| `docs/RANCANGAN.md` | Sketsa layar, alur, ERD, dan penerapan OOP |
| `docs/DEMONSTRASI.md` | Panduan presentasi dan skenario uji manual |
| `docs/STATUS.md` | Cakupan yang selesai dan batas verifikasi |
| `docs/screenshots` | Screenshot scene JavaFX dari pengujian antarmuka |
| `examples/BankAccount.java` | Contoh berkas tugas |

## Aturan penting

Persetujuan, transaksi EXP, perubahan total EXP, dan achievement berada dalam **satu transaksi database**. Unique constraint pasangan anggota–quest dan row lock mencegah reward ganda, termasuk saat persetujuan bersamaan. Hanya versi terbaru yang dapat dinilai. Quest terbit dibekukan agar instruksi, reward, dan rubrik yang dilihat mahasiswa tetap konsisten. Mahasiswa tidak dapat membuka submission mahasiswa lain.

Password di-hash dengan PBKDF2-HMAC-SHA256, salt acak, dan 210.000 iterasi. Aplikasi membuat tabel identitas akun dan progres pengerjaan saat startup pada database yang sudah ada.

## Rujukan implementasi

Integrasi Maven/JavaFX mengikuti [dokumentasi resmi OpenJFX](https://openjfx.io/openjfx-docs/maven). Pembacaan PDF menggunakan API `Loader` sesuai [panduan PDFBox 3](https://pdfbox.apache.org/3.0/migration.html). Proposal PDF di folder utama menjadi acuan kebutuhan; dokumen sumber tidak diubah.

Integrasi AI lokal mengikuti [API Ollama](https://docs.ollama.com/api/chat) dan [panduan Windows Ollama](https://docs.ollama.com/windows).
