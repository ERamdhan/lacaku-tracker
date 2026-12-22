# LacakKu — Personal Offline Media Tracker (Android)

Aplikasi Android **100% offline** untuk melacak film, series, anime, buku, manga, manhwa, manhua, dan komik yang sedang, akan, atau sudah pernah kamu tonton/baca.

## Fitur Lengkap
- **Multi-Kategori Fleksibel**: Film, Series, Anime, Buku, Manga, Manhwa, Manhua, Komik, dan Lainnya (satuan progres otomatis: Season+Episode, Halaman, Chapter, atau Menit).
- **Database Offline (Room / SQLite v2)**: Semua data tersimpan lokal di HP tanpa internet atau akun.
- **Cover / Gambar dari Galeri**: Tambahkan gambar poster/cover opsional per judul (disimpan di memori internal aplikasi agar tetap tampil offline).
- **Deteksi Judul Mirip (Anti-Duplikat)**: Peringatan otomatis saat mengetik judul utama atau judul alternatif yang mirip dengan item yang sudah ada.
- **Tag / Genre & Filter**: Tambahkan tag kustom atau pilih dari saran cepat, lalu filter langsung dari Beranda.
- **Riwayat Update (History Log)**: Mencatat tanggal, jam, aksi, dan perubahan progres setiap kali kamu menambah/mengedit progres.
- **Update Cepat (`+1`)**: Naikkan episode/chapter/halaman langsung dari Beranda dalam sekali ketuk.
- **Statistik Bulanan**: Grafik aktivitas 6 bulan terakhir (jumlah update & judul selesai) serta ringkasan per kategori dan rata-rata rating.
- **Pengaturan Tema**: Pilih **Ikuti Sistem**, **Terang**, atau **Gelap**.
- **Backup & Restore JSON v2**: Export & import seluruh data termasuk riwayat update (mendukung mode *Gabungkan* atau *Ganti Semua*).

## Build APK Tanpa Android Studio (Gratis via GitHub Actions)
1. Buat repository baru di **GitHub** (boleh Public atau Private).
2. Upload seluruh isi folder `APLIKASI TRACKER` ini ke branch `main` (pastikan folder `.github/workflows/build-apk.yml` ikut ter-upload).
3. Buka tab **Actions** di repository GitHub kamu.
4. Tunggu workflow **Build Android APK** selesai (±3–5 menit).
5. Klik run yang selesai, lalu download **`LacakKu-debug-apk`** di bagian **Artifacts** dan install file `app-debug.apk` di HP Android kamu.
