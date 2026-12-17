package Buoi07;

// Code 5.4: hai cach ghi DO DAI khung anh vao dong byte TCP.
public class KhungDoDai {
	//@dodaiA
	// Code 5.4 goc: 3 byte, moi byte mot "chu so" co so 100 (a + 100b + 10000c)
	static int[] ghiCoSo100(int len) {
		int a = len % 100;
		int b = (len / 100) % 100;
		int c = len / 10000;
		// write(int) chi ghi 8 bit thap cua moi so
		return new int[] {a & 0xFF, b & 0xFF, c & 0xFF};
	}

	static int docCoSo100(int a, int b, int c) {
		return a + b * 100 + c * 10000;
	}

	// cach chuan: 4 byte nhi phan big-endian (DataOutputStream.writeInt)
	static int[] ghiNhiPhan(int len) {
		return new int[] {(len >>> 24) & 0xFF, (len >>> 16) & 0xFF,
				(len >>> 8) & 0xFF, len & 0xFF};
	}
	//@dodaiB
}
