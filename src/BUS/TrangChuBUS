package BUS;

import CONNECTDB.ConnectDB;
import ENTITY.ChiTietHoaDon;
import ENTITY.HoaDon;
import ENTITY.KhachHang;
import ENTITY.PhieuBaoHanh;
import ENTITY.PhieuNhapKho;
import ENTITY.SanPham;
import ENUM.TrangThaiHoaDon;
import ENUM.TrangThaiPhieuBaoHanh;
import ENUM.TrangThaiPhieuNhapKho;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tong hop so lieu cho trang chu.
 * Khong tu viet lai dieu kien trang thai bang SQL: moi so lieu deu di qua cac BUS/DAO
 * ma cac trang khac dang dung (HoaDonBUS, SanPhamBUS, ...), nen trang chu va trang chi tiet
 * luon cho cung mot ket qua. Cach tinh tien dung BanHangBUS giong man hinh Hoa don.
 */
public class TrangChuBUS {

    /** Ngưỡng "sắp hết hàng" hiển thị trên thẻ. */
    public static final int NGUONG_SAP_HET = 10;
    /** Số sản phẩm hiển thị ở biểu đồ top bán chạy. */
    public static final int SO_SP_TOP = 5;

    /** Gói toàn bộ số liệu của trang chủ. */
    public static class SoLieu {
        public double doanhThuHomNay;
        public int donHangHomNay;
        public int tongKhachHang;
        public int sanPhamSapHet;
        public int phieuDatChoXacNhan;
        public int phieuNhapChoDuyet;
        public int phieuBaoHanhDangXuLy;
        public int khachHangVip;
        /** Doanh thu 12 tháng của năm hiện tại, đơn vị đồng. */
        public double[] doanhThuThang = new double[12];
        /** Mỗi phần tử: {String tenSanPham, Integer soLuongDaBan}, giảm dần. */
        public List<Object[]> topSanPham = new ArrayList<>();
        public int nam;
    }

    private static class DongChiTiet {
        String maSanPham;
        ChiTietHoaDon ct;
    }

    public SoLieu taiSoLieu() {
        LocalDate homNay = LocalDate.now();
        SoLieu s = new SoLieu();
        s.nam = homNay.getYear();

        tinhHoaDon(s, homNay);
        tinhKhachHang(s);
        tinhSanPham(s);
        tinhPhieu(s);
        return s;
    }

    // ---------------- Hoa don: doanh thu, don hang, top san pham ----------------

    private void tinhHoaDon(SoLieu s, LocalDate homNay) {
        // Doc xong chi tiet hoa don truoc khi goi cac DAO khac (cac DAO dong chung 1 ket noi).
        Map<String, List<DongChiTiet>> chiTiet = docChiTietHoaDon();
        List<HoaDon> dsHoaDon = new HoaDonBUS().getAll();
        Map<String, Integer> daBan = new HashMap<>();

        if (dsHoaDon != null) {
            for (HoaDon hd : dsHoaDon) {
                if (hd == null || hd.getNgayLap() == null) continue;
                LocalDate ngay = hd.getNgayLap().toLocalDate();

                // "Đơn hàng hôm nay": mọi hóa đơn lập trong ngày (kể cả chờ thanh toán).
                if (ngay.equals(homNay)) s.donHangHomNay++;

                // Doanh thu chỉ tính hóa đơn đã thanh toán.
                if (hd.getTrangThai() != TrangThaiHoaDon.DA_THANH_TOAN) continue;

                List<DongChiTiet> dong = chiTiet.getOrDefault(hd.getMaHoaDon(), Collections.emptyList());
                double tong = 0;
                for (DongChiTiet d : dong) {
                    tong += BanHangBUS.tinhThanhTien(d.ct);
                    daBan.merge(d.maSanPham, d.ct.getSoLuong(), Integer::sum);
                }
                double thanhToan = Math.max(0, tong - BanHangBUS.tinhTienGiam(hd.getMaKhuyenMai(), tong));

                if (ngay.equals(homNay)) s.doanhThuHomNay += thanhToan;
                if (ngay.getYear() == s.nam) s.doanhThuThang[ngay.getMonthValue() - 1] += thanhToan;
            }
        }

        // Top san pham ban chay
        Map<String, String> tenSP = new HashMap<>();
        List<SanPham> dsSP = new SanPhamBUS().getAll();
        if (dsSP != null) {
            for (SanPham sp : dsSP) tenSP.put(sp.getMaSanPham(), sp.getTenSanPham());
        }
        List<Map.Entry<String, Integer>> xepHang = new ArrayList<>(daBan.entrySet());
        xepHang.sort((a, b) -> b.getValue() - a.getValue());
        for (int i = 0; i < Math.min(SO_SP_TOP, xepHang.size()); i++) {
            String ma = xepHang.get(i).getKey();
            s.topSanPham.add(new Object[]{tenSP.getOrDefault(ma, ma), xepHang.get(i).getValue()});
        }
    }

    private Map<String, List<DongChiTiet>> docChiTietHoaDon() {
        Map<String, List<DongChiTiet>> map = new HashMap<>();
        String sql = "SELECT maHoaDon, maSanPham, soLuong, donGia, thueVAT FROM ChiTietHoaDon";
        try (PreparedStatement ps = ConnectDB.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DongChiTiet d = new DongChiTiet();
                d.maSanPham = rs.getString("maSanPham");
                d.ct = new ChiTietHoaDon();
                d.ct.setSoLuong(rs.getInt("soLuong"));
                d.ct.setDonGia(rs.getDouble("donGia"));
                d.ct.setThueVAT((float) rs.getDouble("thueVAT"));
                map.computeIfAbsent(rs.getString("maHoaDon"), k -> new ArrayList<>()).add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    // ---------------- Khach hang ----------------

    private void tinhKhachHang(SoLieu s) {
        List<KhachHang> ds = new KhachHangBUS().getAll();
        if (ds == null) return;
        s.tongKhachHang = ds.size();
        for (KhachHang kh : ds) {
            String loai = kh.getLoaiKH();
            if (loai != null && loai.toLowerCase().contains("vip")) s.khachHangVip++;
        }
    }

    // ---------------- San pham ----------------

    private void tinhSanPham(SoLieu s) {
        SanPhamBUS bus = new SanPhamBUS();
        List<SanPham> ds = bus.getAll();
        if (ds == null) return;
        for (SanPham sp : ds) {
            if (bus.sapHetHang(sp, NGUONG_SAP_HET)) s.sanPhamSapHet++;
        }
    }

    // ---------------- Cac loai phieu ----------------

    private void tinhPhieu(SoLieu s) {
        s.phieuDatChoXacNhan = new PhieuDatHangBUS().getDanhSachChoXuLy().size();

        List<PhieuNhapKho> dsNhap = new PhieuNhapKhoBUS().getAll();
        if (dsNhap != null) {
            for (PhieuNhapKho p : dsNhap) {
                if (p.getTrangThai() == TrangThaiPhieuNhapKho.CHO_XAC_NHAN) s.phieuNhapChoDuyet++;
            }
        }

        List<PhieuBaoHanh> dsBaoHanh = new PhieuBaoHanhBUS().getAll();
        if (dsBaoHanh != null) {
            for (PhieuBaoHanh p : dsBaoHanh) {
                TrangThaiPhieuBaoHanh tt = p.getTrangThai();
                if (tt != TrangThaiPhieuBaoHanh.HOAN_TAT && tt != TrangThaiPhieuBaoHanh.DA_HUY) {
                    s.phieuBaoHanhDangXuLy++;
                }
            }
        }
    }
}
