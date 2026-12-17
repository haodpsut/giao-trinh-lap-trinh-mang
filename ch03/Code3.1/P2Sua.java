package GiaoTiep2TienTrinh;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.PipedInputStream;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * BAN SUA cua P2 (Code 3.1), giu nguyen giao dien cua Code 3.1 (ban lop).
 * Sua ba cho: (1) cap nhat JLabel tren luong giao dien (EDT) bang
 * invokeLater; (2) tao DataInputStream mot lan; (3) gap loi thi THOAT
 * vong lap va bao loi, khong nuot ngoai le roi quay lai doc mai.
 * Chay: java GiaoTiep2TienTrinh.MainProgramSua
 */
public class P2Sua extends JFrame implements Runnable {
	PipedInputStream pis;
	JLabel l;

	public P2Sua(PipedInputStream pis) {
		this.setTitle("Tien Trinh 2 (ban sua)");
		this.setSize(300, 200);
		this.setDefaultCloseOperation(3);
		this.pis = pis;

		l = new JLabel("Test");
		this.add(l);

		this.setVisible(true);
		new Thread(this, "P2-doc-pipe").start();
	}

	//@suaA
	public void run() {
		try (DataInputStream dis = new DataInputStream(pis)) {
			while (true) {
				String s = dis.readUTF();          // chan cho toi khi co tin
				SwingUtilities.invokeLater(() -> l.setText(s));   // ve tren EDT
			}
		} catch (EOFException e) {                 // ben ghi da dong pipe
			SwingUtilities.invokeLater(() -> l.setText("Ben gui da dong"));
		} catch (IOException e) {                  // vd "Write end dead"
			String loi = e.getMessage();
			SwingUtilities.invokeLater(() -> l.setText("Loi pipe: " + loi));
		}
	}
	//@suaB
}
