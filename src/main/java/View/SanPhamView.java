package View;

import Services.impl.SanPhamServiceImpl;
import Services.impl.DanhMucServiceImpl;

import ViewModels.SanPhamViewModel;
import DomainModels.DanhMuc;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import Services.DanhMucService;
import Services.SanPhamService;
import DomainModels.SanPham;

public class SanPhamView extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtMa, txtTen, txtGia, txtHinhAnh, txtTim;
    private JComboBox<String> cboDanhMuc, cboDangBan, cboTrangThai;

    private JLabel lblHinhAnh;
    private List<DanhMuc> listDanhMuc;

    private SanPhamService service = new SanPhamServiceImpl();
    private DanhMucService danhMucService = new DanhMucServiceImpl();

    private final Color COLOR_SIDEBAR = new Color(23, 32, 42);
    private final Color COLOR_ORANGE = new Color(243, 156, 18);
    private final Color COLOR_BG_MAIN = new Color(213, 216, 220);
    private final Color COLOR_BG_SP = new Color(240, 190, 90);

    public SanPhamView() {
        initUI();
        loadDanhMuc1();
        loadTable(service.getAll());
    }

    private void initUI() {
        setTitle("Quản lý sản phẩm");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(COLOR_BG_SP);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setPreferredSize(new Dimension(450, 700));

        GridBagConstraints f = new GridBagConstraints();
        f.insets = new Insets(10, 10, 10, 10);
        f.fill = GridBagConstraints.HORIZONTAL;

        txtMa = new JTextField(20);
        txtTen = new JTextField(20);
        txtGia = new JTextField(20);
        txtHinhAnh = new JTextField(20);
        txtHinhAnh.setEditable(false);

        JButton btnChonAnh = new JButton("Chọn ảnh");

        JPanel pnlImage = new JPanel(new BorderLayout(5, 5));
        pnlImage.add(txtHinhAnh, BorderLayout.CENTER);
        pnlImage.add(btnChonAnh, BorderLayout.EAST);

        cboDanhMuc = new JComboBox<>();
        cboDangBan = new JComboBox<>(new String[]{"Còn hàng", "Hết hàng"});
        cboTrangThai = new JComboBox<>(new String[]{"Đang kinh doanh", "Ngừng kinh doanh"});

        String[] labels = {
            "Mã sản phẩm:",
            "Tên sản phẩm:",
            "Danh mục:",
            "Giá:",
            "Hình ảnh:",
            "Đang bán:",
            "Trạng thái:"
        };

        JComponent[] inputs = {
            txtMa, txtTen, cboDanhMuc, txtGia,
            pnlImage, cboDangBan, cboTrangThai
        };

        for (int i = 0; i < labels.length; i++) {

            f.gridx = 0;
            f.gridy = i;
            f.weightx = 0;
            f.gridwidth = 1;

            JLabel lbl = new JLabel(labels[i]);
            if (i == 0) {
                lbl.setVisible(false);
                inputs[i].setVisible(false);
            }
            form.add(lbl, f);

            f.gridx = 1;
            f.weightx = 1;

            form.add(inputs[i], f);
        }

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(500, 250));
        imagePanel.setBackground(Color.WHITE);
        imagePanel.setBorder(
                BorderFactory.createTitledBorder("Ảnh sản phẩm")
        );

        lblHinhAnh = new JLabel("", JLabel.CENTER);
        lblHinhAnh.setPreferredSize(new Dimension(180, 180));
        lblHinhAnh.setOpaque(true);
        lblHinhAnh.setBackground(Color.WHITE);

        imagePanel.add(lblHinhAnh, BorderLayout.CENTER);

        f.gridx = 0;
        f.gridy = labels.length;
        f.gridwidth = 2;
        f.fill = GridBagConstraints.HORIZONTAL;

        form.add(imagePanel, f);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setOpaque(false);

        JButton btnAdd = createYellowBtn("Thêm");
        btnPanel.add(btnAdd);
        JButton btnUpdate = createYellowBtn("Sửa");
        btnPanel.add(btnUpdate);
        JButton btnDelete = createYellowBtn("Xóa");
          
        btnPanel.add(btnDelete);
        JButton btnReset = createYellowBtn("Reset");
        btnPanel.add(btnReset);

        f.gridy = labels.length + 1;
        form.add(btnPanel, f);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        gbc.weighty = 1;
        main.add(form, gbc);

        JPanel pnlTable = new JPanel(new BorderLayout(10, 10));
        pnlTable.setOpaque(false);
        pnlTable.setBorder(new EmptyBorder(15, 15, 15, 15));

        txtTim = new JTextField(15);
        JButton btnSearch = createYellowBtn("Tìm");
        btnSearch.addActionListener(e -> {
            String keyword = txtTim.getText().trim();
            loadTable(service.search(keyword));
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Tìm mã:"));
        searchPanel.add(txtTim);
        searchPanel.add(btnSearch);

        pnlTable.add(searchPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Mã", "Tên", "Danh mục", "Giá", "Ảnh", "Đang bán", "Trạng thái"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setText(value instanceof Number
                        ? String.format("%,.0f VNĐ", ((Number) value).doubleValue()).replace(",", ".")
                        : value == null ? "" : value.toString());
                return this;
            }
        });

        pnlTable.add(new JScrollPane(table), BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        gbc.weighty = 1;
        main.add(pnlTable, gbc);

        add(main, BorderLayout.CENTER);

        btnChonAnh.addActionListener(e -> {
            String projectPath = System.getProperty("user.dir");
            JFileChooser fc = new JFileChooser(projectPath + "/src/main/resources/images");
            fc.setFileFilter(new FileNameExtensionFilter("Image", "jpg", "png", "jpeg"));

            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath();
                String fileName = fc.getSelectedFile().getName();
                txtHinhAnh.setText(fileName);
                showImage(fileName);
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    return;
                }

                txtMa.setText(model.getValueAt(row, 0).toString());
                txtTen.setText(model.getValueAt(row, 1).toString());

                cboDanhMuc.setSelectedItem(model.getValueAt(row, 2).toString());

                txtGia.setText(model.getValueAt(row, 3).toString());
                txtHinhAnh.setText(model.getValueAt(row, 4).toString());
                cboDangBan.setSelectedItem(model.getValueAt(row, 5).toString());
                cboTrangThai.setSelectedItem(model.getValueAt(row, 6).toString());

                showImage(txtHinhAnh.getText());
            }
        });

        btnAdd.addActionListener(e -> {
            try {
                String ma = taoMaSanPham();
                txtMa.setText(ma);
                String ten = txtTen.getText().trim();
                String giaStr = txtGia.getText().trim();
                String path = txtHinhAnh.getText().trim();

                int indexDanhMuc = cboDanhMuc.getSelectedIndex();

                boolean dangBan = cboDangBan.getSelectedIndex() == 0;
                boolean trangThai = cboTrangThai.getSelectedIndex() == 0;

                if (ma.isEmpty() || ten.isEmpty() || giaStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Không được để trống!");
                    return;
                }

                if (indexDanhMuc < 0) {
                    JOptionPane.showMessageDialog(this, "Chưa chọn danh mục!");
                    return;
                }

                java.math.BigDecimal gia;
                try {
                    gia = new java.math.BigDecimal(giaStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Giá phải là số!");
                    return;
                }

                if (gia.signum() < 0) {
                    JOptionPane.showMessageDialog(this, "Giá sản phẩm không được âm.", "Giá không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                DanhMuc dm = listDanhMuc.get(indexDanhMuc);

                SanPham sp = new SanPham();

                sp.setMaSanPham(ma);
                sp.setTenSanPham(ten);
                sp.setGiaCoBan(gia);
                sp.setHinhAnh(path);
                sp.setDangBan(dangBan);
                sp.setTrangThaiHienThi(trangThai);
                sp.setDanhMuc(dm);

                boolean result = service.add(sp);

                if (result) {
                    JOptionPane.showMessageDialog(this, "Thêm thành công!");

                    loadTable(service.getAll());
                    clearForm();

                } else {
                    JOptionPane.showMessageDialog(this, "Thêm thất bại!");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi hệ thống!");
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();

                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
                    return;
                }

                String ma = txtMa.getText().trim();
                String ten = txtTen.getText().trim();
                String giaStr = txtGia.getText().trim();
                String path = txtHinhAnh.getText().trim();

                int indexDanhMuc = cboDanhMuc.getSelectedIndex();

                boolean dangBan = cboDangBan.getSelectedIndex() == 0;
                boolean trangThai = cboTrangThai.getSelectedIndex() == 0;

                if (ma.isEmpty() || ten.isEmpty() || giaStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Không được để trống!");
                    return;
                }

                if (indexDanhMuc < 0) {
                    JOptionPane.showMessageDialog(this, "Chưa chọn danh mục!");
                    return;
                }

                java.math.BigDecimal gia;
                try {
                    gia = new java.math.BigDecimal(giaStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Giá phải là số!");
                    return;
                }

                if (gia.signum() < 0) {
                    JOptionPane.showMessageDialog(this, "Giá sản phẩm không được âm.", "Giá không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                DanhMuc dm = listDanhMuc.get(indexDanhMuc);

                String tenFile = "";
                if (!path.isEmpty()) {
                    tenFile = new java.io.File(path).getName();
                }

                DomainModels.SanPham sp = new DomainModels.SanPham();

                sp.setMaSanPham(ma);
                sp.setTenSanPham(ten);
                sp.setGiaCoBan(gia);
                sp.setHinhAnh(tenFile);
                sp.setDangBan(dangBan);
                sp.setTrangThaiHienThi(trangThai);
                sp.setDanhMuc(dm);

                boolean result = service.update(sp);

                if (result) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                    loadTable(service.getAll());
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi hệ thống!");
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
                    return;
                }

                String ma = model.getValueAt(row, 0).toString();

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Xóa mềm sản phẩm này? Sản phẩm sẽ ngừng bán nhưng vẫn lưu trong cơ sở dữ liệu.",
                        "Xác nhận xóa",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                boolean result = service.delete(ma);

                if (result) {
                    JOptionPane.showMessageDialog(this, "Đã ngừng bán và ẩn sản phẩm.");
                    loadTable(service.getAll());
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Không thể cập nhật trạng thái sản phẩm.",
                        "Không thể xóa",
                        JOptionPane.WARNING_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Không thể xóa! Có thể dữ liệu đang được sử dụng.");
            }
        });
        btnReset.addActionListener(e -> clearForm());
        
        txtTim.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                if (txtTim.getText().trim().isEmpty()) {
                    loadTable(service.getAll());
                }
            }
        });
    }

    private void loadDanhMuc1() {
        cboDanhMuc.removeAllItems();

        listDanhMuc = danhMucService.getAll();

        for (DanhMuc dm : listDanhMuc) {
            cboDanhMuc.addItem(dm.getTenDanhMuc());
        }
    }

    private void loadTable(List<SanPhamViewModel> list) {
        model.setRowCount(0);

        for (SanPhamViewModel sp : list) {
            model.addRow(new Object[]{
                sp.getMaSanPham(),
                sp.getTenSanPham(),
                sp.getTenDanhMuc(),
                sp.getGiaCoBan(),
                sp.getHinhAnh(),
                sp.isDangBan() ? "Còn hàng" : "Hết hàng",
                sp.isTrangThaiHienThi() ? "Đang kinh doanh" : "Ngừng kinh doanh"
            });
        }
    }

    private String taoMaSanPham() {
        int max = 0;
        for (SanPhamViewModel sp : service.getAll()) {
            String ma = sp.getMaSanPham();
            if (ma != null && ma.matches("SP\\d+")) {
                max = Math.max(max, Integer.parseInt(ma.substring(2)));
            }
        }
        return String.format(java.util.Locale.ROOT, "SP%03d", max + 1);
    }

    private void showImage(String fileName) {
        try {
            java.net.URL url = getClass().getResource("/images/" + fileName);

            if (url == null) {
                lblHinhAnh.setIcon(null);
                return;
            }

            ImageIcon icon = new ImageIcon(url);
            Image img = icon.getImage();

            int w = 180;
            int h = 180;

            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            lblHinhAnh.setIcon(new ImageIcon(scaled));

        } catch (Exception e) {
            lblHinhAnh.setIcon(null);
        }
    }

    private JPanel createSidebar() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(COLOR_SIDEBAR);
        p.setPreferredSize(new Dimension(200, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JPanel logo = new JPanel();
        logo.setBackground(new Color(255, 204, 0));
        logo.setPreferredSize(new Dimension(200, 150));
        ImageIcon icon = new ImageIcon(getClass().getResource("/images/logoNootea.png"));
        Image img = icon.getImage();

        Image scaledImg = img.getScaledInstance(200, 150, Image.SCALE_SMOOTH);

        ImageIcon scaledIcon = new ImageIcon(scaledImg);

        JLabel lblLogo = new JLabel(scaledIcon, JLabel.CENTER);
        logo.add(lblLogo, BorderLayout.CENTER);
        g.gridy = 0;
        p.add(logo, g);

        String[] menu = {"Bán hàng", "Danh Mục", "Sản phẩm", "Size", "Nhân viên", "Khách hàng", "Hóa đơn", "Khuyến mãi", "Thống kê"};
        int y = 1;

        for (String m : menu) {
            JButton btn = new JButton(m);
            btn.setPreferredSize(new Dimension(200, 60));
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            btn.setFocusPainted(false);
            btn.setBackground(m.equals("Sản phẩm") ? COLOR_ORANGE : COLOR_SIDEBAR);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBorder(new MatteBorder(0, 0, 1, 0, Color.DARK_GRAY));

            btn.addActionListener(e -> {
                switch (m) {
                    case "Bán hàng":
                        new BanHangView().setVisible(true);
                        this.dispose();
                        break;
                    case "Nhân viên":
                        new NhanVienView().setVisible(true);
                        this.dispose();
                        break;
                    case "Danh Mục":
                        new DanhMucView().setVisible(true);
                        this.dispose();
                        break;
                    case "Size":
                        new SizeView().setVisible(true);
                        this.dispose();
                        break;
                    case "Sản phẩm":
                        break;
                    case "Khách hàng":
                        new KhachHangView().setVisible(true);
                        this.dispose();
                        break;
                    case "Hóa đơn":
                        new HoaDonView().setVisible(true);
                        this.dispose();
                        break;
                    case "Khuyến mãi":
                        new KhuyenMaiView().setVisible(true);
                        this.dispose();
                        break;
                    case "Thống kê":
                        new ThongKeView().setVisible(true);
                        this.dispose();
                        break;
                    default:

                        break;
                }
            });

            g.gridy = y++;
            p.add(btn, g);
        }

        g.gridy = y++;
        g.weighty = 1;
        p.add(new JLabel(""), g);

        JButton btnExit = new JButton("Đăng xuất");
        btnExit.setBackground(COLOR_SIDEBAR);
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 14));
        btnExit.setBorder(new MatteBorder(1, 0, 0, 0, Color.DARK_GRAY));
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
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

    private JButton createYellowBtn(String text) {
        JButton b = new JButton(text);
        Dimension sizeViewButtonSize = b.getPreferredSize();
        
        b.setBackground(new Color(255, 215, 0));
        b.setBorder(BorderFactory.createLineBorder(new Color(180, 140, 0), 1));
        b.setPreferredSize(sizeViewButtonSize);
        return b;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new SanPhamView().setVisible(true));
    }

    private void clearForm() {
        txtMa.setText("");
        txtTen.setText("");
        txtGia.setText("");
        txtHinhAnh.setText("");
        cboDanhMuc.setSelectedIndex(0);
        cboDangBan.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        lblHinhAnh.setIcon(null);
        lblHinhAnh.revalidate();
        lblHinhAnh.repaint();
    }
}
