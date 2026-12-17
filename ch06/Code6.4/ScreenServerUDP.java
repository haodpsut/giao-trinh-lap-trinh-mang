package Buoi11;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Vector;

import javax.imageio.ImageIO;

// Code 6.4 (goc: Code10). Can Robot nen chi bien dich trong chay-thu.
// Ban goc ghi cung cong 5555; nay la doi so:
//   java Buoi11.ScreenServerUDP [cong]
public class ScreenServerUDP extends Thread {
	public static void main(String[] args) {
		new ScreenServerUDP(args.length > 0 ? Integer.parseInt(args[0]) : 5555);
	}

	public ScreenServerUDP(int cong) {
		try {
			this.start();
			DatagramSocket tt = new DatagramSocket(cong);
			while (true) {
				DatagramPacket lt = new DatagramPacket(new byte[20], 20);
				tt.receive(lt);
				Xuly x = new Xuly(tt, lt);
				x.start();
			}
		} catch (Exception e) {
		}
	}

//@sv2A
	static byte sg = 100;
	static Vector<byte[]> smallpacket;
	static int length;

	public void run() {
		while (true) {
			try {
				Robot r = new Robot();
				Rectangle capture = new Rectangle(
						Toolkit.getDefaultToolkit().getScreenSize());
				BufferedImage img = r.createScreenCapture(capture);

				ByteArrayOutputStream bos = new ByteArrayOutputStream();
				ImageIO.write(img, "jpg", bos);
				bos.flush();
				byte[] tmp = bos.toByteArray();
				Vector<byte[]> smallpacket = new Vector<byte[]>();
				int len = (tmp.length + sg - 1) / sg;

				for (int i = 0; i < sg; i++) {
					byte t[] = new byte[len + 1];
					for (int j = 0; j < len; j++) {
						if (i * len + j < tmp.length)
							t[j] = tmp[i * len + j];
					}
					t[len] = (byte) i;
					smallpacket.add(t);
				}
				ScreenServerUDP.smallpacket = smallpacket;
				ScreenServerUDP.length = tmp.length;
				Thread.sleep(5);

			} catch (Exception e) {

			}
		}
	}
//@sv2B
}

class Xuly extends Thread {
	DatagramSocket tt;
	DatagramPacket lt;

	public Xuly(DatagramSocket tt, DatagramPacket lt) {
		this.tt = tt;
		this.lt = lt;
	}

	public void run() {
		try {
			Vector<byte[]> smallpacket = ScreenServerUDP.smallpacket;
			byte sg = ScreenServerUDP.sg;
			int length = ScreenServerUDP.length;
			byte[] meta = new byte[4];
			meta[0] = (byte) (length % 100);
			meta[1] = (byte) ((length / 100) % 100);
			meta[2] = (byte) (length / 10000);
			meta[3] = sg;

			// Gui di
			DatagramPacket ltph = new DatagramPacket(meta, meta.length,
					lt.getAddress(), lt.getPort());
			tt.send(ltph);

			for (int i = 0; i < meta[3]; i++) {
				DatagramPacket ltdata = new DatagramPacket(
						smallpacket.get(i),
						smallpacket.get(i).length,
						lt.getAddress(), lt.getPort());

				tt.send(ltdata);
			}
			Thread.sleep(10);

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Server Error");
		}
	}
}
