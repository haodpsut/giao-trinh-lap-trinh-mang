package Buoi07;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import javax.imageio.ImageIO;

// Code 5.4 (goc: Code06). Doi cong 5555 ghi cung thanh tham so:
//   java Buoi07.ScreenServer [cong=5555]
public class ScreenServer {
	static int port = 5555;

	public static void main(String[] args) {
		if (args.length > 0) port = Integer.parseInt(args[0]);
		new ScreenServer();
	}

	public ScreenServer() {
		try {
			ServerSocket server = new ServerSocket(port);
			while (true) {
				Socket soc = server.accept();
				Xuly x = new Xuly(soc);
				x.start();
			}
		} catch (Exception e) {
		}
	}
}

class Xuly extends Thread {
	Socket soc;
	BufferedOutputStream bfos;
	public Xuly(Socket soc) {
		this.soc = soc;
		try {
			bfos = new BufferedOutputStream(soc.getOutputStream());
		}catch(Exception e) {}
	}

	//@svA
	public void run() {
		try {
			while (true) {
				Robot r = new Robot();
				Rectangle capture = new Rectangle(
						Toolkit.getDefaultToolkit().getScreenSize());
				BufferedImage img = r.createScreenCapture(capture);

				ByteArrayOutputStream bos = new ByteArrayOutputStream();
				ImageIO.write(img, "jpg", bos);
				bos.flush();
				byte[] tmp = bos.toByteArray();
				int a = tmp.length%100;
				int b = (tmp.length/100)%100;
				int c = tmp.length/10000;
				// Gui di
				bfos.write(a);
				bfos.write(b);
				bfos.write(c);
				for (int i = 0; i < tmp.length; i++)
					bfos.write(tmp[i]);
				Thread.sleep(10);
			}
		} catch (Exception e) {
		}
	}
	//@svB
}
