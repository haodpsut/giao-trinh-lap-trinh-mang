package Buoi10;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

import javax.imageio.ImageIO;

// Code 6.3 (goc: Code09). Can Robot chup man hinh nen chi bien dich trong
// chay-thu. Ban goc ghi cung cong 5555; nay la doi so:
//   java Buoi10.ScreenServerUDP [cong]
public class ScreenServerUDP {
	public static void main(String[] args) {
		new ScreenServerUDP(args.length > 0 ? Integer.parseInt(args[0]) : 5555);
	}

//@sv1A
	public ScreenServerUDP(int cong) {
		try {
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
			Robot r = new Robot();
			Rectangle capture = new Rectangle(
					Toolkit.getDefaultToolkit().getScreenSize());
			BufferedImage img = r.createScreenCapture(capture);

			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			ImageIO.write(img, "jpg", bos);
			bos.flush();
			byte[] tmp = bos.toByteArray();
			byte[] meta = new byte[4];
			meta[0] = (byte) (tmp.length % 100);
			meta[1] = (byte) ((tmp.length / 100) % 100);
			meta[2] = (byte) (tmp.length / 10000);
			meta[3] = 100;

			// Gui di
			DatagramPacket ltph = new DatagramPacket(meta, meta.length,
					lt.getAddress(), lt.getPort());
			tt.send(ltph);

			int len = (tmp.length + meta[3] - 1) / meta[3];
			byte t[] = new byte[len];
			for (int i = 0; i < meta[3]; i++) {
				for (int j = 0; j < len; j++) {
					if (i * len + j < tmp.length)
						t[j] = tmp[i * len + j];
				}
				DatagramPacket ltdata = new DatagramPacket(t, t.length,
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
//@sv1B
