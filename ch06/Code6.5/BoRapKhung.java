package Buoi12;

import java.util.BitSet;
import java.util.Iterator;
import java.util.TreeMap;

// Code 6.5, BAN SUA cho phan nhan cua ScreenClientUDP: van dung
// dung tieu de 16 byte cua server, nhung (1) nho goi NAO da nhan bang mot
// BitSet nen goi trung khong bi dem hai lan; (2) bo moi khung cu hon khung
// vua hien, va chi giu toi da GIU_TOI_DA khung dang rap, nen khung thieu goi
// khong nam mai trong bo nho; (3) khong hien khung cu sau khung moi.
// Dung: trong luong nhan, thay than vong lap bang
//   byte[] k = boRap.nhan(t, ltdata.getLength());
//   if (k != null) new_frame = k;
public class BoRapKhung {
	static final int GIU_TOI_DA = 4;

	static class Khung {
		byte[] data;
		BitSet da = new BitSet();
		int soGoi, dem;
	}

	TreeMap<Long, Khung> dangRap = new TreeMap<Long, Khung>();
	public long daHien = -1;   // ma khung moi nhat da hien
	int boTrung, boCu, boHong, boDay;   // dem de do

//@suaA
	public byte[] nhan(byte[] t, int n) {
		int lenofpacket = 5000;
		if (n < 16) { boHong++; return null; }
		long fid = 0;
		for (int i = 0; i < 8; i++) fid |= (t[i] & 255L) << (i * 8);
		int flen = 0, pid = 0;
		for (int i = 0; i < 4; i++) flen |= (t[i + 8] & 255) << (i * 8);
		for (int i = 0; i < 4; i++) pid |= (t[i + 12] & 255) << (i * 8);
		int soGoi = (flen + lenofpacket - 1) / lenofpacket;
		if (flen <= 0 || pid < 0 || pid >= soGoi) { boHong++; return null; }
		if (fid <= daHien) { boCu++; return null; }     // khung da qua
		Khung k = dangRap.get(fid);
		if (k == null) {
			k = new Khung();
			k.data = new byte[flen];
			k.soGoi = soGoi;
			dangRap.put(fid, k);
			while (dangRap.size() > GIU_TOI_DA) {       // bo khung cu nhat
				dangRap.pollFirstEntry();
				boDay++;
			}
		}
		if (k.da.get(pid)) { boTrung++; return null; }  // goi trung
		int tai = Math.min(lenofpacket, flen - pid * lenofpacket);
		System.arraycopy(t, 16, k.data, pid * lenofpacket, tai);
		k.da.set(pid);
		k.dem++;
		if (k.dem < k.soGoi) return null;
		daHien = fid;                                   // khung du goi
		Iterator<Long> it = dangRap.keySet().iterator();
		while (it.hasNext()) if (it.next() <= fid) it.remove();
		return k.data;
	}
//@suaB

	public int soKhungDangGiu() {
		return dangRap.size();
	}
}
