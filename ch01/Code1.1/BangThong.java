import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * CODE BO SUNG cua giao trinh (Chuong I), khong thuoc bo code mau Code01-Code15.
 *
 * Bai chia se video: phim dung luong S megabyte, xem het trong T phut, duong
 * truyen cua may chu co bang thong B Mbps. Tinh:
 *   (1) thoi gian tai tron phim;
 *   (2) so nguoi xem cung luc toi da ma khong giat;
 *   (3) so luot xem toi da trong mot ngay, theo HAI cach hieu de bai.
 * Gia dinh: bo qua tieu de giao thuc; 1 Mbps = 10^6 bit/s; 1 MB = 10^6 byte
 * (quy uoc thap phan) hoac 2^20 byte (quy uoc nhi phan), in ca hai.
 *
 * Chay: java BangThong [MB] [phut] [Mbps]   mac dinh 5 5 1
 *       java BangThong --tex                ghi so-bangthong.tex cho sach
 */
public class BangThong {

    static final long GIAY_MOT_NGAY = 24L * 60 * 60;
    static final long MB_THAP_PHAN = 1_000_000L;
    static final long MB_NHI_PHAN = 1L << 20;

    //@giaiA
    // lam tron xuong, chiu sai so dau phay dong (7.4999999 van la 7)
    static long sanXuong(double x) {
        return (long) Math.floor(x + 1e-9);
    }

    // dung luong phim (bit); heSo: so byte cua mot MB
    static double bitCuaPhim(double mb, long heSo) {
        return mb * heSo * 8;
    }

    // (1) thoi gian tai tron phim (giay); Mbps luon la 10^6 bit/s
    static double thoiGianTai(double bit, double mbps) {
        return bit / (mbps * 1_000_000);
    }

    // toc do toi thieu de xem khong giat (bit/s)
    static double tocDoPhim(double bit, double phut) {
        return bit / (phut * 60);
    }

    // (2) so nguoi xem cung luc: lam tron XUONG, nua luong la giat
    static long nguoiCungLuc(double mbps, double tocDo) {
        return sanXuong(mbps * 1_000_000 / tocDo);
    }

    // (3a) lan luot tung nguoi, moi nguoi tai tron voi ca duong truyen
    static long luotTaiTron(double giayTai) {
        return sanXuong(GIAY_MOT_NGAY / giayTai);
    }

    // (3b) phat luong: moi luot giu mot kenh suot T phut
    static long luotPhatLuong(long cungLuc, double phut) {
        return cungLuc * sanXuong(GIAY_MOT_NGAY / (phut * 60));
    }
    //@giaiB

    /** Ket qua cua mot quy uoc MB. */
    static final class KetQua {
        final double bit, tai, tocDo, tiSo;
        final long cungLuc, luotA, luotB, khe;

        KetQua(double mb, double phut, double mbps, long heSo) {
            bit = bitCuaPhim(mb, heSo);
            tai = thoiGianTai(bit, mbps);
            tocDo = tocDoPhim(bit, phut);
            tiSo = mbps * 1_000_000 / tocDo;
            cungLuc = nguoiCungLuc(mbps, tocDo);
            luotA = luotTaiTron(tai);
            luotB = luotPhatLuong(cungLuc, phut);
            khe = sanXuong(GIAY_MOT_NGAY / (phut * 60));
        }

        void in(String ten) {
            System.out.printf(Locale.ROOT, "== quy uoc %s%n", ten);
            System.out.printf(Locale.ROOT, "dung luong       = %.0f bit%n", bit);
            System.out.printf(Locale.ROOT, "(1) thoi gian tai = %.2f s%n", tai);
            System.out.printf(Locale.ROOT, "toc do phim      = %.1f kbit/s%n",
                    tocDo / 1000);
            System.out.printf(Locale.ROOT, "(2) cung luc      = %d nguoi"
                    + " (ti so %.3f)%n", cungLuc, tiSo);
            System.out.printf(Locale.ROOT, "(3a) tai tron     = %d luot/ngay%n",
                    luotA);
            System.out.printf(Locale.ROOT, "(3b) phat luong   = %d luot/ngay"
                    + " (%d khe x %d kenh)%n", luotB, khe, cungLuc);
        }
    }

    static String n(double x, int le) {
        return "\\num{" + String.format(Locale.ROOT, "%." + le + "f", x) + "}";
    }

    static String lenh(String ten, String giaTri) {
        return "\\newcommand{\\" + ten + "}{" + giaTri + "}%\n";
    }

    public static void main(String[] args) throws IOException {
        boolean tex = args.length > 0 && args[0].equals("--tex");
        int k = tex ? 1 : 0;
        double mb = args.length > k ? Double.parseDouble(args[k]) : 5;
        double phut = args.length > k + 1 ? Double.parseDouble(args[k + 1]) : 5;
        double mbps = args.length > k + 2 ? Double.parseDouble(args[k + 2]) : 1;
        System.out.printf(Locale.ROOT, "phim %.1f MB, xem %.1f phut, duong %.2f Mbps%n",
                mb, phut, mbps);

        KetQua tp = new KetQua(mb, phut, mbps, MB_THAP_PHAN);
        KetQua np = new KetQua(mb, phut, mbps, MB_NHI_PHAN);
        tp.in("thap phan (1 MB = 10^6 byte)");
        np.in("nhi phan (1 MB = 2^20 byte)");

        if (!tex) {
            return;
        }
        // phep tu kiem: doi chieu voi loi giai tinh tay cua bai mac dinh
        boolean dat = mb == 5 && phut == 5 && mbps == 1
                && Math.abs(tp.tai - 40.0) < 1e-9 && tp.cungLuc == 7
                && tp.luotA == 2160 && tp.luotB == 2016 && np.cungLuc == 7;
        System.out.println("kiem tinh tay (40 s, 7 nguoi, 2160 va 2016 luot): "
                + (dat ? "DAT" : "HONG"));
        if (!dat) {
            System.exit(1);
        }
        double dungK = tp.cungLuc * tp.tocDo / 1000;
        StringBuilder s = new StringBuilder();
        s.append("% sinh boi code/ch01/BangThong.java --tex, KHONG sua tay\n");
        s.append(lenh("bwDungLuong", n(mb, 0)));
        s.append(lenh("bwPhut", n(phut, 0)));
        s.append(lenh("bwBangThong", n(mbps, 0)));
        s.append(lenh("bwBangThongBit", n(mbps * 1_000_000, 0)));
        s.append(lenh("bwGiayXem", n(phut * 60, 0)));
        s.append(lenh("bwByte", n(mb * MB_THAP_PHAN, 0)));
        s.append(lenh("bwBit", n(tp.bit, 0)));
        s.append(lenh("bwTai", n(tp.tai, 0)));
        s.append(lenh("bwTocDo", n(tp.tocDo, 0)));
        s.append(lenh("bwTocDoK", n(tp.tocDo / 1000, 1)));
        s.append(lenh("bwTiSo", n(tp.tiSo, 1)));
        s.append(lenh("bwCungLuc", n(tp.cungLuc, 0)));
        s.append(lenh("bwDungK", n(dungK, 1)));
        s.append(lenh("bwDuK", n(mbps * 1000 - dungK, 1)));
        s.append(lenh("bwPhanTram", n(100 * dungK / (mbps * 1000), 1)));
        s.append(lenh("bwNgay", n(GIAY_MOT_NGAY, 0)));
        s.append(lenh("bwKhe", n(tp.khe, 0)));
        s.append(lenh("bwLuotA", n(tp.luotA, 0)));
        s.append(lenh("bwLuotB", n(tp.luotB, 0)));
        s.append(lenh("bwChenh", n(tp.luotA - tp.luotB, 0)));
        s.append(lenh("bwByteNP", n(mb * MB_NHI_PHAN, 0)));
        s.append(lenh("bwBitNP", n(np.bit, 0)));
        s.append(lenh("bwTaiNP", n(np.tai, 2)));
        s.append(lenh("bwTocDoKNP", n(np.tocDo / 1000, 1)));
        s.append(lenh("bwTiSoNP", n(np.tiSo, 2)));
        s.append(lenh("bwCungLucNP", n(np.cungLuc, 0)));
        s.append(lenh("bwLuotANP", n(np.luotA, 0)));
        s.append(lenh("bwLuotBNP", n(np.luotB, 0)));
        s.append(lenh("bwLechNP", n(100 * (np.tai / tp.tai - 1), 1)));
        s.append(lenh("bwNguoiHai", n(nguoiCungLuc(2, tp.tocDo), 0)));
        // so tho (khong qua \\num) de dung lam toa do trong hinh pgfplots
        s.append(lenh("bwRMbps", String.format(Locale.ROOT, "%.6f",
                tp.tocDo / 1_000_000)));
        Files.writeString(Path.of("so-bangthong.tex"), s.toString(),
                StandardCharsets.UTF_8);
        System.out.println("da ghi so-bangthong.tex");

        // du lieu cho hinh bac thang: so nguoi xem cung luc theo bang thong
        StringBuilder d = new StringBuilder("B nguoi tiso\n");
        for (int i = 0; i <= 210; i++) {
            double b = i * 0.01;
            d.append(String.format(Locale.ROOT, "%.2f %d %.4f%n", b,
                    nguoiCungLuc(b, tp.tocDo), b * 1_000_000 / tp.tocDo));
        }
        Files.writeString(Path.of("bangthong.dat"), d.toString(),
                StandardCharsets.UTF_8);
        System.out.println("da ghi bangthong.dat");
    }
}
