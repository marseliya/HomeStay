# HomeStay

HomeStay adalah aplikasi web untuk booking hotel, terinspirasi dari berbagai aplikasi booking yang ada. Tujuan proyek ini adalah memudahkan pengguna untuk mencari dan memesan hotel tanpa harus membuka banyak aplikasi atau website. Semua hotel dapat diakses di satu tempat dengan fitur **search**, **filter**, dan **booking langsung** melalui aplikasi.

---

## Fitur

### Untuk User
- Melihat daftar hotel lengkap
- Mencari hotel berdasarkan nama atau filter
- Melihat detail hotel
- Melakukan pemesanan langsung melalui aplikasi
- Autentikasi JWT untuk keamanan
- Role-based access (USER/ADMIN)

### Untuk Admin
- CRUD data hotel
- Upload gambar hotel
- Mengelola user (CRUD)
- Melihat laporan pemesanan
- Autentikasi & otorisasi JWT
- Pagination dan filtering daftar hotel
- Frontend HTML + JS untuk manajemen hotel

---

## Teknologi
- **Backend:** Java 17, Spring Boot, Spring Security, JWT
- **Frontend:** HTML, CSS, JS
- **Database:** MySQL
- **Build & Dependency Management:** Maven

---

## Struktur Keamanan
- Autentikasi JWT untuk semua request API yang membutuhkan login
- Role-based access:  
  - **ADMIN:** dapat mengelola hotel, user, dan laporan  
  - **USER:** dapat membuat pemesanan dan melihat data diri sendiri
- Konfigurasi CORS telah diatur untuk mendukung frontend lokal dan Swagger UI
- Password di-hash menggunakan `BCryptPasswordEncoder`
- Endpoints tertentu hanya bisa diakses oleh role tertentu (USER/ADMIN)

---

## Persiapan & Cara Menjalankan Proyek

### 1. Clone Repository
```bash
git clone <URL_REPO>
cd HomeStay
````

### 2. Setup Database

* Jalankan MySQL
* Buat database baru, misalnya: `hotelbooking`
* Sesuaikan konfigurasi di `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotelbooking
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Import Proyek ke IDE

* Gunakan IntelliJ IDEA atau Eclipse
* Import sebagai Maven project

### 4. Jalankan Backend

* Jalankan file `HotelBookingApplication.java`
* Backend akan berjalan di `http://localhost:8080`

### 5. Jalankan Frontend

* Buka file HTML di browser

  * User: `home.html` atau `regis.html`
  * Admin: `regis.html`

---

## Contoh Endpoint

### Hotel

* `GET /api/hotel/findAll?page=0&size=10` – daftar semua hotel
* `GET /api/hotel/findById/{id}` – detail hotel
* `POST /api/hotel/create` – buat hotel baru (ADMIN)
* `PUT /api/hotel/update/{id}` – update hotel (ADMIN)
* `DELETE /api/hotel/delete/{id}` – hapus hotel (ADMIN)

### User

* `GET /api/user/me` – lihat data diri (USER/ADMIN)
* `GET /api/admin/users/findAll` – lihat semua user (ADMIN)

### Pemesanan

* `POST /api/pemesanan/create` – buat pemesanan (USER)
* `POST /api/pemesanan/{id}/pay` – bayar pemesanan (USER)
* `DELETE /api/pemesanan/cancel/{id}` – batalkan pemesanan (USER)

### Laporan

* `GET /api/laporan` – lihat laporan pemesanan (ADMIN)
* `GET /api/laporan/download` – download laporan (ADMIN)

---

## Catatan Tambahan

* Semua API yang memerlukan autentikasi menggunakan JWT di header `Authorization: Bearer <token>`
* Pastikan file upload gambar hotel dikirim sebagai `multipart/form-data`
* Pagination dan filtering mendukung query parameter `page` dan `size`
* Frontend menggunakan HTML + JS sederhana, berkomunikasi dengan backend melalui Fetch API

