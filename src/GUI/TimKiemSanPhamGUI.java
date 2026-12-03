package GUI;

import DAO.SanPhamDAO;
import ENTITY.SanPham;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class TimKiemSanPhamGUI extends JPanel {
    private static final String CHON_TRANG_THAI = "Chọn trạng thái";
    private static final String TAT_CA_TRANG_THAI = "Tất cả trạng thái";

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private DefaultTableModel modelSP;
    private JTable tblSP;
    private TableRowSorter<DefaultTableModel> sorterSP;
    private JTextField txtTuKhoa;
    private JComboBox<String> cboLocTrangThai;
    private List<SanPham> danhSachGoc = new ArrayList<>();

    public TimKiemSanPhamGUI() {
        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        JLabel lblTieuDe = new JLabel("Tìm kiếm và tra cứu sản phẩm nâng cao");
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 20));
        lblTieuDe.setForeground(new Color(20, 40, 70));
        top.add(lblTieuDe, BorderLayout.NORTH);

        // Thanh điều kiện tìm kiếm và lọc
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFilter.setOpaque(false);

        txtTuKhoa = new JTextField(22);
        txtTuKhoa.setPreferredSize(new Dimension(220, 32));

        cboLocTrangThai = new JComboBox<>(new String[]{
                CHON_TRANG_THAI, TAT_CA_TRANG_THAI, "Sản phẩm mới", "Đang bán", "Hết hàng", "Tạm ngưng"
        });

        pnlFilter.add(new JLabel("Từ khóa (Mã/Tên/NCC/Nơi SX):"));
        pnlFilter.add(txtTuKhoa);
        pnlFilter.add(new JLabel("Trạng thái:"));
        pnlFilter.add(cboLocTrangThai);

        top.add(pnlFilter, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        modelSP = new DefaultTableModel(new Object[]{
                "Mã SP", "Tên sản phẩm", "Nhà cung cấp", "Nơi sản xuất", "Giá bán (VNĐ)", "Tồn kho", "Bảo hành", "Trạng thái"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSP = new JTable(modelSP);
        tblSP.setRowHeight(28);
        cauHinhSapXepBang();
        add(new JScrollPane(tblSP), BorderLayout.CENTER);

        // Lắng nghe sự kiện tìm kiếm thời gian thực (Real-time search)
        txtTuKhoa.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                thucHienTimKiem();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                thucHienTimKiem();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                thucHienTimKiem();
            }
        });

        cboLocTrangThai.addActionListener(e -> thucHienTimKiem());

        // Tự động tải lại dữ liệu khi mở màn hình Tìm kiếm sản phẩm
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                taiDuLieu();
            }
        });

        taiDuLieu();
    }

    private void cauHinhSapXepBang() {
        sorterSP = new TableRowSorter<>(modelSP);
        tblSP.setRowSorter(sorterSP);

        // Cột 0: Mã SP -> sắp xếp theo phần số (SP01 -> SP05 -> SP006 -> SP1005)
        sorterSP.setComparator(0, Comparator.comparingInt(TimKiemSanPhamGUI::laySoThuTuMaSP)
                .thenComparing(o -> o == null ? "" : o.toString()));

        // Cột 4: Giá bán (VNĐ) -> sắp xếp theo giá trị số thực tế (đã format dấu phẩy)
        NumberFormat nf = NumberFormat.getInstance(Locale.US);
        sorterSP.setComparator(4, (a, b) -> Double.compare(chuyenSangSo(a, nf), chuyenSangSo(b, nf)));

        // Cột 5: Tồn kho -> sắp xếp theo số nguyên
        sorterSP.setComparator(5, Comparator.comparingInt(o -> (int) chuyenSangSo(o, nf)));

        // Mặc định sắp xếp tăng dần theo Mã SP khi có dữ liệu hiển thị
        List<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(0, SortOrder.ASCENDING));
        sorterSP.setSortKeys(sortKeys);
    }

    private static int laySoThuTuMaSP(Object val) {
        if (val == null) return Integer.MAX_VALUE;
        String digits = val.toString().replaceAll("\\D+", "");
        if (digits.isEmpty()) return Integer.MAX_VALUE;
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private static double chuyenSangSo(Object val, NumberFormat nf) {
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        String s = val.toString().trim();
        if (s.isEmpty()) return 0.0;
        try {
            return nf.parse(s).doubleValue();
        } catch (ParseException e) {
            try {
                return Double.parseDouble(s.replace(",", "").replace(".", ""));
            } catch (NumberFormatException ex) {
                return 0.0;
            }
        }
    }

    private void taiDuLieu() {
        danhSachGoc = sanPhamDAO.getAll();
        danhSachGoc.sort(Comparator.comparingInt((SanPham sp) -> laySoThuTuMaSP(sp != null ? sp.getMaSanPham() : null))
                .thenComparing(sp -> (sp != null && sp.getMaSanPham() != null) ? sp.getMaSanPham() : ""));
        thucHienTimKiem();
    }

    private void hienThiDanhSach(List<SanPham> list) {
        modelSP.setRowCount(0);
        for (SanPham sp : list) {
            String tenNCC = (sp.getMaNCC() != null) ? sp.getMaNCC().getTenNCC() : "";
            String noiSX = (sp.getNoiSanXuat() != null) ? sp.getNoiSanXuat() : "";
            modelSP.addRow(new Object[]{
                    sp.getMaSanPham(),
                    sp.getTenSanPham(),
                    tenNCC,
                    noiSX,
                    String.format("%,.0f", sp.getGiaBan()),
                    sp.getSoLuongTon(),
                    sp.getThoiHanBaoHanh(),
                    sp.getTrangThai() != null ? sp.getTrangThai().getMoTa() : ""
            });
        }
    }

    private void thucHienTimKiem() {
        String tuKhoa = txtTuKhoa.getText().trim().toLowerCase();
        String trangThaiChon = (String) cboLocTrangThai.getSelectedItem();
        boolean dangChonMacDinh = trangThaiChon == null || CHON_TRANG_THAI.equals(trangThaiChon);

        // Đang ở "Chọn trạng thái" và chưa gõ từ khóa -> không hiển thị gì
        if (dangChonMacDinh && tuKhoa.isEmpty()) {
            modelSP.setRowCount(0);
            return;
        }

        List<SanPham> ketQua = new ArrayList<>();
        for (SanPham sp : danhSachGoc) {
            String maSP = sp.getMaSanPham() != null ? sp.getMaSanPham() : "";
            String tenSP = sp.getTenSanPham() != null ? sp.getTenSanPham() : "";
            String tenNCC = (sp.getMaNCC() != null && sp.getMaNCC().getTenNCC() != null) ? sp.getMaNCC().getTenNCC() : "";
            String noiSX = (sp.getNoiSanXuat() != null) ? sp.getNoiSanXuat() : "";
            String thongTin = (maSP + " " + tenSP + " " + tenNCC + " " + noiSX).toLowerCase();

            boolean thoaManTuKhoa = tuKhoa.isEmpty() || thongTin.contains(tuKhoa);
            boolean thoaManTrangThai = dangChonMacDinh
                    || TAT_CA_TRANG_THAI.equals(trangThaiChon)
                    || (sp.getTrangThai() != null && sp.getTrangThai().getMoTa().equalsIgnoreCase(trangThaiChon));

            if (thoaManTuKhoa && thoaManTrangThai) {
                ketQua.add(sp);
            }
        }
        hienThiDanhSach(ketQua);
    }
}