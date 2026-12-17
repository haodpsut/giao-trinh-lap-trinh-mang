package Buoi07;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

// Code 5.6: client cua truong hop 3. Giu mot TAM ANH (canvas) bang
// kich thuoc man hinh nguon; moi goi tin ve de len dung cac o thay doi.
//   java Buoi07.ScreenClientNen [may=localhost] [cong=5557] [rong=1920] [cao=1080]
public class ScreenClientNen extends JFrame implements Runnable {
	int off = 50;
	final BufferedImage tam;
	DataInputStream dis;
	DataOutputStream dos;

	public static void main(String[] args) throws IOException {
		String host = args.length > 0 ? args[0] : "localhost";
		int port = args.length > 1 ? Integer.parseInt(args[1]) : 5557;
		int w = args.length > 2 ? Integer.parseInt(args[2]) : 1920;
		int h = args.length > 3 ? Integer.parseInt(args[3]) : 1080;
		new ScreenClientNen(new Socket(host, port), w, h);
	}

	ScreenClientNen(Socket soc, int w, int h) throws IOException {
		this.setTitle("Share Screen (truong hop 3)");
		this.setSize(800, 500);
		this.setDefaultCloseOperation(3);
		tam = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		dis = new DataInputStream(soc.getInputStream());
		dos = new DataOutputStream(soc.getOutputStream());
		new Thread(this).start();
		this.setVisible(true);
	}

	//@ghepA
	// ve cac o trong goi tin len tam anh; tra ve so o da ve
	static int ghepKhung(BufferedImage tam, byte[] goi) throws IOException {
		DataInputStream d = new DataInputStream(new ByteArrayInputStream(goi));
		int soO = d.readUnsignedShort();
		Graphics2D g = tam.createGraphics();
		for (int i = 0; i < soO; i++) {
			int ox = d.readShort(), oy = d.readShort(), n = d.readInt();
			byte[] jpg = new byte[n];
			d.readFully(jpg);
			BufferedImage o = ImageIO.read(new ByteArrayInputStream(jpg));
			g.drawImage(o, ox * XulyNen.O, oy * XulyNen.O, null);
		}
		g.dispose();
		return soO;
	}
	//@ghepB

	public void run() {
		try {
			while (true) {
				byte[] goi = ScreenClientBangThong.nhanKhung(dis, dos);
				synchronized (tam) {
					ghepKhung(tam, goi);
				}
				repaint();
			}
		} catch (IOException e) {
			System.err.println("Mat ket noi: " + e);
		}
	}

	public void paint(Graphics g) {
		synchronized (tam) {
			g.drawImage(tam, off, off, getWidth() - 2 * off,
					getHeight() - 2 * off, null);
		}
	}
}
