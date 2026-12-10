/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package View;

import DomainModels.HoaDon;
import DomainModels.HoaDonChiTiet;
import Services.HoaDonChiTietService;
import Services.HoaDonService;
import Services.impl.HoaDonChiTietServiceImpl;
import Services.impl.HoaDonServiceImpl;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import com.toedter.calendar.JDateChooser;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 *
 * @author admin
 */
public class HoaDonView extends JFrame {
    
    private final Color COLOR_SIDEBAR = new Color(23, 32, 42);
    private final Color COLOR_ORANGE_ACTIVE = new Color(243, 156, 18);
    private final Color COLOR_BG_MAIN = new Color(213, 216, 220);

    private final HoaDonService hoaDonService = new HoaDonServiceImpl();
    private final HoaDonChiTietService hoaDonChiTietService = new HoaDonChiTietServiceImpl();

    private JTable tblHoaDon;
    private DefaultTableModel modelHoaDon;
    private JTable tblChiTiet;
    private DefaultTableModel modelChiTiet;
    private JTextField txtTimKiem;
    private JDateChooser dateTuNgay;
    private JDateChooser dateDenNgay;
    private JComboBox<String> cboTrangThai;
    private JLabel lblTongSoHoaDon;
    private HoaDon hoaDonDangChon;

    public HoaDonView() {
        setTitle("Quản lý hóa đơn");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 760));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);
        loadData();
    }

    private JPanel createSidebar() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setPreferredSize(new Dimension(200, 0));
        p.setBackground(COLOR_SIDEBAR);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        JPanel logo = new JPanel(new BorderLayout());
        logo.setBackground(new Color(255, 204, 0));
        logo.setPreferredSize(new Dimension(200, 150));

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/logoNootea.png"));
            Image scaledImg = icon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
            logo.add(new JLabel(new ImageIcon(scaledImg), SwingConstants.CENTER), BorderLayout.CENTER);
        } catch (Exception ex) {
            JLabel lblNoLogo = new JLabel("NOO TEA", SwingConstants.CENTER);
            lblNoLogo.setFont(new Font("Arial", Font.BOLD, 18));
            logo.add(lblNoLogo, BorderLayout.CENTER);
        }
        p.add(logo, g);

        String[] menu = {"Bán hàng", "Danh Mục", "Sản phẩm", "Size", "Nhân viên", "Khách hàng", "Hóa đơn", "Khuyến mãi", "Thống kê"};
        int y = 1;
        for (String item : menu) {
            JButton btn = new JButton(item);
            btn.setPreferredSize(new Dimension(200, 60));
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBackground(item.equals("Hóa đơn") ? COLOR_ORANGE_ACTIVE : COLOR_SIDEBAR);
            btn.setBorder(new MatteBorder(0, 0, 1, 0, Color.DARK_GRAY));

            final int row = y++;
            g.gridy = row;
            btn.addActionListener(e -> moManHinh(item));
            p.add(btn, g);
        }
        g.gridy = y++;
        g.weighty = 1;
        p.add(new JLabel(""), g);

        JButton btnExit = new JButton("Đăng xuất");
        btnExit.setPreferredSize(new Dimension(200, 50));
        btnExit.setBackground(COLOR_SIDEBAR);
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 14));
        btnExit.setBorder(new MatteBorder(1, 0, 0, 0, Color.DARK_GRAY));
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có muốn đăng xuất?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Utilities.Auth.clear();
                Utilities.SessionUser.getInstance().setCurrentUser(null);
                dispose();
                new DangNhap().setVisible(true);
            }
        });
        g.gridy = y;
        g.weighty = 0;
        p.add(btnExit, g);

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
            case "Khuyến mãi":
                new KhuyenMaiView().setVisible(true);
                this.dispose();
                break;
            case "Thống kê":
                new ThongKeView().setVisible(true);
                break;
            default:
                return;
        }
        dispose();
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(240, 190, 90));
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("QUẢN LÝ HÓA ĐƠN", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setPreferredSize(new Dimension(0, 55));
        main.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);

        JPanel filter = new JPanel(new GridLayout(2, 1, 0, 0));
        JPanel filterRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JPanel filterRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterRow1.setBackground(Color.WHITE);
        filterRow2.setBackground(Color.WHITE);
        filter.setBackground(Color.WHITE);
        filter.setBorder(new EmptyBorder(5, 5, 5, 5));
        txtTimKiem = new JTextField(22);
        dateTuNgay = new JDateChooser();
        dateTuNgay.setDateFormatString("dd/MM/yyyy");
        dateTuNgay.setPreferredSize(new Dimension(120, 26));
        dateDenNgay = new JDateChooser();
        dateDenNgay.setDateFormatString("dd/MM/yyyy");
        dateDenNgay.setPreferredSize(new Dimension(120, 26));
        java.util.Date ngayHienTai = new java.util.Date();
        dateTuNgay.setDate(ngayHienTai);
        dateDenNgay.setDate(ngayHienTai);
        cboTrangThai = new JComboBox<>(new String[]{"Tất cả", "Chờ thanh toán", "Đã thanh toán", "Đã hoàn"});
        JButton btnTim = new JButton("Tìm kiếm");
        btnTim.setBackground(COLOR_ORANGE_ACTIVE);
        btnTim.setForeground(Color.WHITE);
        btnTim.addActionListener(e -> loadData());

        filterRow1.add(new JLabel("Mã/khách hàng:"));
        filterRow1.add(txtTimKiem);
        filterRow2.add(new JLabel("Từ ngày:"));
        filterRow2.add(dateTuNgay);
        filterRow2.add(new JLabel("Đến ngày:"));
        filterRow2.add(dateDenNgay);
        filterRow1.add(new JLabel("Trạng thái:"));
        filterRow1.add(cboTrangThai);
        filterRow1.add(btnTim);
        filter.add(filterRow1);
        filter.add(filterRow2);

        modelHoaDon = new DefaultTableModel(new Object[]{"ID", "Mã hóa đơn", "Khách hàng", "Nhân viên", "Ngày tạo", "Tổng tiền", "Thanh toán", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblHoaDon = new JTable(modelHoaDon);
        tblHoaDon.setRowHeight(26);
        tblHoaDon.getColumnModel().getColumn(0).setMinWidth(0);
        tblHoaDon.getColumnModel().getColumn(0).setMaxWidth(0);
        tblHoaDon.getColumnModel().getColumn(0).setPreferredWidth(0);
        tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonHoaDon();
            }
        });

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBackground(Color.WHITE);
        left.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Danh sách hóa đơn"),
                new EmptyBorder(8, 8, 8, 8)));
        left.add(filter, BorderLayout.NORTH);
        left.add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        lblTongSoHoaDon = new JLabel("0 hóa đơn");
        lblTongSoHoaDon.setBorder(new EmptyBorder(8, 8, 8, 8));
        left.add(lblTongSoHoaDon, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Sản phẩm trong hóa đơn"),
                new EmptyBorder(8, 8, 8, 8)));

        modelChiTiet = new DefaultTableModel(new Object[]{"Sản phẩm", "Size", "Số lượng", "Giá bán", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setRowHeight(28);
        right.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

        JButton btnHoan = new JButton("Hoàn hóa đơn");
        btnHoan.setPreferredSize(new Dimension(180, 45));
        btnHoan.setBackground(new Color(192, 57, 43));
        btnHoan.setForeground(Color.WHITE);
        btnHoan.setFont(new Font("Arial", Font.BOLD, 14));
        btnHoan.addActionListener(e -> hoanHoaDon());

        JPanel action = new JPanel(new FlowLayout(FlowLayout.CENTER));
        action.setBackground(Color.WHITE);
        action.add(btnHoan);
        right.add(action, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(620);
        split.setResizeWeight(0.38);
        split.setOneTouchExpandable(true);
        center.add(split, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);
        return main;
    }

    private void loadData() {
        modelHoaDon.setRowCount(0);
        modelChiTiet.setRowCount(0);
        hoaDonDangChon = null;

        String keyword = txtTimKiem == null ? "" : txtTimKiem.getText().trim().toLowerCase();
        String trangThai = (String) cboTrangThai.getSelectedItem();
        LocalDate tuNgay = dateTuNgay.getDate() == null ? null
                : dateTuNgay.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate denNgay = dateDenNgay.getDate() == null ? null
                : dateDenNgay.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc.",
                    "Khoảng ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<HoaDon> list = hoaDonService.selectAll();
        int count = 0;

        if (list != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (HoaDon hd : list) {
                if (tuNgay != null || denNgay != null) {
                    if (hd.getNgayTao() == null) {
                        continue;
                    }
                    LocalDate ngayTao = hd.getNgayTao().toLocalDate();
                    if ((tuNgay != null && ngayTao.isBefore(tuNgay))
                            || (denNgay != null && ngayTao.isAfter(denNgay))) {
                        continue;
                    }
                }
                if (trangThai != null && !"Tất cả".equals(trangThai)
                        && (hd.getTrangThai() == null || !hd.getTrangThai().equals(trangThai))) {
                    continue;
                }

                String tenKhach = hd.getKhachHang() != null && hd.getKhachHang().getHoTen() != null
                        ? hd.getKhachHang().getHoTen() : "Khách lẻ";
                String tenNhanVien = hd.getNhanVien() != null && hd.getNhanVien().getHoTen() != null
                        ? hd.getNhanVien().getHoTen() : "";

                if (!keyword.isEmpty()
                        && !(hd.getMaHoaDon() != null && hd.getMaHoaDon().toLowerCase().contains(keyword))
                        && !tenKhach.toLowerCase().contains(keyword)) {
                    continue;
                }

                modelHoaDon.addRow(new Object[]{
                    hd.getId(), hd.getMaHoaDon(), tenKhach, tenNhanVien,
                    hd.getNgayTao() == null ? "" : hd.getNgayTao().format(formatter),
                    formatMoney(hd.getTongTien()), formatMoney(hd.getTienThanhToan()), hd.getTrangThai()
                });
                count++;
            }
        }
        lblTongSoHoaDon.setText(count + " hóa đơn");
    }

    private void chonHoaDon() {
        int row = tblHoaDon.getSelectedRow();
        if (row < 0) {
            return;
        }

        int idHoaDon = Integer.parseInt(modelHoaDon.getValueAt(row, 0).toString());
        String maHoaDon = modelHoaDon.getValueAt(row, 1).toString();
        hoaDonDangChon = hoaDonService.selectByMaHD(maHoaDon);

        modelChiTiet.setRowCount(0);
        if (hoaDonDangChon == null) {
            return;
        }

        List<HoaDonChiTiet> list = hoaDonChiTietService.selectByID(idHoaDon);
        if (list != null) {
            for (HoaDonChiTiet ct : list) {
                if (ct.getSize() == null) {
                    continue;
                }
                BigDecimal thanhTien = ct.getGiaLucBan().multiply(BigDecimal.valueOf(ct.getSoLuong()));
                modelChiTiet.addRow(new Object[]{
                    ct.getSize().getSanPham().getTenSanPham(),
                    ct.getSize().getTenSize(), ct.getSoLuong(),
                    formatMoney(ct.getGiaLucBan()), formatMoney(thanhTien)
                });
            }
        }
    }

    private void hoanHoaDon() {
        if (hoaDonDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn!");
            return;
        }
        if (!"Đã thanh toán".equals(hoaDonDangChon.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chỉ có thể hoàn hóa đơn đang ở trạng thái 'Đã thanh toán'!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận hoàn hóa đơn " + hoaDonDangChon.getMaHoaDon()
                + "?\nĐiểm và tổng chi tiêu của khách hàng sẽ được hoàn lại.",
                "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int result = hoaDonService.hoanHoaDon(hoaDonDangChon.getId());
        if (result == 1) {
            JOptionPane.showMessageDialog(this, "Hoàn hóa đơn thành công!");
            loadData();
        } else if (result == -2) {
            JOptionPane.showMessageDialog(this, "Hóa đơn không còn ở trạng thái Đã thanh toán!");
        } else if (result == -3) {
            JOptionPane.showMessageDialog(this, "Hóa đơn đã được hoàn trước đó!");
        } else {
            JOptionPane.showMessageDialog(this, "Hoàn hóa đơn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatMoney(BigDecimal value) {
        BigDecimal money = value == null ? BigDecimal.ZERO : value;
        return String.format("%,.0f VNĐ", money.doubleValue()).replace(",", ".");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HoaDonView().setVisible(true));
    }
}
