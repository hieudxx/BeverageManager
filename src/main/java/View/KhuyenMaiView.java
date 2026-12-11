package View;

import DomainModels.KhuyenMai;
import Services.KhuyenMaiService;
import Services.impl.KhuyenMaiServiceImpl;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class KhuyenMaiView extends JFrame {

    private final Color COLOR_SIDEBAR = new Color(23, 32, 42);
    private final Color COLOR_ORANGE_ACTIVE = new Color(243, 156, 18);
    private final Color COLOR_BG_MAIN = new Color(240, 190, 90);

    private final KhuyenMaiService service = new KhuyenMaiServiceImpl();

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtMa, txtTen, txtGiaTri, txtToiThieu, txtBatDau, txtKetThuc, txtGioiHan, txtTim;
    private JComboBox<String> cboLoai, cboTrangThai;
    private int selectedId = -1;

    public KhuyenMaiView() {
        initUI();
        loadTable();
    }

    private void initUI() {
        setTitle("Quản lý khuyến mãi");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_MAIN);

        add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(COLOR_BG_MAIN);
        main.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        add(main, BorderLayout.CENTER);

        JPanel topMain = new JPanel();
        topMain.setLayout(new BoxLayout(topMain, BoxLayout.Y_AXIS));
        topMain.setOpaque(false);

        JLabel title = new JLabel("Quản lý khuyến mãi", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        topMain.add(title);

        txtMa = new JTextField(20);
        txtMa.setText(taoMaKhuyenMaiMoi());
        txtTen = new JTextField(20);
        txtGiaTri = new JTextField(20);
        txtToiThieu = new JTextField(20);
        txtBatDau = new JTextField(ngayBatDauMacDinh(), 20);
        txtKetThuc = new JTextField(ngayKetThucMacDinh(), 20);
        txtGioiHan = new JTextField(20);
        cboLoai = new JComboBox<>(new String[]{"Phần trăm", "Tiền mặt"});
        cboTrangThai = new JComboBox<>(new String[]{"Đang hoạt động", "Ngừng hoạt động"});

        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setOpaque(false);
        GridBagConstraints f = new GridBagConstraints();
        f.insets = new Insets(8, 15, 8, 15);
        f.fill = GridBagConstraints.HORIZONTAL;
        f.weightx = 0.15;

        String[][] labels = {
            {"Tên khuyến mãi", "Loại giảm"},
            {"Giá trị giảm", "Đơn tối thiểu"},
            {"Ngày bắt đầu", "Ngày kết thúc"},
            {"Giới hạn lượt dùng", "Trạng thái"}
        };
        JComponent[][] inputs = {
            {txtTen, cboLoai},
            {txtGiaTri, txtToiThieu},
            {txtBatDau, txtKetThuc},
            {txtGioiHan, cboTrangThai}
        };
        for (int row = 0; row < labels.length; row++) {
            for (int pair = 0; pair < labels[row].length; pair++) {
                if (labels[row][pair] == null) {
                    continue;
                }
                f.gridy = row;
                f.gridx = pair * 2;
                formContainer.add(new JLabel(labels[row][pair] + ":"), f);
                f.gridx = pair * 2 + 1;
                f.weightx = 1;
                formContainer.add(inputs[row][pair], f);
                f.weightx = 0.15;
            }
        }
        topMain.add(formContainer);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        pnlButtons.setOpaque(false);
        JButton btnThem = createFormButton("Thêm");
        JButton btnSua = createFormButton("Sửa");
        JButton btnXoa = createFormButton("Xóa");
        JButton btnReset = createFormButton("Reset");
        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnReset);
        topMain.add(pnlButtons);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlSearch.setOpaque(false);
        pnlSearch.add(new JLabel("Tìm mã/tên:"));
        txtTim = new JTextField(30);
        pnlSearch.add(txtTim);
        JButton btnTim = createFormButton("Tìm");
        pnlSearch.add(btnTim);
        topMain.add(pnlSearch);
        main.add(topMain, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Mã", "Tên", "Loại", "Giá trị", "Tối thiểu",
            "Bắt đầu", "Kết thúc", "Giới hạn", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(Color.GRAY);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonDong();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 50, 20, 50),
                BorderFactory.createLineBorder(Color.GRAY, 1)));
        main.add(scrollPane, BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnReset.addActionListener(e -> resetForm());
        btnTim.addActionListener(e -> loadTable());
        txtTim.addActionListener(e -> loadTable());

    }

    private JButton createFormButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(255, 215, 0));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createSidebar() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setPreferredSize(new Dimension(200, 0));
        p.setBackground(COLOR_SIDEBAR);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.fill = GridBagConstraints.HORIZONTAL;

        JPanel logo = new JPanel(new BorderLayout());
        logo.setBackground(new Color(255, 204, 0));
        logo.setPreferredSize(new Dimension(200, 150));
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/logoNootea.png"));
            logo.add(new JLabel(new ImageIcon(icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH))), BorderLayout.CENTER);
        } catch (Exception e) {
            logo.add(new JLabel("NOO TEA", SwingConstants.CENTER), BorderLayout.CENTER);
        }
        p.add(logo, g);

        String[] menu = {"Bán hàng", "Danh Mục", "Sản phẩm", "Size", "Nhân viên", "Khách hàng", "Hóa đơn", "Khuyến mãi", "Thống kê"};
        int y = 1;
        for (String item : menu) {
            JButton btn = new JButton(item);
            btn.setPreferredSize(new Dimension(200, 60));
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            btn.setFocusPainted(false);
            btn.setBackground(item.equals("Khuyến mãi") ? COLOR_ORANGE_ACTIVE : COLOR_SIDEBAR);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBorder(new MatteBorder(0, 0, 1, 0, Color.DARK_GRAY));
            btn.addActionListener(e -> moManHinh(item));
            g.gridy = y++;
            p.add(btn, g);
        }

        g.gridy = y++;
        g.weighty = 1;
        p.add(new JLabel(""), g);
        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setPreferredSize(new Dimension(200, 50));
        btnLogout.setBackground(COLOR_SIDEBAR);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBorder(new MatteBorder(1, 0, 0, 0, Color.DARK_GRAY));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn có muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                Utilities.Auth.clear();
                Utilities.SessionUser.getInstance().setCurrentUser(null);
                dispose();
                new DangNhap().setVisible(true);
            }
        });
        g.gridy = y;
        g.weighty = 0;
        p.add(btnLogout, g);
        return p;
    }

    private void moManHinh(String item) {
        switch (item) {
            case "Bán hàng":
                new BanHangView().setVisible(true);
                break;
            case "Danh Mục":
                new DanhMucView().setVisible(true);
                break;
            case "Sản phẩm":
                new SanPhamView().setVisible(true);
                break;
            case "Size":
                new SizeView().setVisible(true);
                break;
            case "Nhân viên":
                new NhanVienView().setVisible(true);
                break;
            case "Khách hàng":
                new KhachHangView().setVisible(true);
                break;
            case "Hóa đơn":
                new HoaDonView().setVisible(true);
                break;
            case "Thống kê":
                new ThongKeView().setVisible(true);
                break;
            default:
                return;
        }
        dispose();
    }

    private void loadTable() {
        model.setRowCount(0);
        String keyword = txtTim == null ? "" : txtTim.getText().trim().toLowerCase();
        List<KhuyenMai> list = service.getAll();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        if (list != null) {
            for (KhuyenMai km : list) {
                if (!keyword.isEmpty()
                        && !(km.getMaKhuyenMai() != null && km.getMaKhuyenMai().toLowerCase().contains(keyword))
                        && !(km.getTenKhuyenMai() != null && km.getTenKhuyenMai().toLowerCase().contains(keyword))) {
                    continue;
                }
                model.addRow(new Object[]{km.getId(), km.getMaKhuyenMai(), km.getTenKhuyenMai(), hienThiLoaiGiam(km.getLoaiGiam()),
                    formatNumber(km.getGiaTriGiam()), formatMoney(km.getHoaDonToiThieu()),
                    km.getNgayBatDau() == null ? "" : km.getNgayBatDau().format(fmt),
                    km.getNgayKetThuc() == null ? "" : km.getNgayKetThuc().format(fmt),
                    km.getGioiHanSuDung() == null ? "Không giới hạn" : km.getGioiHanSuDung(),
                    km.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động"});
            }
        }
    }

    private KhuyenMai getFormData() {
        try {
            KhuyenMai km = new KhuyenMai();
            km.setId(selectedId);
            km.setMaKhuyenMai(selectedId < 0 ? taoMaKhuyenMaiMoi() : txtMa.getText().trim());
            km.setTenKhuyenMai(txtTen.getText().trim());
            km.setLoaiGiam("Phần trăm".equals(cboLoai.getSelectedItem()) ? "PHAN_TRAM" : "TIEN_MAT");
            BigDecimal giaTriGiam = new BigDecimal(txtGiaTri.getText().trim());
            if (giaTriGiam.signum() < 0) {
                JOptionPane.showMessageDialog(this, "Giá trị khuyến mãi không được âm.", "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            if ("PHAN_TRAM".equals(km.getLoaiGiam()) && giaTriGiam.compareTo(new BigDecimal("100")) > 0) {
                JOptionPane.showMessageDialog(this, "Khuyến mãi phần trăm không được vượt quá 100%.", "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            km.setGiaTriGiam(giaTriGiam);
            km.setHoaDonToiThieu(txtToiThieu.getText().trim().isEmpty()
                    ? BigDecimal.ZERO : new BigDecimal(txtToiThieu.getText().trim()));
            LocalDateTime ngayBatDau = LocalDateTime.parse(txtBatDau.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            LocalDateTime ngayKetThuc = LocalDateTime.parse(txtKetThuc.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            if (ngayKetThuc.isBefore(ngayBatDau)) {
                JOptionPane.showMessageDialog(this, "Ngày kết thúc không được trước ngày bắt đầu.", "Thời gian không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            km.setNgayBatDau(ngayBatDau);
            km.setNgayKetThuc(ngayKetThuc);

            km.setGioiHanSuDung(txtGioiHan.getText().trim().isEmpty()
                    ? null : Integer.valueOf(txtGioiHan.getText().trim()));
            km.setTrangThai("Đang hoạt động".equals(cboTrangThai.getSelectedItem()));
            return km;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Dữ liệu không hợp lệ. Kiểm tra số tiền, giới hạn và định dạng ngày dd/MM/yyyy HH:mm:ss.");
            return null;
        }
    }

    private void them() {
        KhuyenMai km = getFormData();
        if (km == null) {
            return;
        }
        if (service.add(km)) {
            JOptionPane.showMessageDialog(this, "Thêm khuyến mãi thành công!");
            resetForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm thất bại! Kiểm tra mã khuyến mãi trùng hoặc cấu trúc database.");
        }
    }

    private void sua() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Chọn khuyến mãi cần sửa!");
            return;
        }
        if (service.daDuocApDung(selectedId)) {
            JOptionPane.showMessageDialog(this,
                    "Khuyến mãi đã được áp dụng trong hóa đơn nên không thể cập nhật thông tin.",
                    "Không thể cập nhật",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        KhuyenMai km = getFormData();
        if (km == null) {
            return;
        }
        if (service.update(km)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            resetForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }

    private void xoa() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Chọn khuyến mãi cần ngừng!");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ngừng khuyến mãi này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (service.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Đã ngừng khuyến mãi thành công!");
                resetForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không thể ngừng khuyến mãi! Khuyến mãi có thể đang được sử dụng trong hóa đơn.",
                        "Không thể ngừng",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void chonDong() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
        for (KhuyenMai km : service.getAll()) {
            if (km.getId() == selectedId) {
                txtMa.setText(km.getMaKhuyenMai());
                txtTen.setText(km.getTenKhuyenMai());
                cboLoai.setSelectedItem(hienThiLoaiGiam(km.getLoaiGiam()));
                txtGiaTri.setText(km.getGiaTriGiam().stripTrailingZeros().toPlainString());
                txtToiThieu.setText(km.getHoaDonToiThieu() == null ? "0" : km.getHoaDonToiThieu().stripTrailingZeros().toPlainString());
                txtBatDau.setText(km.getNgayBatDau() == null ? "" : km.getNgayBatDau().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                txtKetThuc.setText(km.getNgayKetThuc() == null ? "" : km.getNgayKetThuc().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                txtGioiHan.setText(km.getGioiHanSuDung() == null ? "" : km.getGioiHanSuDung().toString());
                cboTrangThai.setSelectedItem(km.isTrangThai() ? "Đang hoạt động" : "Ngừng hoạt động");
                break;
            }
        }
    }

    private String ngayBatDauMacDinh() {
        return LocalDate.now().atStartOfDay()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    private String ngayKetThucMacDinh() {
        return LocalDate.now().atTime(23, 59, 59)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    private String taoMaKhuyenMaiMoi() {
        int soLonNhat = 0;
        java.util.Set<String> maDaDung = new java.util.HashSet<>();
        for (KhuyenMai km : service.getAll()) {
            if (km == null || km.getMaKhuyenMai() == null) {
                continue;
            }
            String ma = km.getMaKhuyenMai().trim().toUpperCase();
            maDaDung.add(ma);
            if (ma.matches("^KM\\d+$")) {
                try {
                    int so = Integer.parseInt(ma.substring(2));
                    soLonNhat = Math.max(soLonNhat, so);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        String maMoi;
        do {
            soLonNhat++;
            maMoi = String.format("KM%03d", soLonNhat);
        } while (maDaDung.contains(maMoi));
        return maMoi;
    }

    private void resetForm() {
        selectedId = -1;
        txtMa.setText(taoMaKhuyenMaiMoi());
        txtTen.setText("");
        txtGiaTri.setText("");
        txtToiThieu.setText("0");
        txtBatDau.setText(ngayBatDauMacDinh());
        txtKetThuc.setText(ngayKetThucMacDinh());
        txtGioiHan.setText("");
        cboLoai.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        table.clearSelection();
    }

    private String hienThiLoaiGiam(String loai) {
        if ("PHAN_TRAM".equalsIgnoreCase(loai)) {
            return "Phần trăm";
        }
        if ("TIEN_MAT".equalsIgnoreCase(loai)) {
            return "Tiền mặt";
        }
        return loai == null ? "" : loai;
    }

    private String formatMoney(BigDecimal value) {
        return formatNumber(value) + " VNĐ";
    }

    private String formatNumber(BigDecimal value) {
        BigDecimal number = value == null ? BigDecimal.ZERO : value;
        return String.format("%,.0f", number.doubleValue()).replace(",", ".");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KhuyenMaiView().setVisible(true));
    }
}
