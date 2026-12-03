package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import BUS.TrangChuBUS;
import ENTITY.NhanVien;

public class TrangChuGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelNoiDung;
    private JLabel lblTieuDeTrang;

    private String tenNhanVien;
    private String chucVu;
    private NhanVien nhanVienDangNhap;

    // Trang chu: nguon so lieu va cac thanh phan can cap nhat lai
    private final TrangChuBUS trangChuBUS = new TrangChuBUS();
    private final Map<String, JLabel> giaTriThe = new HashMap<>();
    private JPanel khungDoanhThuThang;
    private JPanel khungTopSanPham;

    // Constructor
    public TrangChuGUI(NhanVien nhanVienDangNhap,
                       String tenNhanVien,
                       String chucVu) {

        if (nhanVienDangNhap == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Không tìm thấy thông tin nhân viên đăng nhập!"
            );
            return;
        }

        this.nhanVienDangNhap = nhanVienDangNhap;
        this.tenNhanVien = tenNhanVien;
        this.chucVu = chucVu;

        setTitle("XIU - Hệ thống quản lý siêu thị điện máy");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        taoMenuBar();
        taoHeader();
        taoNoiDung();
        taoThanhTrangThai();
    }

    // ================= 1. MENU BAR =================

    private JMenu taoMenu(String ten) {
        JMenu menu = new JMenu(ten);
        menu.setForeground(Color.WHITE);
        return menu;
    }

    // Tao item menu va xu ly chuyen man hinh
    private JMenuItem taoItem(JMenu menu, String ten,
                              String card, String tieuDe) {

        JMenuItem item = new JMenuItem(ten);
        menu.add(item);

        item.addActionListener(e -> {
            chuyenManHinh(card, tieuDe);
        });

        return item;
    }

    // Chuyen man hinh bang CardLayout
    private void chuyenManHinh(String card, String tieuDe) {
        if ("TRANG_CHU".equals(card)) {
            // Moi lan quay ve trang chu thi nap lai so lieu moi nhat tu CSDL
            taiLaiTrangChu();
            lblTieuDeTrang.setText("Trang chủ");
        } else {
            lblTieuDeTrang.setText("›    " + tieuDe);
        }
        cardLayout.show(panelNoiDung, card);
    }

    // Tao thanh menu
    private void taoMenuBar() {

        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(12, 68, 136));

        // Menu He thong
        JMenu mnuHeThong = taoMenu("Hệ thống");

        taoItem(mnuHeThong, "Trang chủ", "TRANG_CHU", "Trang chủ");
        mnuHeThong.addSeparator();

        JMenuItem doiMatKhau = new JMenuItem("Đổi mật khẩu");
        JMenuItem dangXuat = new JMenuItem("Đăng xuất");
        JMenuItem thoat = new JMenuItem("Thoát chương trình");

        mnuHeThong.add(doiMatKhau);
        mnuHeThong.addSeparator();
        mnuHeThong.add(dangXuat);
        mnuHeThong.add(thoat);

        dangXuat.addActionListener(e -> xuLyDangXuat());
        thoat.addActionListener(e -> xuLyThoat());

        // Menu Danh muc
        JMenu mnuDanhMuc = taoMenu("Danh mục");

        taoItem(mnuDanhMuc, "Nhân viên",
                "NHAN_VIEN", "Quản lý nhân viên");

        taoItem(mnuDanhMuc, "Tài khoản nhân viên",
                "TAI_KHOAN", "Quản lý tài khoản nhân viên");

        taoItem(mnuDanhMuc, "Khách hàng",
                "KHACH_HANG", "Quản lý khách hàng");

        taoItem(mnuDanhMuc, "Nhà cung cấp",
                "NHA_CUNG_CAP", "Quản lý nhà cung cấp");

        taoItem(mnuDanhMuc, "Sản phẩm",
                "SAN_PHAM", "Quản lý sản phẩm");

        taoItem(mnuDanhMuc, "Ca làm việc",
                "CA_LAM_VIEC", "Quản lý ca làm việc");

        taoItem(mnuDanhMuc, "Khuyến mãi",
                "KHUYEN_MAI", "Quản lý khuyến mãi");

        // Menu Cap nhat
        JMenu mnuCapNhat = taoMenu("Cập nhật");

        taoItem(mnuCapNhat, "Chức vụ",
                "CHUC_VU", "Quản lý chức vụ");

        // Menu Tim kiem
        JMenu mnuTimKiem = taoMenu("Tìm kiếm");

        taoItem(mnuTimKiem, "Tìm kiếm sản phẩm",
                "TIM_KIEM_SAN_PHAM", "Tìm kiếm sản phẩm");

        taoItem(mnuTimKiem, "Tra cứu hóa đơn",
                "TIM_KIEM_HOA_DON", "Tra cứu hóa đơn");

        taoItem(mnuTimKiem, "Lịch sử mua hàng",
                "LICH_SU_MUA_HANG", "Lịch sử mua hàng");

        taoItem(mnuTimKiem, "Lịch làm việc",
                "LICH_LAM_VIEC", "Lịch làm việc");

        // Menu Xu ly
        JMenu mnuXuLy = taoMenu("Xử lý");

        taoItem(mnuXuLy, "Bán hàng & thanh toán",
                "BAN_HANG", "Bán hàng & thanh toán");

        taoItem(mnuXuLy, "Bảo hành",
                "BAO_HANH", "Quản lý bảo hành");

        taoItem(mnuXuLy, "Nhập kho",
                "NHAP_KHO", "Quản lý nhập kho");

        taoItem(mnuXuLy, "Phân ca",
                "PHAN_CA", "Quản lý phân ca");

        // Menu Bao bieu
        JMenu mnuBaoBieu = taoMenu("Báo biểu");

        taoItem(mnuBaoBieu, "Thống kê tổng hợp",
                "THONG_KE", "Thống kê tổng hợp");

        // Them menu theo dung thu tu giao dien
        bar.add(mnuHeThong);
        bar.add(mnuDanhMuc);
        bar.add(mnuCapNhat);
        bar.add(mnuTimKiem);
        bar.add(mnuXuLy);
        bar.add(mnuBaoBieu);

        setJMenuBar(bar);
    }

    // ================= 2. XU LY HE THONG =================

    private void xuLyDangXuat() {

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );

        if (chon == JOptionPane.YES_OPTION) {
            dispose();
            new LoginGUI().setVisible(true);
        }
    }

    private void xuLyThoat() {

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn thoát chương trình?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION
        );

        if (chon == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ================= 3. HEADER =================

    private void taoHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Color.WHITE);

        header.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0,
                new Color(210, 215, 220)
        ));

        header.setPreferredSize(new Dimension(getWidth(), 45));

        // Ben trai
        JPanel trai = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        trai.setOpaque(false);

        JLabel logo = new JLabel("XIU");
        logo.setFont(new Font("Arial", Font.BOLD, 18));
        logo.setForeground(new Color(12, 68, 136));

        lblTieuDeTrang = new JLabel("Trang chủ");
        lblTieuDeTrang.setFont(new Font("Arial", Font.PLAIN, 15));
        lblTieuDeTrang.setForeground(new Color(80, 90, 100));

        trai.add(logo);
        trai.add(lblTieuDeTrang);

        // Ben phai
        JLabel user = new JLabel(tenNhanVien + " | " + chucVu);

        user.setFont(new Font("Arial", Font.BOLD, 13));
        user.setForeground(new Color(12, 68, 136));

        JPanel phai = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 12)
        );

        phai.setOpaque(false);
        phai.add(user);

        header.add(trai, BorderLayout.WEST);
        header.add(phai, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // ================= 4. NOI DUNG CHINH =================

    private void taoNoiDung() {

        cardLayout = new CardLayout();
        panelNoiDung = new JPanel(cardLayout);

        panelNoiDung.setBackground(new Color(240, 243, 246));

        // Trang chu
        panelNoiDung.add(
                taoManHinhTrangChu(),
                "TRANG_CHU"
        );

        // Danh muc
        panelNoiDung.add(new NhanVienGUI(), "NHAN_VIEN");
        panelNoiDung.add(new ChucVuGUI(), "CHUC_VU");
        panelNoiDung.add(new TaiKhoanNhanVienGUI(), "TAI_KHOAN");
        panelNoiDung.add(new KhachHangGUI(), "KHACH_HANG");
        panelNoiDung.add(new NhaCungCapGUI(), "NHA_CUNG_CAP");
        panelNoiDung.add(new SanPhamGUI(), "SAN_PHAM");
        panelNoiDung.add(new CaLamViecGUI(), "CA_LAM_VIEC");
        panelNoiDung.add(new KhuyenMaiGUI(), "KHUYEN_MAI");

        // Xu ly
        panelNoiDung.add(
                new BanHangGUI(nhanVienDangNhap),
                "BAN_HANG"
        );

        panelNoiDung.add(new PhieuDatHangGUI(), "PHIEU_DAT_HANG");
        panelNoiDung.add(new HoaDonGUI(), "HOA_DON");
        panelNoiDung.add(new BaoHanhGUI(nhanVienDangNhap), "BAO_HANH");
        panelNoiDung.add(new NhapKhoGUI(nhanVienDangNhap), "NHAP_KHO");
        panelNoiDung.add(new PhanCaGUI(), "PHAN_CA");

        // Tim kiem
        panelNoiDung.add(
                new TimKiemSanPhamGUI(),
                "TIM_KIEM_SAN_PHAM"
        );

        panelNoiDung.add(
                new TimKiemHoaDonGUI(),
                "TIM_KIEM_HOA_DON"
        );

        panelNoiDung.add(
                new LichSuMuaHangGUI(),
                "LICH_SU_MUA_HANG"
        );

        panelNoiDung.add(
                new LichLamViecGUI(),
                "LICH_LAM_VIEC"
        );

        // Bao bieu
        panelNoiDung.add(
                new ThongKeGUI(),
                "THONG_KE"
        );

        add(panelNoiDung, BorderLayout.CENTER);

        taiLaiTrangChu();
        cardLayout.show(panelNoiDung, "TRANG_CHU");
    }

    // ================= 5. GIAO DIEN TRANG CHU =================

    private JPanel taoManHinhTrangChu() {

        JPanel panel = new JPanel(
                new BorderLayout(15, 15)
        );

        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        // Tieu de
        JLabel title = new JLabel("Tổng quan hoạt động");

        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(20, 40, 70));

        panel.add(title, BorderLayout.NORTH);

        // Cac the thong ke (bam vao the de mo trang tuong ung)
        JPanel cards = new JPanel(
                new GridLayout(2, 4, 15, 15)
        );

        cards.setOpaque(false);

        // {ten the, card dich, tieu de trang dich}
        String[][] dsThe = {
            {"Doanh thu hôm nay", "HOA_DON", "Hóa đơn"},
            {"Đơn hàng hôm nay", "HOA_DON", "Hóa đơn"},
            {"Tổng khách hàng", "KHACH_HANG", "Quản lý khách hàng"},
            {"Sản phẩm sắp hết (<" + TrangChuBUS.NGUONG_SAP_HET + ")",
                "SAN_PHAM", "Quản lý sản phẩm"},
            {"Phiếu đặt hàng chờ xác nhận", "PHIEU_DAT_HANG", "Phiếu đặt hàng"},
            {"Phiếu nhập kho chờ duyệt", "NHAP_KHO", "Quản lý nhập kho"},
            {"Phiếu bảo hành đang xử lý", "BAO_HANH", "Quản lý bảo hành"},
            {"Khách hàng VIP", "KHACH_HANG", "Quản lý khách hàng"}
        };

        for (String[] the : dsThe) {
            cards.add(taoTheThongKe(the[0], the[1], the[2]));
        }

        panel.add(cards, BorderLayout.CENTER);

        // Khu vuc bieu do
        JPanel bottom = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        bottom.setOpaque(false);
        bottom.setPreferredSize(new Dimension(getWidth(), 280));

        khungDoanhThuThang = taoOTrangChu("Doanh thu theo tháng (triệu đồng)");
        khungTopSanPham = taoOTrangChu("Top sản phẩm bán chạy");

        bottom.add(khungDoanhThuThang);
        bottom.add(khungTopSanPham);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // Tao 1 the thong ke; bam vao the se chuyen toi trang lien quan
    private JPanel taoTheThongKe(String ten, String card, String tieuDe) {

        JPanel the = new JPanel(new BorderLayout());

        the.setBackground(Color.WHITE);

        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 230)
                ),
                new EmptyBorder(12, 15, 12, 15)
        ));

        JLabel label = new JLabel(ten);

        label.setForeground(new Color(110, 120, 130));
        label.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel value = new JLabel("0");

        value.setFont(new Font("Arial", Font.BOLD, 22));
        value.setForeground(new Color(20, 30, 40));

        the.add(label, BorderLayout.NORTH);
        the.add(value, BorderLayout.CENTER);

        giaTriThe.put(ten, value);

        the.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        the.setToolTipText("Bấm để mở: " + tieuDe);
        the.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                chuyenManHinh(card, tieuDe);
            }
        });

        return the;
    }

    // ================= NAP SO LIEU TRANG CHU =================

    // Doc lai CSDL (qua BUS) va do vao cac the + 2 bieu do
    public void taiLaiTrangChu() {

        TrangChuBUS.SoLieu sl = trangChuBUS.taiSoLieu();

        datGiaTri("Doanh thu hôm nay",
                String.format("%,.0fđ", sl.doanhThuHomNay));
        datGiaTri("Đơn hàng hôm nay", String.valueOf(sl.donHangHomNay));
        datGiaTri("Tổng khách hàng", String.valueOf(sl.tongKhachHang));
        datGiaTri("Sản phẩm sắp hết (<" + TrangChuBUS.NGUONG_SAP_HET + ")",
                String.valueOf(sl.sanPhamSapHet));
        datGiaTri("Phiếu đặt hàng chờ xác nhận",
                String.valueOf(sl.phieuDatChoXacNhan));
        datGiaTri("Phiếu nhập kho chờ duyệt",
                String.valueOf(sl.phieuNhapChoDuyet));
        datGiaTri("Phiếu bảo hành đang xử lý",
                String.valueOf(sl.phieuBaoHanhDangXuLy));
        datGiaTri("Khách hàng VIP", String.valueOf(sl.khachHangVip));

        capNhatBieuDoDoanhThu(sl);
        capNhatBieuDoTopSanPham(sl);
    }

    private void datGiaTri(String ten, String giaTri) {
        JLabel lbl = giaTriThe.get(ten);
        if (lbl != null) {
            lbl.setText(giaTri);
        }
    }

    private void capNhatBieuDoDoanhThu(TrangChuBUS.SoLieu sl) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        boolean coDuLieu = false;

        for (int i = 0; i < 12; i++) {
            double trieu = sl.doanhThuThang[i] / 1_000_000.0;
            if (trieu > 0) {
                coDuLieu = true;
            }
            dataset.addValue(trieu, "Doanh thu", "T" + (i + 1));
        }

        if (!coDuLieu) {
            thayNoiDungO(khungDoanhThuThang, null);
            return;
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "", "Năm " + sl.nam, "Triệu đồng", dataset,
                PlotOrientation.VERTICAL, false, true, false);

        thayNoiDungO(khungDoanhThuThang, new ChartPanel(chart));
    }

    private void capNhatBieuDoTopSanPham(TrangChuBUS.SoLieu sl) {

        if (sl.topSanPham.isEmpty()) {
            thayNoiDungO(khungTopSanPham, null);
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (Object[] dong : sl.topSanPham) {
            dataset.addValue((Integer) dong[1], "Đã bán", (String) dong[0]);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "", "", "Số lượng đã bán", dataset,
                PlotOrientation.HORIZONTAL, false, true, false);

        thayNoiDungO(khungTopSanPham, new ChartPanel(chart));
    }

    // Thay phan noi dung (CENTER) cua o bieu do; noiDung = null -> "Chua co du lieu"
    private void thayNoiDungO(JPanel o, JComponent noiDung) {

        BorderLayout bl = (BorderLayout) o.getLayout();
        Component cu = bl.getLayoutComponent(BorderLayout.CENTER);

        if (cu != null) {
            o.remove(cu);
        }

        if (noiDung == null) {
            JLabel trong = new JLabel("Chưa có dữ liệu", JLabel.CENTER);
            trong.setFont(new Font("Arial", Font.BOLD, 12));
            noiDung = trong;
        }

        o.add(noiDung, BorderLayout.CENTER);
        o.revalidate();
        o.repaint();
    }

    // ================= 6. CAC O BIEU DO =================

    private JPanel taoOTrangChu(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createLineBorder(
                new Color(220, 225, 230)
        ));

        JLabel label = new JLabel("   " + title);

        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setBorder(new EmptyBorder(10, 0, 10, 0));

        panel.add(label, BorderLayout.NORTH);

        JLabel noiDung = new JLabel(
                "Chưa có dữ liệu",
                JLabel.CENTER
        );

        noiDung.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(noiDung, BorderLayout.CENTER);

        return panel;
    }

    // ================= 7. THANH TRANG THAI =================

    private void taoThanhTrangThai() {

        JPanel status = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        status.setBackground(new Color(240, 240, 240));

        status.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0,
                new Color(210, 215, 220)
        ));

        JLabel label = new JLabel(
                "Tài khoản: " + tenNhanVien
                + "  |  Phím tắt: Ctrl+số/chữ theo từng mục menu, "
                + "Alt+chữ gạch chân để mở nhóm"
        );

        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(new Color(100, 100, 100));

        status.add(label);

        add(status, BorderLayout.SOUTH);
    }
}
