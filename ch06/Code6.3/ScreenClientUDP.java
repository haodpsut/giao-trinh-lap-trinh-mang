package Buoi10;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

// Code 6.3 (goc: Code09), giao dien Swing: chi bien dich trong chay-thu.
// Ban goc ghi cung "localhost" cong 5555; nay la doi so:
//   java Buoi10.ScreenClientUDP [may] [cong]
public class ScreenClientUDP extends JFrame {

	public static void main(String[] args) {
		new ScreenClientUDP(args.length > 0 ? args[0] : "localhost",
				args.length > 1 ? Integer.parseInt(args[1]) : 5555);
	}

	int off = 50;
	DatagramSocket tt;
	String may;
	int cong;

	public ScreenClientUDP(String may, int cong) {
		this.may = may;
		this.cong = cong;
		this.setTitle("Share Screen");
		this.setSize(500, 400);
		this.setDefaultCloseOperation(3);
		try {
			tt = new DatagramSocket();
			tt.setReceiveBufferSize(100000000);
		} catch (Exception e) {

		}

		this.setVisible(true);
	}

//@cl1A
	public void paint(Graphics g) {
		try {
			String request = "GetScreen";
			DatagramPacket lt = new DatagramPacket(request.getBytes(),
					request.length(), InetAddress.getByName(may), cong);
			tt.send(lt);
			byte meta[] = new byte[4];
			DatagramPacket ltmeta = new DatagramPacket(meta, meta.length);
			tt.receive(ltmeta);

			int a = meta[0];
			int b = meta[1];
			int c = meta[2];
			int sg = meta[3];
			int len = a + b * 100 + c * 10000;

			System.out.print("C:" + len + "," + sg);

			byte tmp[] = new byte[len];
			byte t[] = new byte[(len + sg - 1) / sg];
			for (int i = 0; i < sg; i++) {
				DatagramPacket ltdata = new DatagramPacket(t, t.length);
				tt.receive(ltdata);
				for (int j = 0; j < t.length; j++) {
					if (i * t.length + j < tmp.length)
						tmp[i * t.length + j] = t[j];
				}
				System.out.print("," + i);
			}
			System.out.println("Send Done!!");
			ByteArrayInputStream bis1 = new ByteArrayInputStream(tmp);
			BufferedImage img1 = ImageIO.read(bis1);
			int w = this.getWidth() - 2 * off;
			int h = this.getHeight() - 2 * off;
			Image img2 = img1.getScaledInstance(w, h, Image.SCALE_SMOOTH);

			g.drawImage(img2, off, off, this.getWidth() - off,
					this.getHeight() - off, 0, 0, w, h, null);

			this.repaint();
		} catch (Exception e) {
			System.out.println("Client Error");
		}
	}
//@cl1B

}
