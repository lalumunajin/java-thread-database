<div align="center">

# 🔵🔴 Thread-Database 🔴🔵
### Database Pemain FC Barcelona

**Visca el Barça! Visca Catalunya!** ⚽

![Java](https://img.shields.io/badge/Java-Swing-A50044?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-JDBC-004D98?style=for-the-badge&logo=mysql&logoColor=white)
![CRUD](https://img.shields.io/badge/CRUD-Complete-EDBB00?style=for-the-badge)
![Thread](https://img.shields.io/badge/Multithreading-invokeLater-A50044?style=for-the-badge)

*Més que un club* 💙❤️

</div>

---

## 🏟️ Tentang Aplikasi

Aplikasi desktop **Java Swing + MySQL** untuk mengelola **skuad FC Barcelona**:
mendaftarkan pemain baru, mengubah posisi, hingga melepas pemain dari daftar.
Dibuat sebagai latihan materi **Thread dan Database pada Java**
(3B - Java Coding Practice 2026).

---

## ⚽ Fitur

- 🔵 **CRUD lengkap**: Tambah, Lihat, Ubah, dan Hapus data pemain
- 🔴 **DAO pattern**: kode database dipisah dari GUI
- 🔵 **Transaction**: `commit` saat berhasil, `rollback` saat gagal
- 🔴 **Multithreading**: proses database di thread terpisah sehingga GUI tidak freeze
- 🔵 **Feedback ke pengguna**: tombol di-disable dan label menampilkan "Saving..." selama proses
- 🔴 **Validasi input**: nomor punggung harus angka, nama tidak boleh kosong, konfirmasi sebelum hapus

---

## 📸 Screenshot

### Saat proses menyimpan (tombol disable + label "Saving...")
![saving](Screenshots/saving.png)

### Tampilan skuad pemain
![hasil](Screenshots/hasil.png)

---

## 👕 Data Awal Skuad

Data awal dari `db_barcelona.sql`:

| No Punggung | Nama | Posisi |
|:-----------:|------|--------|
| 8  | Pedri | Gelandang |
| 10 | Lamine Yamal | Penyerang |
| 11 | Raphinha | Penyerang |
| 21 | Frenkie de Jong | Gelandang |

Posisi yang tersedia di aplikasi: **Kiper, Bek, Gelandang, Penyerang**.

---

## 🗂️ Struktur Project

```
Thread-Database/
├── src/
│   ├── AppBarcelona.java   # GUI + pengelolaan thread
│   ├── PemainDAO.java      # Akses database (connection, PreparedStatement, transaction, ResultSet)
│   └── Pemain.java         # Model data
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── Screenshots/
├── db_barcelona.sql        # Script pembuatan database
└── README.md
```

---

## 🗄️ Struktur Database

Database: `db_barcelona`, tabel `pemain`

| Kolom         | Tipe        | Keterangan   |
|---------------|-------------|--------------|
| `no_punggung` | INT         | Primary key (nomor punggung unik) |
| `nama`        | VARCHAR(50) | Not null     |
| `posisi`      | VARCHAR(20) | Not null     |

```sql
CREATE TABLE pemain (
    no_punggung INT PRIMARY KEY,
    nama        VARCHAR(50) NOT NULL,
    posisi      VARCHAR(20) NOT NULL
);
```

---

## 🚀 Cara Menjalankan

**Kebutuhan:** JDK 17 atau lebih baru, XAMPP (MySQL), VS Code dengan Extension Pack for Java.

1. **Start MySQL** di XAMPP Control Panel.
2. Buka **phpMyAdmin**, lalu import atau jalankan `db_barcelona.sql`.
3. Pastikan file `mysql-connector-j-26.10.0.jar` ada di folder `lib/`.
4. Di VS Code, buka **Java Projects > Referenced Libraries**, klik **+**, lalu pilih file `.jar` tersebut.
5. Jalankan `AppBarcelona.java`.

Koneksi default: `localhost:3306`, user `root`, tanpa password
(ubah di bagian atas `PemainDAO.java` jika berbeda).

---

## 🧠 Cara Kerja

### 1. DAO dan Transaction
Semua operasi tulis (insert, update, delete) lewat satu helper transaksi:

```java
c.setAutoCommit(false);
try {
    ps.executeUpdate();
    c.commit();       // sukses -> simpan permanen
} catch (SQLException ex) {
    c.rollback();     // gagal -> batalkan
    throw ex;
}
```

### 2. Pola Thread: DB di Thread, UI lewat invokeLater

```
Klik tombol
   -> disable tombol + label "Saving..."   (Event Dispatch Thread)
   -> proses database                      (thread terpisah)
   -> SwingUtilities.invokeLater(...)      (kembali ke Event Dispatch Thread)
   -> update tabel + aktifkan tombol
```

Swing tidak aman diakses dari thread selain Event Dispatch Thread, jadi
semua perubahan komponen GUI dilakukan di dalam `invokeLater`.

---

## 🎮 Cara Penggunaan

| Aksi | Langkah |
|------|---------|
| ➕ Tambah | Isi No, Nama, Posisi, lalu klik **Tambah** |
| ✏️ Ubah | Klik baris di tabel, ubah Nama/Posisi, lalu klik **Ubah** |
| 🗑️ Hapus | Klik baris di tabel, lalu klik **Hapus** dan konfirmasi |
| 🔄 Muat ulang | Klik **Refresh** |

---

## 👤 Identitas

| | |
|---|---|
| **Nama** | L. M. Munajin Romdhoni |
| **NIM**  | F1D02510118 |
| **Mata Kuliah** | Pemrograman Berorientasi Objek, Kelas 3B |

<div align="center">

🔵🔴 **Visca el Barça!** 🔴🔵

</div>
