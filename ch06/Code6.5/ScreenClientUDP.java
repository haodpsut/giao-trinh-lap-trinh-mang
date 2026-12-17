package Buoi12;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

// Code 6.5 (goc: Code11), giao dien Swing: chi bien dich trong chay-thu.
// Ban goc ghi cung "localhost" cong 5555; nay la doi so:
//   java Buoi12.ScreenClientUDP [may] [cong]
public class ScreenClientUDP extends JFrame {

	public static void main(String[] args) {
		new ScreenClientUDP(args.length > 0 ? args[0] : "localhost",
				args.length > 1 ? Integer.parseInt(args[1]) : 5555);
	}

	int off = 50;
	DatagramSocket tt;
	Map<String, byte[]> frames = new HashMap<String, byte[]>();
	Map<String, Integer> receiveByte = new HashMap<String, Integer>();
	byte[] new_frame = null;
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

			// Gui request
			new Thread(new Runnable() {

				@Override
				public void run() {
					while (true) {
						try {
							String request = "GetScreen";
							DatagramPacket lt = new DatagramPacket(
									request.getBytes(), request.length(),
									InetAddress.getByName(may), cong);
							tt.send(lt);
							repaint();
							Thread.sleep(10);
						} catch (Exception e) {

						}
					}
				}
			}).start();

			// Nhan goi tu server
			new Thread(new Runnable() {
				@Override
				public void run() {
					while (true) {
						try {
//@cl3A
	int lenofpacket = 5000;
	byte t[] = new byte[lenofpacket + 16];
	DatagramPacket ltdata = new DatagramPacket(t, t.length);
	tt.receive(ltdata);

	long fid = 0;
	for (int i = 0; i < 8; i++) {
		fid |= (t[i] & 255L) << (i * 8);
	}

	int flen = 0;
	for (int i = 0; i < 4; i++) {
		flen |= (t[i + 8] & 255) << (i * 8);
	}

	int pid = 0;
	for (int i = 0; i < 4; i++) {
		pid |= (t[i + 12] & 255) << (i * 8);
	}

	System.out.println(fid + "," + flen + "," + pid);

	if (frames.get(fid + "") == null) {
		byte tmp[] = new byte[flen];
		frames.put(fid + "", tmp);
		for (int j = 0; j < lenofpacket; j++) {
			if (pid * lenofpacket + j < flen)
				tmp[pid * lenofpacket + j] = t[j + 16];
		}
		if ((pid + 1) * lenofpacket <= flen)
			receiveByte.put(fid + "", lenofpacket);
		else
			receiveByte.put(fid + "", flen - pid * lenofpacket);
	} else {
		byte tmp[] = frames.get(fid + "");
		int rb = receiveByte.get(fid + "");
		for (int j = 0; j < lenofpacket; j++) {
			if (pid * lenofpacket + j < flen)
				tmp[pid * lenofpacket + j] = t[j + 16];
		}
		if ((pid + 1) * lenofpacket <= flen)
			receiveByte.put(fid + "", rb + lenofpacket);
		else
			receiveByte.put(fid + "", rb + flen - pid * lenofpacket);
	}
	if (receiveByte.get(fid + "") == flen) {
		new_frame = frames.get(fid + "");
		frames.put(fid + "", null);
	}
//@cl3B
						} catch (Exception e) {

						}
					}
				}
			}).start();

		} catch (Exception e) {

		}

		this.setVisible(true);
	}

	public void paint(Graphics g) {
		try {
			if (new_frame == null)
				return;
			byte tmp[] = new_frame;
			ByteArrayInputStream bis1 = new ByteArrayInputStream(tmp);
			BufferedImage img1 = ImageIO.read(bis1);
			int w = this.getWidth() - 2 * off;
			int h = this.getHeight() - 2 * off;
			Image img2 = img1.getScaledInstance(w, h, Image.SCALE_SMOOTH);

			g.drawImage(img2, off, off, this.getWidth() - off,
					this.getHeight() - off, 0, 0, w, h, null);

			this.repaint();
		} catch (SocketTimeoutException e) {
			this.repaint();
		}

		catch (Exception e) {
			e.printStackTrace();
			System.out.println("Client Error");
		}
	}

}
