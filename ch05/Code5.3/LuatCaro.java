package Buoi04;

// Code 5.3: luat choi co ca-ro, KHONG co giao dien, KHONG co mang.
// Ban co n x n luu trong mang int: 0 = trong, 1 = X (nguoi thu nhat), 2 = O.
// Thang: 5 quan lien tiep theo hang, cot hoac mot trong hai duong cheo.
public class LuatCaro {
	//@luatA
	static final int[][] HUONG = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

	// dem so quan cung mau lien tiep tu (x, y) theo (dx, dy), khong tinh o goc
	static int dem(int[][] ban, int x, int y, int dx, int dy) {
		int n = ban.length, mau = ban[x][y], k = 0;
		x += dx;
		y += dy;
		while (x >= 0 && x < n && y >= 0 && y < n && ban[x][y] == mau) {
			k++;
			x += dx;
			y += dy;
		}
		return k;
	}

	// nuoc vua danh o (x, y) co tao thanh 5 quan lien tiep khong?
	static boolean thang(int[][] ban, int x, int y) {
		for (int[] h : HUONG) {
			int dai = 1 + dem(ban, x, y, h[0], h[1])
					+ dem(ban, x, y, -h[0], -h[1]);
			if (dai >= 5) return true;          // dung "5 tro len" (luat tu do)
		}
		return false;
	}
	//@luatB
}
