package Buoi07;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.Socket;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

// Code 5.4 (goc: Code06). Doi "localhost", 5555 ghi cung thanh tham so:
//   java Buoi07.ScreenClient [may=localhost] [cong=5555]
public class ScreenClient extends JFrame {

	static String host = "localhost";
	static int port = 5555;

	public static void main(String[] args) {
		if (args.length > 0) host = args[0];
		if (args.length > 1) port = Integer.parseInt(args[1]);
		new ScreenClient();
	}
	int off = 50;
	Socket soc;
	BufferedInputStream bfis;
	public ScreenClient() {
		this.setTitle("Share Screen");
		this.setSize(500, 400);
		this.setDefaultCloseOperation(3);
		try {
			soc = new Socket(host,port);
			bfis = new BufferedInputStream(soc.getInputStream());
		}catch(Exception e) {
			
		}
		
		this.setVisible(true);
	}

	//@paintA
	public void paint(Graphics g) {
		try {
			int a = bfis.read();
			int b = bfis.read();
			int c = bfis.read();
			int len = a+b*100+c*10000;
			System.out.println("Client:"+len);
			byte tmp[] = new byte[len];
			for (int i=0;i<len;i++)
				tmp[i] = (byte)bfis.read();

			ByteArrayInputStream bis1 = new ByteArrayInputStream(tmp);
			BufferedImage img1 = ImageIO.read(bis1);
			int w = this.getWidth()-2*off;
			int h = this.getHeight()-2*off;
			Image img2 = img1.getScaledInstance(w,h, Image.SCALE_SMOOTH);
			
			g.drawImage(img2, off, off, this.getWidth()-off, this.getHeight()-off, 
					0, 0, w,h, null);
			
			this.repaint();
		} catch (Exception e) {
		}
	}
	//@paintB
}
