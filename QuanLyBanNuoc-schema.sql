CREATE DATABASE QuanLyBanNuoc;
GO
USE QuanLyBanNuoc;
GO

-- =============================================
-- 1. DANH MUC / SAN PHAM / SIZE
-- =============================================
CREATE TABLE DanhMuc (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_danh_muc VARCHAR(20) UNIQUE NOT NULL,
    ten_danh_muc NVARCHAR(100) NOT NULL,
    trang_thai_hien_thi BIT DEFAULT 1
);

CREATE TABLE SanPham (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_san_pham VARCHAR(20) UNIQUE NOT NULL,
    id_danh_muc INT NOT NULL,
    ten_san_pham NVARCHAR(200) NOT NULL,
    gia_co_ban DECIMAL(18, 2) DEFAULT 0,
    hinh_anh VARCHAR(500),
    dang_ban BIT DEFAULT 1,
    trang_thai_hien_thi BIT DEFAULT 1,
    CONSTRAINT FK_SanPham_DanhMuc FOREIGN KEY (id_danh_muc) REFERENCES DanhMuc(id)
);

CREATE TABLE SizeSanPham (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_size VARCHAR(20) UNIQUE NOT NULL,
    id_san_pham INT NOT NULL,
    ten_size NVARCHAR(50) NOT NULL,
    gia_chenh_lech DECIMAL(18, 2) DEFAULT 0,
    trang_thai_hien_thi BIT DEFAULT 1,
    CONSTRAINT FK_SizeSanPham_SanPham FOREIGN KEY (id_san_pham) REFERENCES SanPham(id)
);

-- =============================================
-- 2. NHAN VIEN
-- =============================================
CREATE TABLE NhanVien (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_nhan_vien VARCHAR(20) UNIQUE NOT NULL,
    ten_dang_nhap VARCHAR(50) UNIQUE NOT NULL,
    mat_khau VARCHAR(255) NOT NULL,
    ho_ten NVARCHAR(100),
    vai_tro NVARCHAR(50),
    trang_thai_lam_viec BIT DEFAULT 1
);

-- =============================================
-- 3. HANG THANH VIEN / KHACH HANG
-- =============================================
CREATE TABLE HangThanhVien (
    id INT IDENTITY(1,1) PRIMARY KEY,
    ten_hang NVARCHAR(50) NOT NULL,
    tong_chi_tieu_toi_thieu DECIMAL(18,0) NOT NULL DEFAULT 0,
    he_so_giam_gia DECIMAL(5,2) NOT NULL DEFAULT 0
);

CREATE TABLE KhachHang (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_khach_hang VARCHAR(20) UNIQUE NOT NULL,
    so_dien_thoai VARCHAR(15) UNIQUE NOT NULL,
    ho_ten NVARCHAR(100),
    trang_thai BIT NOT NULL DEFAULT 1,
    diem_tich_luy INT NOT NULL CONSTRAINT DF_KhachHang_DiemTichLuy DEFAULT 0,
    tong_chi_tieu DECIMAL(18,0) NOT NULL CONSTRAINT DF_KhachHang_TongChiTieu DEFAULT 0,
    id_hang_thanh_vien INT NOT NULL,
    CONSTRAINT FK_KhachHang_HangThanhVien FOREIGN KEY (id_hang_thanh_vien) REFERENCES HangThanhVien(id)
);

-- =============================================
-- 4. KHUYEN MAI (CHI AP DUNG TREN TOAN HOA DON)
-- =============================================
CREATE TABLE KhuyenMai (
    id INT IDENTITY(1,1) PRIMARY KEY,
    ma_khuyen_mai NVARCHAR(30) NOT NULL,
    ten_khuyen_mai NVARCHAR(100) NOT NULL,
    loai_giam NVARCHAR(20) NOT NULL,
    gia_tri_giam DECIMAL(18,0) NOT NULL,
    hoa_don_toi_thieu DECIMAL(18,0) NOT NULL DEFAULT 0,
    ngay_bat_dau DATETIME NOT NULL,
    ngay_ket_thuc DATETIME NOT NULL,
    gioi_han_su_dung INT NULL,
    trang_thai BIT NOT NULL DEFAULT 1,
    CONSTRAINT UQ_KhuyenMai_Ma UNIQUE (ma_khuyen_mai),
    CONSTRAINT CK_KhuyenMai_Loai CHECK (loai_giam IN (N'PHAN_TRAM', N'TIEN_MAT'))
);

-- =============================================
-- 5. HOA DON / CHI TIET
-- =============================================
CREATE TABLE HoaDon (
    id INT PRIMARY KEY IDENTITY(1,1),
    ma_hoa_don VARCHAR(50) UNIQUE NOT NULL,
    ngay_tao DATETIME DEFAULT GETDATE(),
    id_nhan_vien INT NOT NULL,
    id_khach_hang INT NULL,
    tong_tien DECIMAL(18, 2) NOT NULL,
    tien_thanh_toan DECIMAL(18, 2) NOT NULL,
    phuong_thuc_tt NVARCHAR(50),
    trang_thai NVARCHAR(50) DEFAULT N'Hoan thanh',
    id_khuyen_mai INT NULL,
    tong_tien_giam DECIMAL(18,0) NOT NULL CONSTRAINT DF_HoaDon_TongTienGiam DEFAULT 0,
    ngay_thanh_toan DATETIME2(0) NULL,
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (id_nhan_vien) REFERENCES NhanVien(id),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (id_khach_hang) REFERENCES KhachHang(id),
    CONSTRAINT FK_HoaDon_KhuyenMai FOREIGN KEY (id_khuyen_mai) REFERENCES KhuyenMai(id)
);

CREATE TABLE HoaDonChiTiet (
    id INT PRIMARY KEY IDENTITY(1,1),
    id_hoa_don INT NOT NULL,
    id_size INT NOT NULL,
    so_luong INT NOT NULL DEFAULT 1,
    gia_luc_ban DECIMAL(18, 2) NOT NULL,
    CONSTRAINT FK_HDCT_HoaDon FOREIGN KEY (id_hoa_don) REFERENCES HoaDon(id),
    CONSTRAINT FK_HDCT_SizeSanPham FOREIGN KEY (id_size) REFERENCES SizeSanPham(id)
);

-- =============================================
-- 6. LICH SU TICH DIEM
-- =============================================
CREATE TABLE LichSuTichDiem (
    id INT IDENTITY(1,1) PRIMARY KEY,
    id_khach_hang INT NOT NULL,
    id_hoa_don INT NULL,
    loai_giao_dich NVARCHAR(20) NOT NULL,
    diem_thay_doi INT NOT NULL,
    ghi_chu NVARCHAR(255) NULL,
    ngay_tao DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_LSTD_KhachHang FOREIGN KEY (id_khach_hang) REFERENCES KhachHang(id),
    CONSTRAINT FK_LSTD_HoaDon FOREIGN KEY (id_hoa_don) REFERENCES HoaDon(id)
);
GO

-- =============================================
-- 7. DU LIEU MAC DINH: HANG THANH VIEN
-- =============================================
INSERT INTO HangThanhVien (ten_hang, tong_chi_tieu_toi_thieu, he_so_giam_gia)
VALUES (N'Đồng', 0, 0),
       (N'Bạc', 1000000, 3),
       (N'Vàng', 3000000, 5),
       (N'Kim cương', 7000000, 7);
GO
