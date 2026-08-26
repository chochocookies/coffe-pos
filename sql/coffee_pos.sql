-- =====================================================
-- CoffeePOS - Cafe Management System
-- Database: coffee_pos
-- Version: 1.0
-- =====================================================

DROP DATABASE IF EXISTS coffee_pos;
CREATE DATABASE coffee_pos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE coffee_pos;

-- =====================================================
-- TABLE: users
-- =====================================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('Admin', 'Kasir', 'Manager') NOT NULL DEFAULT 'Kasir',
    no_hp VARCHAR(20),
    alamat TEXT,
    foto_profil VARCHAR(255),
    remember_token VARCHAR(255),
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: pegawai
-- =====================================================
CREATE TABLE pegawai (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    jabatan VARCHAR(50) NOT NULL,
    no_hp VARCHAR(20),
    alamat TEXT,
    gaji DECIMAL(12,2) DEFAULT 0,
    tanggal_masuk DATE,
    foto VARCHAR(255),
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: kategori
-- =====================================================
CREATE TABLE kategori (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE,
    deskripsi TEXT,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: produk
-- =====================================================
CREATE TABLE produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_produk VARCHAR(20) NOT NULL UNIQUE,
    nama_produk VARCHAR(100) NOT NULL,
    kategori_id INT NOT NULL,
    harga DECIMAL(12,2) NOT NULL DEFAULT 0,
    stok INT DEFAULT 0,
    satuan VARCHAR(20) DEFAULT 'pcs',
    gambar VARCHAR(255),
    deskripsi TEXT,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: meja
-- =====================================================
CREATE TABLE meja (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nomor_meja VARCHAR(10) NOT NULL UNIQUE,
    kapasitas INT DEFAULT 4,
    status ENUM('Tersedia', 'Terisi', 'Reserved', 'Maintenance') DEFAULT 'Tersedia',
    lokasi VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: customer
-- =====================================================
CREATE TABLE customer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_customer VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20),
    alamat TEXT,
    email VARCHAR(100),
    member_sejak DATE,
    poin INT DEFAULT 0,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: orders
-- =====================================================
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_order VARCHAR(30) NOT NULL UNIQUE,
    tanggal_order DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id INT NOT NULL,
    customer_id INT,
    meja_id INT,
    tipe_order ENUM('Dine In', 'Take Away', 'Delivery') DEFAULT 'Dine In',
    status_order ENUM('Pending', 'Proses', 'Selesai', 'Batal') DEFAULT 'Pending',
    total_item INT DEFAULT 0,
    subtotal DECIMAL(12,2) DEFAULT 0,
    diskon DECIMAL(12,2) DEFAULT 0,
    pajak DECIMAL(12,2) DEFAULT 0,
    total DECIMAL(12,2) DEFAULT 0,
    catatan TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON UPDATE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON UPDATE CASCADE ON DELETE SET NULL,
    FOREIGN KEY (meja_id) REFERENCES meja(id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: order_detail
-- =====================================================
CREATE TABLE order_detail (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    produk_id INT NOT NULL,
    qty INT NOT NULL DEFAULT 1,
    harga DECIMAL(12,2) NOT NULL,
    diskon_item DECIMAL(12,2) DEFAULT 0,
    subtotal DECIMAL(12,2) NOT NULL,
    catatan VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (produk_id) REFERENCES produk(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: pembayaran
-- =====================================================
CREATE TABLE pembayaran (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    no_pembayaran VARCHAR(30) NOT NULL UNIQUE,
    tanggal_bayar DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metode_bayar ENUM('Cash', 'Debit', 'Credit Card', 'E-Wallet', 'Transfer') DEFAULT 'Cash',
    total_bayar DECIMAL(12,2) NOT NULL,
    jumlah_bayar DECIMAL(12,2) NOT NULL,
    kembalian DECIMAL(12,2) DEFAULT 0,
    status_bayar ENUM('Lunas', 'Pending', 'Gagal') DEFAULT 'Lunas',
    keterangan TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- TABLE: pengaturan (settings)
-- =====================================================
CREATE TABLE pengaturan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_cafe VARCHAR(100) NOT NULL DEFAULT 'CoffeePOS Cafe',
    alamat_cafe TEXT,
    telepon_cafe VARCHAR(20),
    logo_cafe VARCHAR(255),
    printer_name VARCHAR(100),
    tema VARCHAR(50) DEFAULT 'Modern Coffee',
    pajak_persen DECIMAL(5,2) DEFAULT 10.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- INSERT DEFAULT DATA
-- =====================================================

-- Default Admin (password: admin123 - BCrypt hashed)
INSERT INTO users (nama, username, password, role, no_hp, alamat) VALUES
('Administrator', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', '081234567890', 'Jl. Coffee No. 1');

-- Default Settings
INSERT INTO pengaturan (nama_cafe, alamat_cafe, telepon_cafe) VALUES
('CoffeePOS Cafe', 'Jl. Kopi Nusantara No. 123', '021-12345678');

-- Default Kategori
INSERT INTO kategori (nama_kategori, deskripsi) VALUES
('Coffee', 'Berbagai jenis kopi'),
('Non-Coffee', 'Minuman non-kopi'),
('Snack', 'Makanan ringan'),
('Pastry', 'Kue dan roti'),
('Main Course', 'Makanan utama');

-- Default Meja
INSERT INTO meja (nomor_meja, kapasitas, lokasi) VALUES
('M01', 2, 'Indoor'),
('M02', 2, 'Indoor'),
('M03', 4, 'Indoor'),
('M04', 4, 'Indoor'),
('M05', 6, 'Indoor'),
('M06', 2, 'Outdoor'),
('M07', 4, 'Outdoor'),
('M08', 4, 'Outdoor'),
('M09', 6, 'VIP Room'),
('M10', 8, 'VIP Room');


-- Master Data indexes and safe defaults for Tahap 6
CREATE INDEX idx_produk_kategori ON produk(kategori_id);
CREATE INDEX idx_pegawai_active ON pegawai(is_active);
CREATE INDEX idx_customer_phone ON customer(no_hp);
CREATE INDEX idx_meja_status ON meja(status);
