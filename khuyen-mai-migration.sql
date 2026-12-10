USE QuanLyBanNuoc;
GO

IF COL_LENGTH('dbo.KhuyenMai', 'pham_vi_ap_dung') IS NULL
    ALTER TABLE dbo.KhuyenMai ADD pham_vi_ap_dung NVARCHAR(20) NOT NULL
        CONSTRAINT DF_KhuyenMai_PhamVi DEFAULT N'TOAN_DON';

IF COL_LENGTH('dbo.KhuyenMai', 'id_san_pham_ap_dung') IS NULL
    ALTER TABLE dbo.KhuyenMai ADD id_san_pham_ap_dung INT NULL;

IF NOT EXISTS (
    SELECT 1 FROM sys.foreign_keys
    WHERE name = 'FK_KhuyenMai_SanPham'
)
    ALTER TABLE dbo.KhuyenMai
    ADD CONSTRAINT FK_KhuyenMai_SanPham
    FOREIGN KEY (id_san_pham_ap_dung)
    REFERENCES dbo.SanPham(id);

IF COL_LENGTH('dbo.HoaDon', 'id_khuyen_mai') IS NULL
    ALTER TABLE dbo.HoaDon ADD id_khuyen_mai INT NULL;

IF COL_LENGTH('dbo.HoaDon', 'tong_tien_giam') IS NULL
    ALTER TABLE dbo.HoaDon ADD tong_tien_giam DECIMAL(18,0) NOT NULL
        CONSTRAINT DF_HoaDon_TongTienGiam DEFAULT 0;

IF NOT EXISTS (
    SELECT 1 FROM sys.foreign_keys
    WHERE name = 'FK_HoaDon_KhuyenMai'
)
    ALTER TABLE dbo.HoaDon
    ADD CONSTRAINT FK_HoaDon_KhuyenMai
    FOREIGN KEY (id_khuyen_mai)
    REFERENCES dbo.KhuyenMai(id);
GO
