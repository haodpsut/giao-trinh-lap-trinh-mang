import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.zip.CRC32;

/**
 * CODE BO SUNG cua giao trinh (Chuong 2), khong thuoc bo code mau Code01-Code15.
 *
 * Kiem tra loi o tang lien ket du lieu bang bit chan le va khoi chan le:
 *   - bit chan le (quy luat so chan, so le) cho du lieu 7 bit;
 *   - tao, kiem va sua khoi chan le r x c (ke ca hang va cot chan le);
 *   - dem VET CAN cac mau loi lot qua tren khoi nho, doi chieu cong thuc
 *     2^((r-1)(c-1)) truoc khi dung cong thuc cho khoi 4 x 8;
 *   - xac suat phat hien theo hai mo hinh: M1 moi mau loi khac khong dong
 *     kha nang; M2 moi bit loi doc lap voi xac suat p (cong thuc va mo
 *     phong Monte Carlo voi hat gieo co dinh);
 *   - doi chieu voi CRC-32 cua Ethernet.
 *
 * Chay: java ChanLe          in ket qua
 *       java ChanLe --tex    them phep tu kiem, ghi so-chanle.tex,
 *                            bang-*.tex, hinh-khoi.tex va *.dat cho sach
 */
public class ChanLe {

    //@bitA
    // bit chan le theo quy luat SO CHAN: lam tong so bit 1 thanh chan
    static int bitChan(int duLieu) {
        return Integer.bitCount(duLieu) % 2;
    }

    // quy luat SO LE: lam tong so bit 1 thanh le
    static int bitLe(int duLieu) {
        return 1 - bitChan(duLieu);
    }

    // ben gui: 7 bit du lieu, them 1 bit chan le o cuoi, thanh 8 bit
    static int themBitChan(int duLieu7) {
        return (duLieu7 << 1) | bitChan(duLieu7);
    }

    // ben nhan (quy luat so chan): dung khi so bit 1 cua ca 8 bit la chan
    static boolean kiemBitChan(int tu8) {
        return Integer.bitCount(tu8) % 2 == 0;
    }
    //@bitB

    // mat na cac hang le: bit i bat khi hang i co so bit 1 le
    static int hangLe(long k, int r, int c) {
        int m = 0;
        long motHang = (1L << c) - 1;
        for (int i = 0; i < r; i++) {
            if (Long.bitCount(k >> (i * c) & motHang) % 2 == 1) {
                m |= 1 << i;
            }
        }
        return m;
    }

    // mat na cac cot le: bit j bat khi cot j co so bit 1 le
    static int cotLe(long k, int r, int c) {
        int m = 0;
        for (int j = 0; j < c; j++) {
            int s = 0;
            for (int i = 0; i < r; i++) {
                s += (int) (k >> (i * c + j) & 1);
            }
            if (s % 2 == 1) {
                m |= 1 << j;
            }
        }
        return m;
    }

    //@khoiA
    // Khoi r hang x c cot TINH CA hang, cot chan le; o (i, j) la bit i*c+j.
    // Du lieu (r-1) x (c-1) bit; bit du lieu (i, j) la bit i*(c-1)+j.
    static long taoKhoi(long duLieu, int r, int c) {
        long k = 0;
        for (int i = 0; i < r - 1; i++) {
            for (int j = 0; j < c - 1; j++) {
                if ((duLieu >> (i * (c - 1) + j) & 1) == 1) {
                    k ^= 1L << (i * c + j);             // o du lieu
                    k ^= 1L << (i * c + c - 1);         // bit chan le hang i
                    k ^= 1L << ((r - 1) * c + j);       // bit chan le cot j
                    k ^= 1L << ((r - 1) * c + c - 1);   // o goc
                }
            }
        }
        return k;
    }

    // ben nhan: khoi dung khi MOI hang va MOI cot deu chan
    static boolean kiemKhoi(long k, int r, int c) {
        return hangLe(k, r, c) == 0 && cotLe(k, r, c) == 0;
    }

    static final long KHONG_SUA_DUOC = -1;

    // sua: dung MOT hang le va MOT cot le thi dao bit o giao diem
    static long suaKhoi(long k, int r, int c) {
        int h = hangLe(k, r, c);
        int v = cotLe(k, r, c);
        if (h == 0 && v == 0) {
            return k;                         // khong thay loi
        }
        if (Integer.bitCount(h) == 1 && Integer.bitCount(v) == 1) {
            int i = Integer.numberOfTrailingZeros(h);
            int j = Integer.numberOfTrailingZeros(v);
            return k ^ (1L << (i * c + j));   // dao bit giao diem
        }
        return KHONG_SUA_DUOC;                // phat hien, khong sua
    }
    //@khoiB

    //@vetA
    // VET CAN: duyet moi mau loi e tren khoi r x c (2^(r*c) mau).
    // Kiem tra tuyen tinh: khoi k ^ e qua kiem khi va chi khi e qua kiem,
    // nen chi can dem cac mau e ma kiemKhoi(e) dung.
    // Tra ve {so mau lot (ke ca mau 0), loi nho nhat lot, so mau 4 bit lot}
    static long[] vetCan(int r, int c) {
        long lot = 0;
        long bon = 0;
        long nhoNhat = Long.MAX_VALUE;
        long tong = 1L << (r * c);
        for (long e = 0; e < tong; e++) {
            if (kiemKhoi(e, r, c)) {
                lot++;
                int w = Long.bitCount(e);
                if (w > 0 && w < nhoNhat) {
                    nhoNhat = w;
                }
                if (w == 4) {
                    bon++;
                }
            }
        }
        return new long[] {lot, nhoNhat, bon};
    }
    //@vetB

    // phan bo trong so cua cac mau lot qua khoi r x c: a[w] = so mau
    // khac khong, co w bit, ma kiemKhoi khong thay; duyet 2^((r-1)(c-1)) khoi
    static long[] phanBoKhoi(int r, int c) {
        long[] a = new long[r * c + 1];
        int k = (r - 1) * (c - 1);
        for (long d = 0; d < (1L << k); d++) {
            a[Long.bitCount(taoKhoi(d, r, c))]++;
        }
        a[0] = 0;
        return a;
    }

    // phan bo trong so cac mau lot qua bit chan le n bit: moi mau co so bit
    // chan; dem bang cach duyet ca 2^n mau
    static long[] phanBoBit(int n) {
        long[] a = new long[n + 1];
        for (int e = 1; e < (1 << n); e++) {
            if (kiemBitChan(e)) {
                a[Integer.bitCount(e)]++;
            }
        }
        return a;
    }

    static int nhoNhat(long[] a) {
        int w = 1;
        while (a[w] == 0) {
            w++;
        }
        return w;
    }

    static long tong(long[] a) {
        long s = 0;
        for (long x : a) {
            s += x;
        }
        return s;
    }

    // M2: xac suat co it nhat mot bit loi trong n bit
    static double coLoi(int n, double p) {
        return -Math.expm1(n * Math.log1p(-p));
    }

    // M2: xac suat loi xay ra ma LOT QUA, a[w] la so mau lot co w bit
    static double lotM2(long[] a, double p) {
        int n = a.length - 1;
        double s = 0;
        for (int w = 1; w <= n; w++) {
            s += a[w] * Math.pow(p, w) * Math.pow(1 - p, n - w);
        }
        return s;
    }

    // M2, co dieu kien: trong cac lan CO loi, ti le lot qua
    static double lotKhiLoi(long[] a, double p) {
        return lotM2(a, p) / coLoi(a.length - 1, p);
    }

    // M1: moi mau khac khong dong kha nang, ti le lot = so mau lot / (2^n - 1)
    static double lotM1(long[] a) {
        int n = a.length - 1;
        return tong(a) / (Math.pow(2, n) - 1);
    }

    // Monte Carlo theo M2: moi lan thu gieo 32 bit loi doc lap, xac suat p;
    // 8 bit dau dung cho bit chan le, ca 32 bit dung cho khoi 4 x 8
    static long[] monteCarlo(double p, int soLan, long hat) {
        Random rd = new Random(hat);
        long loi8 = 0;
        long lot8 = 0;
        long loi32 = 0;
        long lot32 = 0;
        for (int t = 0; t < soLan; t++) {
            long e = 0;
            for (int b = 0; b < 32; b++) {
                if (rd.nextDouble() < p) {
                    e |= 1L << b;
                }
            }
            long e8 = e & 0xFF;
            if (e8 != 0) {
                loi8++;
                if (Long.bitCount(e8) % 2 == 0) {
                    lot8++;
                }
            }
            if (e != 0) {
                loi32++;
                if (kiemKhoi(e, 4, 8)) {
                    lot32++;
                }
            }
        }
        return new long[] {loi8, lot8, loi32, lot32};
    }

    // CRC-32 cua Ethernet tinh tung bit (dang phan chieu), da thuc 0x04C11DB7
    static long crc32(byte[] du) {
        int crc = 0xFFFFFFFF;
        for (byte b : du) {
            crc ^= b & 0xFF;
            for (int i = 0; i < 8; i++) {
                crc = (crc >>> 1) ^ ((crc & 1) != 0 ? 0xEDB88320 : 0);
            }
        }
        return ~crc & 0xFFFFFFFFL;
    }

    static final int DA_THUC = 0x04C11DB7;   // g(x) bo so hang x^32

    // dem mau loi 2 bit va 3 bit LOT QUA CRC-32 trong khung dai L bit.
    // Loi x^0 + x^a (+ x^b) lot khi va chi khi chia het cho g(x); du[a] la
    // x^a mod g. Moi mau khac chi la mau nay dich di, ma g khong chia het
    // cho x, nen xet mau bat dau tu bit 0 la du.
    static int[] crcLot(int L) {
        int[] du = new int[L];
        du[0] = 1;
        for (int a = 1; a < L; a++) {
            int t = du[a - 1];
            du[a] = (t << 1) ^ (t < 0 ? DA_THUC : 0);
        }
        int hai = 0;
        int ba = 0;
        Set<Integer> daGap = new HashSet<>();
        for (int b = 1; b < L; b++) {
            if (du[b] == 1) {
                hai++;
            }
            if (daGap.contains(du[b] ^ 1)) {
                ba++;
            }
            daGap.add(du[b]);
        }
        return new int[] {hai, ba};
    }

    // chia da thuc modulo 2 tren chuoi bit (vi du nho cho hinh CRC):
    // m la chuoi can chia, g la da thuc sinh bac d = g.length() - 1.
    // Tra ve thanh ghi sau tung buoc XOR; phan tu cuoi la phan du d bit.
    static List<String> chiaBuoc(String m, String g) {
        int d = g.length() - 1;
        char[] r = (m + "0".repeat(d)).toCharArray();
        List<String> ketQua = new ArrayList<>();
        for (int i = 0; i < m.length(); i++) {
            if (r[i] == '1') {
                for (int j = 0; j <= d; j++) {
                    r[i + j] = r[i + j] == g.charAt(j) ? '0' : '1';
                }
                ketQua.add(i + ":" + new String(r));
            }
        }
        ketQua.add(new String(r, m.length(), d));
        return ketQua;
    }

    // phan du khi chia ca chuoi t (khung nhan duoc, da gom phan du) cho g
    static String duKhiNhan(String t, String g) {
        int d = g.length() - 1;
        char[] r = t.toCharArray();
        for (int i = 0; i + d < r.length; i++) {
            if (r[i] == '1') {
                for (int j = 0; j <= d; j++) {
                    r[i + j] = r[i + j] == g.charAt(j) ? '0' : '1';
                }
            }
        }
        return new String(r, r.length - d, d);
    }

    // ---------------------------------------------------------- in, ghi tep
    static long tuChuoi(String s) {
        return Long.parseLong(s, 2);
    }

    static String nhiPhan(long x, int n) {
        StringBuilder s = new StringBuilder(Long.toBinaryString(x));
        while (s.length() < n) {
            s.insert(0, '0');
        }
        return s.toString();
    }

    // n o dau cua mot hang trong khoi, doc tu cot 1 (bit thap) sang phai
    static String nhiPhanHang(long hang, int n) {
        StringBuilder s = new StringBuilder();
        for (int j = 0; j < n; j++) {
            s.append(hang >> j & 1);
        }
        return s.toString();
    }

    // so thap phan: khong chia nhom phan le (0,50196 chu khong 0,501.96)
    static String n(double x, int le) {
        return (le >= 4 ? "\\num[group-digits=integer]{" : "\\num{")
                + String.format(Locale.ROOT, "%." + le + "f", x) + "}";
    }

    static String nk(double x) {
        return "\\num{" + String.format(Locale.ROOT, "%.2e", x) + "}";
    }

    static String lenh(String ten, String giaTri) {
        return "\\newcommand{\\" + ten + "}{" + giaTri + "}%\n";
    }

    static long toHop(int n, int k) {
        long s = 1;
        for (int i = 1; i <= k; i++) {
            s = s * (n - k + i) / i;
        }
        return s;
    }

    static boolean dat = true;

    static void kiem(String ten, boolean ok) {
        System.out.println("kiem " + ten + ": " + (ok ? "DAT" : "HONG"));
        dat &= ok;
    }

    static void ghi(String tep, String noiDung) throws IOException {
        Files.writeString(Path.of(tep), noiDung, StandardCharsets.UTF_8);
        System.out.println("da ghi " + tep);
    }

    // khoi du lieu 3 x 7 dung trong hinh (hai hang dau lay tu vi du slide)
    static final String[] HANG = {"1010001", "1101001", "0111010"};

    static long duLieuHinh() {
        long d = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 7; j++) {
                if (HANG[i].charAt(j) == '1') {
                    d |= 1L << (i * 7 + j);
                }
            }
        }
        return d;
    }

    // ve mot khung cua hinh khoi: o (i, j) tai (x0 + 0.5 j, y0 - 0.5 i);
    // k la khoi in so, loi la cac o bi lat tren duong, sua la o bo sua lat,
    // dau la khoi dung de danh dau hang, cot le (coDau = false: khong danh)
    static void veKhoi(StringBuilder s, double x0, double y0, long k,
            long loi, long sua, long dau, boolean coDau) {
        int h = hangLe(dau, 4, 8);
        int v = cotLe(dau, 4, 8);
        for (int j = 0; j < 8; j++) {
            s.append(String.format(Locale.ROOT,
                    "\\node[so] at (%.2f,%.2f) {%d};%n", x0 + j * 0.5,
                    y0 + 0.42, j + 1));
        }
        for (int i = 0; i < 4; i++) {
            s.append(String.format(Locale.ROOT,
                    "\\node[so] at (%.2f,%.2f) {%d};%n", x0 - 0.45,
                    y0 - i * 0.5, i + 1));
            for (int j = 0; j < 8; j++) {
                int o = i * 8 + j;
                int bit = (int) (k >> o & 1);
                boolean chanLe = i == 3 || j == 7;
                String kieu = (sua >> o & 1) == 1 ? "osua"
                        : (loi >> o & 1) == 1 ? "oloi"
                        : chanLe ? "ocl" : "o";
                s.append(String.format(Locale.ROOT,
                        "\\node[%s] at (%.2f,%.2f) {%d};%n", kieu,
                        x0 + j * 0.5, y0 - i * 0.5, bit));
            }
            if (coDau && (h >> i & 1) == 1) {
                s.append(String.format(Locale.ROOT,
                        "\\node[dau, anchor=west] at (%.2f,%.2f) {lẻ};%n",
                        x0 + 7 * 0.5 + 0.3, y0 - i * 0.5));
            }
        }
        for (int j = 0; j < 8; j++) {
            if (coDau && (v >> j & 1) == 1) {
                s.append(String.format(Locale.ROOT,
                        "\\node[dau, anchor=north] at (%.2f,%.2f) {lẻ};%n",
                        x0 + j * 0.5, y0 - 3 * 0.5 - 0.34));
            }
        }
    }

    public static void main(String[] args) throws IOException {
        boolean tex = args.length > 0 && args[0].equals("--tex");

        // (1) bit chan le, du lieu 7 bit -> 8 bit
        long[] a8 = phanBoBit(8);
        System.out.printf(Locale.ROOT, "bit chan le 7+1: %d mau loi, lot %d,"
                + " phat hien %d, M1 phat hien = %.5f%n", 255, tong(a8),
                255 - tong(a8), 1 - lotM1(a8));

        // (2) khoi 4 x 8 (du lieu 3 x 7)
        long[] a32 = phanBoKhoi(4, 8);
        System.out.printf(Locale.ROOT, "khoi 4x8: mau lot khac khong = %d,"
                + " M1 phat hien = %.8f, a4 = %d, a6 = %d, a8 = %d%n",
                tong(a32), 1 - lotM1(a32), a32[4], a32[6], a32[8]);

        // (3) vet can khoi nho
        int[][] coKhoi = {{2, 3}, {3, 3}, {3, 4}, {4, 4}, {4, 5}, {3, 7},
            {4, 6}};
        long[][] ketVet = new long[coKhoi.length][];
        for (int t = 0; t < coKhoi.length; t++) {
            int r = coKhoi[t][0];
            int c = coKhoi[t][1];
            ketVet[t] = vetCan(r, c);
            System.out.printf(Locale.ROOT, "vet can %dx%d: lot %d (cong thuc %d),"
                    + " nho nhat %d bit, 4 bit lot %d (cong thuc %d)%n", r, c,
                    ketVet[t][0], 1L << ((r - 1) * (c - 1)), ketVet[t][1],
                    ketVet[t][2], toHop(r, 2) * toHop(c, 2));
        }

        // (4) loi 1, 2, 3 bit tren khoi 4 x 8 cua hinh: phat hien, sua, sua sai
        long goc = taoKhoi(duLieuHinh(), 4, 8);
        int[] phatHien = new int[4];
        int[] suaDung = new int[4];
        int[] suaSai = new int[4];
        int[] soMau = new int[4];
        for (long e = 1; e < (1L << 32); e = tiepTheo(e)) {
            int w = Long.bitCount(e);
            if (w > 3) {
                break;
            }
            soMau[w]++;
            long nhan = goc ^ e;
            if (!kiemKhoi(nhan, 4, 8)) {
                phatHien[w]++;
            }
            long s = suaKhoi(nhan, 4, 8);
            if (s == goc) {
                suaDung[w]++;
            } else if (s != KHONG_SUA_DUOC) {
                suaSai[w]++;
            }
        }
        for (int w = 1; w <= 3; w++) {
            System.out.printf(Locale.ROOT, "loi %d bit: %d mau, phat hien %d,"
                    + " sua dung %d, sua sai %d%n", w, soMau[w], phatHien[w],
                    suaDung[w], suaSai[w]);
        }

        // (5) M2: cong thuc va Monte Carlo
        double[] cacP = {0.5, 0.2, 0.1, 0.05, 0.01, 0.001};
        int soLan = 1_000_000;
        long[][] mc = new long[cacP.length][];
        for (int t = 0; t < cacP.length; t++) {
            double p = cacP[t];
            mc[t] = monteCarlo(p, soLan, 2026 + t);
            System.out.printf(Locale.ROOT, "p=%.3f: bit lot|loi %.4e (MC %.4e),"
                    + " khoi lot|loi %.4e (MC %.4e)%n", p, lotKhiLoi(a8, p),
                    (double) mc[t][1] / mc[t][0], lotKhiLoi(a32, p),
                    (double) mc[t][3] / mc[t][2]);
        }

        // (6) CRC-32
        byte[] mau = "123456789".getBytes(StandardCharsets.US_ASCII);
        CRC32 thuVien = new CRC32();
        thuVien.update(mau);
        int khungBit = 1518 * 8;
        int[] crcL = crcLot(khungBit);
        System.out.printf(Locale.ROOT, "CRC-32(\"123456789\") = %08X (java.util.zip"
                + " %08X); khung %d bit: lot 2 bit %d, lot 3 bit %d%n",
                crc32(mau), thuVien.getValue(), khungBit, crcL[0], crcL[1]);

        if (!tex) {
            return;
        }

        // ---------------------------------------------------- phep tu kiem
        kiem("128/255 (bit chan le, M1)", tong(a8) == 127
                && Math.abs(1 - lotM1(a8) - 128.0 / 255) < 1e-12);
        String[][] slide = {
            {"0000000", "00000000", "00000001"},
            {"1010001", "10100011", "10100010"},
            {"1101001", "11010010", "11010011"},
            {"1111111", "11111111", "11111110"}};
        boolean okSlide = true;
        for (String[] h : slide) {
            int d = (int) tuChuoi(h[0]);
            okSlide &= nhiPhan(themBitChan(d), 8).equals(h[1])
                    && nhiPhan((d << 1) | bitLe(d), 8).equals(h[2])
                    && kiemBitChan(themBitChan(d));
        }
        // hinh quy trinh: du lieu 1010001, lat 1 bit (vi tri 3) va 2 bit (3, 4)
        int qtGui = themBitChan((int) tuChuoi("1010001"));
        int qtMot = qtGui ^ (1 << (7 - 3));
        int qtHai = qtGui ^ (1 << (7 - 3)) ^ (1 << (7 - 4));
        okSlide &= !kiemBitChan(qtMot) && kiemBitChan(qtHai)
                && kiemBitChan(qtGui);
        kiem("bang vi du cua slide (so chan, so le); hinh quy trinh", okSlide);
        boolean okVet = true;
        for (int t = 0; t < coKhoi.length; t++) {
            int r = coKhoi[t][0];
            int c = coKhoi[t][1];
            okVet &= ketVet[t][0] == 1L << ((r - 1) * (c - 1))
                    && ketVet[t][1] == 4
                    && ketVet[t][2] == toHop(r, 2) * toHop(c, 2);
        }
        kiem("vet can 7 khoi nho khop 2^((r-1)(c-1)), nho nhat 4 bit,"
                + " C(r,2)C(c,2)", okVet);
        kiem("2^21 (khoi 4x8)", tong(a32) + 1 == 1L << 21 && a32[4] == 168
                && nhoNhat(a32) == 4);
        kiem("khoi 4x8: moi loi 1, 2, 3 bit phat hien; 1 bit sua dung;"
                + " 3 bit sua sai = 4 x 168",
                phatHien[1] == 32 && phatHien[2] == 496 && phatHien[3] == 4960
                && suaDung[1] == 32 && suaDung[2] == 0 && suaSai[2] == 0
                && suaSai[3] == 4 * 168);
        kiem("M2 tai p = 1/2 trung M1 (ca hai ma)",
                Math.abs(lotKhiLoi(a8, 0.5) - lotM1(a8)) < 1e-12
                && Math.abs(lotKhiLoi(a32, 0.5) - lotM1(a32)) < 1e-12);
        boolean okMc = true;
        for (int t = 0; t < cacP.length; t++) {
            double[] q = {lotKhiLoi(a8, cacP[t]), lotKhiLoi(a32, cacP[t])};
            long[] loi = {mc[t][0], mc[t][2]};
            long[] lot = {mc[t][1], mc[t][3]};
            for (int m = 0; m < 2; m++) {
                double sigma = Math.sqrt(q[m] * (1 - q[m]) / loi[m]);
                okMc &= Math.abs((double) lot[m] / loi[m] - q[m])
                        <= 4 * sigma + 1e-12;
            }
        }
        kiem("Monte Carlo khop cong thuc M2 trong 4 do lech chuan", okMc);
        kiem("CRC-32 tung bit = java.util.zip = CBF43926",
                crc32(mau) == thuVien.getValue() && crc32(mau) == 0xCBF43926L);
        // vi du CRC nho cua hinh: M = 1101011111, g = 10011 (x^4 + x + 1)
        String vdM = "1101011111";
        String vdG = "10011";
        List<String> vdBuoc = chiaBuoc(vdM, vdG);
        String vdDu = vdBuoc.get(vdBuoc.size() - 1);
        String vdT = vdM + vdDu;
        int vdViTri = 3;
        char[] vdLoiC = vdT.toCharArray();
        vdLoiC[vdViTri] = vdLoiC[vdViTri] == '0' ? '1' : '0';
        String vdLoi = new String(vdLoiC);
        kiem("CRC-32 khong lot loi 2, 3 bit trong khung 1518 byte; vi du"
                + " chia 10011 du 0010, khung nhan du 0000, lat 1 bit du khac 0",
                crcL[0] == 0 && crcL[1] == 0 && vdDu.equals("0010")
                && duKhiNhan(vdT, vdG).equals("0000")
                && !duKhiNhan(vdLoi, vdG).equals("0000"));
        long sua = suaKhoi(goc ^ (1L << (1 * 8 + 3)), 4, 8);
        long chuNhat = (1L << 1) | (1L << 5) | (1L << (2 * 8 + 1))
                | (1L << (2 * 8 + 5));
        // chu L: hang 2 cot 4, hang 2 cot 2, hang 4 cot 2 (bit 11, 9, 25);
        // goc thu tu cua hinh chu nhat la hang 4 cot 4 (bit 27)
        long chuL = (1L << 11) | (1L << 9) | (1L << 25);
        long gocThu4 = 1L << 27;
        long suaL = suaKhoi(goc ^ chuL, 4, 8);
        kiem("vi du trong hinh (sua 1 bit, lot 4 bit, chu L sua sai)",
                sua == goc && kiemKhoi(goc ^ chuNhat, 4, 8)
                && kiemKhoi(goc, 4, 8) && suaL == (goc ^ chuL ^ gocThu4)
                && kiemKhoi(suaL, 4, 8) && suaL != goc);
        if (!dat) {
            System.exit(1);
        }

        // --------------------------------------------------- macro cho sach
        StringBuilder s = new StringBuilder();
        s.append("% sinh boi code/ch02/ChanLe.java --tex, KHONG sua tay\n");
        s.append(lenh("clBitLot", n(tong(a8), 0)));
        s.append(lenh("clBitPhat", n(255 - tong(a8), 0)));
        s.append(lenh("clBitMau", n(255, 0)));
        s.append(lenh("clBitMotTiLe", n(1 - lotM1(a8), 5)));
        s.append(lenh("clBitMotPhanTram", n(100 * (1 - lotM1(a8)), 1)));
        s.append(lenh("clKhoiLot", n(tong(a32) + 1, 0)));
        s.append(lenh("clKhoiLotKhac", n(tong(a32), 0)));
        s.append(lenh("clKhoiMau", n(Math.pow(2, 32) - 1, 0)));
        s.append(lenh("clKhoiMotTiLe", n(1 - lotM1(a32), 6)));
        s.append(lenh("clKhoiMotLot", nk(lotM1(a32))));
        s.append(lenh("clKhoiBon", n(a32[4], 0)));
        s.append(lenh("clKhoiSau", n(a32[6], 0)));
        s.append(lenh("clKhoiTam", n(a32[8], 0)));
        s.append(lenh("clMotBit", n(soMau[1], 0)));
        s.append(lenh("clHaiBit", n(soMau[2], 0)));
        s.append(lenh("clBaBit", n(soMau[3], 0)));
        s.append(lenh("clBaSuaSai", n(suaSai[3], 0)));
        s.append(lenh("clBaSuaSaiPT", n(100.0 * suaSai[3] / soMau[3], 1)));
        s.append(lenh("clMcLan", n(soLan, 0)));
        s.append(lenh("clBitCoLoiPT", n(100 * coLoi(8, 0.01), 1)));
        // p = 0.001 (hang cuoi): so lan khoi co loi va so lan lot trong Monte Carlo
        s.append(lenh("clMcKhoiLoiNghin", n(mc[cacP.length - 1][2], 0)));
        s.append(lenh("clMcKhoiLotNghin", n(mc[cacP.length - 1][3], 0)));
        for (int t = 0; t < cacP.length; t++) {
            String ten = new String[] {"Nua", "HaiPhanMuoi", "MotPhanMuoi",
                "NamPhanTram", "MotPhanTram", "MotPhanNghin"}[t];
            s.append(lenh("clBitPhat" + ten, n(1 - lotKhiLoi(a8, cacP[t]), 5)));
            s.append(lenh("clBitLot" + ten, nk(lotKhiLoi(a8, cacP[t]))));
            s.append(lenh("clKhoiLot" + ten, nk(lotKhiLoi(a32, cacP[t]))));
        }
        s.append(lenh("clCrcMau", String.format(Locale.ROOT, "%08X",
                crc32(mau))));
        s.append(lenh("clCrcKhungBit", n(khungBit, 0)));
        // vi du tinh tay khoi cua hinh: tung hang du lieu, so bit 1, bit hang
        String[] chu = {"A", "B", "C"};
        int tongMot = 0;
        for (int i = 0; i < 3; i++) {
            int soMot = Long.bitCount(tuChuoi(HANG[i]));
            tongMot += soMot;
            s.append(lenh("clVdDuLieu" + chu[i], "\\code{" + HANG[i] + "}"));
            s.append(lenh("clVdSoMot" + chu[i], Integer.toString(soMot)));
            s.append(lenh("clVdChanLe" + chu[i],
                    Long.toString(goc >> (i * 8 + 7) & 1)));
        }
        s.append(lenh("clVdHangCot", "\\code{"
                + nhiPhanHang(goc >> 24, 7) + "}"));
        s.append(lenh("clVdGoc", Long.toString(goc >> 31 & 1)));
        s.append(lenh("clVdTongMot", Integer.toString(tongMot)));
        ghi("so-chanle.tex", s.toString());

        // bang vi du slide: du lieu, so bit 1, byte so chan, byte so le
        StringBuilder b1 = new StringBuilder();
        for (int i = 0; i < slide.length; i++) {
            int d = (int) tuChuoi(slide[i][0]);
            b1.append(String.format(Locale.ROOT,
                    "\\code{%s} & %d & \\code{%s} & \\code{%s}%s%n",
                    slide[i][0], Integer.bitCount(d),
                    nhiPhan(themBitChan(d), 8), nhiPhan((d << 1) | bitLe(d), 8),
                    i < slide.length - 1 ? "\\\\" : ""));
        }
        ghi("bang-vidubit.tex", b1.toString());

        // bang so mau loi theo k: k, C(8,k), ket qua, ti le M1, xac suat M2
        StringBuilder b2 = new StringBuilder();
        for (int k = 0; k <= 8; k++) {
            long c = toHop(8, k);
            String kq = k == 0 ? "không có lỗi"
                    : k % 2 == 1 ? "phát hiện" : "\\textbf{lọt qua}";
            String m1 = k == 0 ? "không tính" : n(100.0 * c / 255, 2);
            double pk = c * Math.pow(0.01, k) * Math.pow(0.99, 8 - k);
            b2.append(String.format(Locale.ROOT, "%d & %d & %s & %s & %s%s%n",
                    k, c, kq, m1, nk(pk), k < 8 ? "\\\\" : ""));
        }
        double coLoi8 = coLoi(8, 0.01);
        b2.insert(b2.length() - 1, "\\\\ \\midrule");
        b2.append(String.format(Locale.ROOT, "\\textbf{1 tới 8} & %d & "
                + "phát hiện %d (%s\\,\\%%), lọt %d & %s & %s (có lỗi)%n",
                255, 255 - tong(a8), n(100 * (1 - lotM1(a8)), 1), tong(a8),
                n(100, 0), nk(coLoi8)));
        ghi("bang-somau.tex", b2.toString());

        // bang vet can
        StringBuilder b3 = new StringBuilder();
        for (int t = 0; t < coKhoi.length; t++) {
            int r = coKhoi[t][0];
            int c = coKhoi[t][1];
            b3.append(String.format(Locale.ROOT,
                    "$%d \\times %d$ & %d & %s & %s & %s & %d & %d & %d\\\\%n",
                    r, c, r * c, n(Math.pow(2, r * c), 0), n(ketVet[t][0], 0),
                    n(Math.pow(2, (r - 1) * (c - 1)), 0), ketVet[t][1],
                    ketVet[t][2], toHop(r, 2) * toHop(c, 2)));
        }
        b3.append(String.format(Locale.ROOT,
                "\\textbf{$4 \\times 8$} & 32 & \\multicolumn{2}{c}{không duyệt ($2^{32}$ mẫu)} & %s"
                + " & %d & %d & %d%n", n(tong(a32) + 1, 0), nhoNhat(a32), a32[4],
                toHop(4, 2) * toHop(8, 2)));
        ghi("bang-vetcan.tex", b3.toString());

        // bang M2
        StringBuilder b4 = new StringBuilder();
        for (int t = 0; t < cacP.length; t++) {
            double p = cacP[t];
            b4.append(String.format(Locale.ROOT,
                    "%s & %s & %s & %s & %s & %s & %s%s%n",
                    n(p, 3), n(coLoi(8, p), 4), nk(lotKhiLoi(a8, p)),
                    nk((double) mc[t][1] / mc[t][0]), n(coLoi(32, p), 4),
                    nk(lotKhiLoi(a32, p)),
                    mc[t][3] == 0 ? "0 lần lọt trong " + n(mc[t][2], 0)
                    + " lần có lỗi" : nk((double) mc[t][3] / mc[t][2]),
                    t < cacP.length - 1 ? "\\\\" : ""));
        }
        ghi("bang-mhai.tex", b4.toString());

        // du lieu do thi: ti le lot khi co loi theo p (thang log)
        StringBuilder d1 = new StringBuilder("p bit khoi\n");
        for (int i = 0; i <= 74; i++) {
            double p = Math.pow(10, -4 + i * 0.05);
            if (p > 0.5) {
                p = 0.5;
            }
            d1.append(String.format(Locale.ROOT, "%.6e %.6e %.6e%n", p,
                    lotKhiLoi(a8, p), lotKhiLoi(a32, p)));
            if (p == 0.5) {
                break;
            }
        }
        ghi("xacsuat.dat", d1.toString());
        StringBuilder d2 = new StringBuilder("p bit khoi\n");
        for (int t = 0; t < cacP.length; t++) {
            // khong co lan lot thi ghi nan: thang log khong ve duoc 0
            d2.append(String.format(Locale.ROOT, "%.3f %s %s%n", cacP[t],
                    mc[t][1] == 0 ? "nan" : String.format(Locale.ROOT,
                    "%.6e", (double) mc[t][1] / mc[t][0]),
                    mc[t][3] == 0 ? "nan" : String.format(Locale.ROOT,
                    "%.6e", (double) mc[t][3] / mc[t][2])));
        }
        ghi("mc.dat", d2.toString());

        // than hinh khoi chan le: bon khung 2 x 2 (gui di, loi 1 bit,
        // loi 4 bit hinh chu nhat, loi 3 bit hinh chu L bi sua sai)
        StringBuilder h = new StringBuilder();
        h.append("% sinh boi code/ch02/ChanLe.java --tex, KHONG sua tay\n");
        veKhoi(h, 0, 0, goc, 0, 0, goc, false);
        long motBit = 1L << (1 * 8 + 3);
        veKhoi(h, 8.5, 0, goc ^ motBit, motBit, 0, goc ^ motBit, true);
        veKhoi(h, 0, -5.4, goc ^ chuNhat, chuNhat, 0, goc ^ chuNhat, true);
        veKhoi(h, 8.5, -5.4, suaL, chuL, gocThu4, goc ^ chuL, true);
        ghi("hinh-khoi.tex", h.toString());

        // macro cua hinh quy trinh chan le
        StringBuilder q = new StringBuilder();
        q.append("% sinh boi code/ch02/ChanLe.java --tex, KHONG sua tay\n");
        q.append(lenh("clQtGui", "\\code{" + nhiPhan(qtGui, 8) + "}"));
        q.append(lenh("clQtMot", "\\code{" + nhiPhan(qtMot, 8) + "}"));
        q.append(lenh("clQtHai", "\\code{" + nhiPhan(qtHai, 8) + "}"));
        q.append(lenh("clQtSoGui", Integer.toString(Integer.bitCount(qtGui))));
        q.append(lenh("clQtSoMot", Integer.toString(Integer.bitCount(qtMot))));
        q.append(lenh("clQtSoHai", Integer.toString(Integer.bitCount(qtHai))));
        // macro va than hinh cua vi du CRC
        q.append(lenh("clCrcVdM", "\\code{" + vdM + "}"));
        q.append(lenh("clCrcVdG", "\\code{" + vdG + "}"));
        q.append(lenh("clCrcVdDu", "\\code{" + vdDu + "}"));
        q.append(lenh("clCrcVdT", "\\code{" + vdT + "}"));
        q.append(lenh("clCrcVdLoi", "\\code{" + vdLoi + "}"));
        q.append(lenh("clCrcVdDuLoi", "\\code{" + duKhiNhan(vdLoi, vdG) + "}"));
        q.append(lenh("clCrcVdBuoc", Integer.toString(vdBuoc.size() - 1)));
        ghi("so-hinhmoi.tex", q.toString());
        StringBuilder c = new StringBuilder();
        c.append("% sinh boi code/ch02/ChanLe.java --tex, KHONG sua tay\n");
        // hang 0: so bi chia M ghep d so 0; moi buoc hai hang: g dat duoi
        // bit 1 dau tien, roi thanh ghi sau XOR (chi in tu vi tri i)
        String bd = vdM + "0".repeat(vdG.length() - 1);
        double y = 0;
        for (int j = 0; j < bd.length(); j++) {
            c.append(String.format(Locale.ROOT, "\\node[bso] at (%.2f,%.2f) {%c};%n",
                    j * 0.26, y, bd.charAt(j)));
        }
        for (int k = 0; k < vdBuoc.size() - 1; k++) {
            String bk = vdBuoc.get(k);
            int i = Integer.parseInt(bk.substring(0, bk.indexOf(':')));
            String rg = bk.substring(bk.indexOf(':') + 1);
            y -= 0.34;
            for (int j = 0; j < vdG.length(); j++) {
                c.append(String.format(Locale.ROOT,
                        "\\node[bg] at (%.2f,%.2f) {%c};%n", (i + j) * 0.26, y,
                        vdG.charAt(j)));
            }
            c.append(String.format(Locale.ROOT,
                    "\\node[bnhan] at (%.2f,%.2f) {bước %d};%n",
                    (vdM.length() + vdG.length() - 1) * 0.26 + 0.15, y, k + 1));
            y -= 0.34;
            int den = k + 1 < vdBuoc.size() - 1 ? rg.length() : rg.length();
            for (int j = i + 1; j < den; j++) {
                boolean du = k == vdBuoc.size() - 2 && j >= vdM.length();
                boolean cuoi = du && j == rg.length() - 1;
                c.append(String.format(Locale.ROOT,
                        "\\node[%s]%s at (%.2f,%.2f) {%c};%n", du ? "bdu" : "bso",
                        cuoi ? " (duCuoi)" : "", j * 0.26, y, rg.charAt(j)));
            }
        }
        ghi("hinh-crc.tex", c.toString());
    }

    // mau loi ke tiep co cung hoac nhieu hon so bit (thu tu Gosper),
    // dung de duyet het mau 1 bit, roi 2 bit, roi 3 bit tren 32 o
    static long tiepTheo(long e) {
        long c = e & -e;
        long r = e + c;
        long x = (((r ^ e) >>> 2) / c) | r;
        if (x >= (1L << 32)) {
            int w = Long.bitCount(e) + 1;
            return (1L << w) - 1;
        }
        return x;
    }
}
