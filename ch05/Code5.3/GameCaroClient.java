package Buoi04;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Vector;

import javax.swing.JFrame;

// Code 5.3 (goc: Code05). Doi "localhost", 4567 ghi cung thanh tham so:
//   java Buoi04.GameCaroClient [may=localhost] [cong=4567]
public class GameCaroClient extends JFrame implements MouseListener, Runnable {

	static String host = "localhost";
	static int port = 4567;

	public static void main(String[] args) {
		if (args.length > 0) host = args[0];
		if (args.length > 1) port = Integer.parseInt(args[1]);
		new GameCaroClient();
	}

	int n = 15;
	int s = 30;
	int of = 50;
	Vector<Point> dadanh = new Vector<Point>();
	Socket soc;
	DataOutputStream dos;
	DataInputStream dis;

	public GameCaroClient() {
		this.setTitle("Co Ca ro");
		this.setSize(of * 2 + n * s, of * 2 + n * s);
		this.setDefaultCloseOperation(3);
		this.addMouseListener(this);
		try {
			soc = new Socket(host, port);
			dos = new DataOutputStream(soc.getOutputStream());
			dis = new DataInputStream(soc.getInputStream());
			Thread t = new Thread(this);
			t.start();
		} catch (Exception e) {

		}
		this.setVisible(true);
	}

	public void paint(Graphics g) {
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, this.getWidth(), this.getHeight());

		g.setColor(Color.BLACK);
		for (int i = 0; i <= n; i++) {
			g.drawLine(of, of + s * i, of + s * n, of + s * i);
			g.drawLine(of + s * i, of, of + s * i, of + s * n);
		}
		g.setFont(new Font("arial", Font.PLAIN, s));
		for (int i = 0; i < dadanh.size(); i++) {
			String str = "x";
			Color c = Color.BLUE;
			if (i % 2 == 1) {
				str = "o";
				c = Color.RED;
			}
			int x = dadanh.get(i).x * s + of + s - s / 2 - s / 4;
			int y = dadanh.get(i).y * s + of + s - s / 2 + s / 4;
			g.setColor(c);
			g.drawString(str, x, y);
		}

	}

	@Override
	public void mouseClicked(MouseEvent e) {
		int x = e.getX();
		int y = e.getY();
		if (x < of || x >= of + s * n)
			return;
		if (y < of || y >= of + s * n)
			return;

		int ix = (x - of) / s;
		int iy = (y - of) / s;

		// Gui toa do muon danh cho server
		try {
			dos.writeUTF(ix + "," + iy);
		} catch (Exception e1) {
		}

		// Khong nhan o day

		this.repaint();

	}

	//@runA
	public void run() {
		while (true) {
			try {
				String s[] = dis.readUTF().split(",");
				int ix = Integer.parseInt(s[0]);
				int iy = Integer.parseInt(s[1]);
				dadanh.add(new Point(ix,iy));
				this.repaint();
			} catch (Exception e) {

			}
		}
	}
	//@runB

	@Override
	public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub

	}

}
