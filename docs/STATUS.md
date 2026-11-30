# Status implementasi

Pemeriksaan terakhir 30 November 2026.

## Tersedia

- Registrasi dan login dua peran, password PBKDF2, akun demo opsional.
- Mahasiswa memakai NIM 10 digit serta alamat seperti `nama@student.kampus.ac.id`. Dosen memakai domain dasar seperti `nama@kampus.ac.id`, dengan pasangan email dan ID dalam daftar dosen lokal. Akun lama dapat memperbarui alamat melalui formulir identitas dengan mempertahankan ID akun.
- Kelas/guild, kode undangan, keanggotaan dan pembatasan akses.
- Unggah PDF/DOCX, ekstraksi PDFBox/POI, penulisan dan perbaikan materi manual.
- AI lokal Ollama dengan model `qwen2.5:3b` untuk draf kartu/quest/rubrik serta rekomendasi nilai. Runtime dan model sudah dipasang pada komputer pengembangan. Respons memakai JSON Schema, tervalidasi sebelum penyimpanan. Server dimulai otomatis ketika diperlukan, dengan tombol Periksa AI pada aplikasi.
- Integrasi Tesseract untuk gambar dan PDF tanpa teks; jalur manual ketika gagal.
- Kartu micro-learning dengan NPC, editor quest/rubrik, draf dan publikasi dosen.
- Tenggat, validasi format/ukuran, salinan lampiran, versi submission dan revisi.
- Prioritas otomatis berdasarkan tenggat, filter progres, serta status pengerjaan per mahasiswa dan quest.
- Verification Center: pratinjau statis, berkas asli, riwayat rekomendasi, nilai dan catatan dosen.
- PDF asli dibaca langsung melalui viewer internal dengan halaman, zoom, dan ekspor salinan byte asli; tidak perlu membuka browser eksternal.
- Transaksi approval + reward sekali per quest, level/tier, tiga arketipe avatar pixel, badge, leaderboard per kelas.
- Task latar belakang, notifikasi progres, refresh 15 detik, database H2 lokal dan konfigurasi MySQL.
- Source Maven, SQL, sketsa, diagram, panduan demo, dan screenshot hasil render pengujian JavaFX.

## Bukti pengujian

Perintah lengkap di PowerShell: `.\mvnw.cmd -q '-Dretroquest.guiTest=true' '-Dretroquest.aiTest=true' '-Dretroquest.screenshotDir=target/gui-screenshots' test package`. Tes AI nyata memerlukan model lokal yang sudah disiapkan.

| Kelompok | Jumlah kasus |
|---|---:|
| Aturan bisnis, akses, autentikasi, JDBC, revisi, rollback, konkurensi | 30 |
| Batas EXP / level / tier | 12 |
| Ekstraksi PDF/DOCX, pembacaan kode statis, validasi rekomendasi | 4 |
| PDF viewer: render, halaman, karakter path, berkas hilang/rusak, batas ukuran halaman | 5 |
| Integrasi antarmuka JavaFX (dua peran, halaman dan dialog) | 1 |
| Protokol Ollama/API, validasi endpoint, respons terpotong, ketersediaan model | 5 |
| AI lokal nyata: PDF kuliah, draf materi dan rubrik, evaluasi Java, penyimpanan JDBC | 1 |
| **Total** | **58** |

Hasil aktual per eksekusi tersedia di `target/surefire-reports/`. Pengujian antarmuka bersifat opt-in karena memerlukan desktop. Screenshot di `docs/screenshots/` berasal dari snapshot scene JavaFX selama tes, bukan gambar mockup. Pengujian menggunakan H2 dengan skema yang sama, terpisah dari akun pengguna pada database persisten.

Build menggunakan target bytecode Java 21. Runtime Java 21 LTS Microsoft tersedia secara lokal di `.tools/jdk21/` dan dipilih skrip tanpa mengubah instalasi Java global.

## Batas verifikasi dan pengembangan

- MySQL disediakan sebagai konfigurasi dan driver; pengujian terhadap server MySQL nyata belum dilakukan pada lingkungan ini.
- AI lokal telah diuji menggunakan PDF Enkapsulasi dan `examples/BankAccount.java`. Kartu, rubrik, dan rekomendasi nilai berhasil disimpan melalui alur layanan aplikasi. Hasil uji model berada di `target/ai-local-evidence.json`. Hasil AI perlu ditinjau dosen karena model dapat menghasilkan saran yang kurang tepat. Integrasi OCR Tesseract serta penyedia API eksternal nyata memerlukan konfigurasi tersendiri.
- Masalah jendela putih pada startup telah diperbaiki dengan memasang scene ke stage. Pengujian GUI kini memanggil startup App yang sebenarnya dan memeriksa scene serta visibilitas jendela. Halaman login paket Windows telah diverifikasi melalui tangkapan jendela native, selain snapshot internal.
- Akun dosen akademik memerlukan daftar dosen lokal yang dikonfigurasi. Verifikasi kepemilikan email melalui layanan kampus belum tersedia.
- Pembaruan antarklien memakai polling, belum WebSocket. H2 lokal digunakan satu proses. Beberapa komputer memerlukan MySQL dan direktori lampiran bersama.
- Materi serta quest yang telah terbit tidak dapat diubah. Revisi mengikuti tenggat quest yang sama. Perpanjangan khusus mahasiswa belum tersedia.
- Nilai akhir dimasukkan sebagai satu skor 0–100 dengan rubrik sebagai pedoman; aplikasi belum memiliki formulir skor otomatis per kriteria.
- AI lokal menerima maksimal 36.000 karakter termasuk instruksi dan rubrik. Penyedia API kompatibel menerima maksimal 60.000 karakter dokumen. Pemecahan dokumen panjang otomatis dan retrieval belum tersedia.
- Laporan DOCX dan PDF proposal asli tidak ditimpa. Dokumentasi implementasi disediakan sebagai Markdown untuk bahan laporan akhir tim.
- Paket app-image Windows belum berupa installer MSI bertanda tangan. Source dan JAR tetap dapat dibangun ulang melalui Maven.

Rincian kebutuhan operasional dan langkah menjalankan ada di README. Daftar ini membedakan fitur yang telah dibuat dari layanan eksternal atau proses deployment yang masih memerlukan konfigurasi tim.
