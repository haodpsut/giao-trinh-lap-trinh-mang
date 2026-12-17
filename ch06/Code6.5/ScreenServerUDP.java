package Buoi12;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Date;
import java.util.Vector;

import javax.imageio.ImageIO;

// Code 6.5 (goc: Code11). Can Robot nen chi bien dich trong chay-thu.
// Ban goc ghi cung cong 5555; nay la doi so:
//   java Buoi12.ScreenServerUDP [cong]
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

	static int lenofpacket = 5000;
	static Vector<byte[]> smallpacket;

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
//@sv3A
				Vector<byte[]> smallpacket = new Vector<byte[]>();
				int len = lenofpacket;
				int sg = (tmp.length + lenofpacket - 1) / lenofpacket;
				long frameid = new Date().getTime();
				for (int i = 0; i < sg; i++) {
					byte t[] = new byte[len + 16];
					for (int j = 0; j < len; j++) {
						if (i * len + j < tmp.length)
							t[j + 16] = tmp[i * len + j];
					}

					long fid = frameid;
					for (int j = 0; j < 8; j++) {
						t[j] = (byte) (fid & 0xff);
						fid = fid >> 8;
					}

					int flen = tmp.length;
					for (int j = 0; j < 4; j++) {
						t[j + 8] = (byte) (flen & 0xff);
						flen = flen >> 8;
					}

					int pid = i;
					for (int j = 0; j < 4; j++) {
						t[j + 12] = (byte) (pid & 0xff);
						pid = pid >> 8;
					}

					smallpacket.add(t);
				}
				ScreenServerUDP.smallpacket = smallpacket;
//@sv3B
				Thread.sleep(5);

			} catch (Exception e) {

			}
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
			Vector<byte[]> smallpacket = ScreenServerUDP.smallpacket;
			for (int i = 0; i < smallpacket.size(); i++) {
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
