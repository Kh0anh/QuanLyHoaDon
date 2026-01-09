PRAGMA foreign_keys = ON;

-- 1. BẢNG KHÁCH HÀNG
CREATE TABLE KhachHang (
    MaKhachHang INTEGER PRIMARY KEY AUTOINCREMENT,
    HoTen TEXT NOT NULL CHECK(length(HoTen) >= 2 AND length(HoTen) <= 50),
    SoDienThoai TEXT NOT NULL UNIQUE CHECK(length(SoDienThoai) = 10),
    Email TEXT,
    DiaChi TEXT CHECK(length(DiaChi) <= 255),
    GhiChu TEXT CHECK(length(GhiChu) <= 255),
    NgayTao TEXT DEFAULT CURRENT_TIMESTAMP,
    TrangThai INTEGER DEFAULT 1 NOT NULL -- 1: Hoạt động, 0: Ngưng hoạt động
);

-- 2. BẢNG SẢN PHẨM
CREATE TABLE SanPham (
    MaSanPham INTEGER PRIMARY KEY AUTOINCREMENT,
    TenSanPham TEXT NOT NULL CHECK(length(TenSanPham) >= 2 AND length(TenSanPham) <= 100),
    DonGia REAL NOT NULL CHECK(DonGia >= 0),
    DonVi TEXT CHECK(length(DonVi) <= 20),
    SoLuongTonKho INTEGER DEFAULT 0 CHECK(SoLuongTonKho >= 0),
    HinhAnh TEXT,
    MoTa TEXT CHECK(length(MoTa) <= 255),
    TrangThai INTEGER DEFAULT 1 NOT NULL, -- 1: Hoạt động, 0: Ngưng bán
    NgayTao TEXT DEFAULT CURRENT_TIMESTAMP
);

-- 3. BẢNG HÓA ĐƠN
CREATE TABLE HoaDon (
    MaHoaDon INTEGER PRIMARY KEY AUTOINCREMENT,
    NgayLap TEXT DEFAULT CURRENT_TIMESTAMP NOT NULL,
    MaKhachHang INTEGER,
    GhiChu TEXT CHECK(length(GhiChu) <= 255),
    TongTien REAL DEFAULT 0,
    FOREIGN KEY (MaKhachHang) REFERENCES KhachHang(MaKhachHang)
        ON DELETE SET NULL 
        ON UPDATE CASCADE
);

-- 4. BẢNG CHI TIẾT HÓA ĐƠN
CREATE TABLE ChiTietHoaDon (
    MaHoaDon INTEGER,
    MaSanPham INTEGER,
    SoLuong INTEGER NOT NULL CHECK(SoLuong > 0),
    DonGia REAL NOT NULL CHECK(DonGia >= 0),
    ThanhTien REAL,
    PRIMARY KEY (MaHoaDon, MaSanPham),
    FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon)
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    FOREIGN KEY (MaSanPham) REFERENCES SanPham(MaSanPham)
        ON DELETE RESTRICT -- Không cho xóa SP nếu đã có trong hóa đơn
        ON UPDATE CASCADE
);