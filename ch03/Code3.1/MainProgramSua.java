package GiaoTiep2TienTrinh;

import java.io.PipedInputStream;
import java.io.PipedOutputStream;

/**
 * Chay ban sua (Code 3.1): P1 cua Code 3.1 (ban lop) giu nguyen, P2 thay bang
 * P2Sua. Ca hai cua so duoc dung tren luong giao dien (EDT).
 */
public class MainProgramSua {

	public static void main(String[] args) throws Exception {
		PipedOutputStream pos = new PipedOutputStream();
		PipedInputStream pis = new PipedInputStream(pos);

		javax.swing.SwingUtilities.invokeLater(() -> {
			new P1(pos);
			new P2Sua(pis);
		});
	}

}
