package Buoi07;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

// Code 5.5: client cua truong hop 2. Khac Code 5.4 o hai cho:
//  (1) mot LUONG RIENG doc mang, paint() chi ve anh moi nhat;
//  (2) sau moi khung gui 1 byte xac nhan de server do bang thong.
//   java Buoi07.ScreenClientBangThong [may=localhost] [cong=5556]
public class ScreenClientBangThong extends JFrame implements Runnable {
	int off = 50;
	volatile BufferedImage anh;
	DataInputStream dis;
	DataOutputStream dos;

	public static void main(String[] args) throws IOException {
		String host = args.length > 0 ? args[0] : "localhost";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 5556;
		new ScreenClientBangThong(new Socket(host, port));
	}

	ScreenClientBangThong(Socket soc) throws IOException {
		this.setTitle("Share Screen (truong hop 2)");
		this.setSize(800, 500);
		this.setDefaultCloseOperation(3);
		dis = new DataInputStream(soc.getInputStream());
		dos = new DataOutputStream(soc.getOutputStream());
		new Thread(this).start();
		this.setVisible(true);
	}

	//@nhanA
	static byte[] nhanKhung(DataInputStream dis, DataOutputStream dos)
			throws IOException {
		int len = dis.readInt();                // 4 byte do dai
		byte[] tmp = new byte[len];
		dis.readFully(tmp);                     // doc DU len byte
		dos.write(1);                           // xac nhan
		dos.flush();
		return tmp;
	}

	public void run() {                         // luong mang, KHONG phai EDT
		try {
			while (true) {
				byte[] jpg = nhanKhung(dis, dos);
				anh = ImageIO.read(new ByteArrayInputStream(jpg));
				repaint();                      // EDT se goi paint() sau
			}
		} catch (IOException e) {
			System.err.println("Mat ket noi: " + e);
		}
	}

	public void paint(Graphics g) {             // chi ve, khong doc mang
		BufferedImage a = anh;
		if (a != null)
			g.drawImage(a, off, off, getWidth() - 2 * off,
					getHeight() - 2 * off, null);
	}
	//@nhanB
}
