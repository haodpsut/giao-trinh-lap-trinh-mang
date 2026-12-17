package Buoi04;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

import javax.swing.JFrame;

// Code 5.3 (goc: Code05). Doi cong 4567 ghi cung thanh tham so:
//   java Buoi04.GameCaroServer [cong=4567]
// (cac import Swing/AWT khong dung cua ban goc duoc giu, tru JFrame...)
public class GameCaroServer {
	static int port = 4567;

	public static void main(String[] args) {
		if (args.length > 0) port = Integer.parseInt(args[0]);
		new GameCaroServer();
	}
	static int n = 15;
	static Vector<Point> dadanh = new Vector<Point>();
	static Vector<XulyCaro> clients = new Vector<XulyCaro>();
	public GameCaroServer() {
		try {
			ServerSocket server = new ServerSocket(port);
			while(true) {
				Socket soc = server.accept();
				XulyCaro x = new XulyCaro(soc);
				//Quan ly client
				clients.add(x);
				x.start();
				
			}
		}catch(Exception e) {		
		}
	}
}

class XulyCaro extends Thread{
	Socket soc;
	DataInputStream dis;
	DataOutputStream dos;
	public XulyCaro(Socket soc) {
		this.soc = soc;
		try {
			dis = new DataInputStream(soc.getInputStream());
			dos = new DataOutputStream(soc.getOutputStream());
		}catch(Exception e) {
			
		}
	}
	//@runA
	public void run() {
		try {
			for (Point p: GameCaroServer.dadanh) {
				dos.writeUTF(p.x+","+p.y);
			}
		}catch(Exception e) {
			
		}
		
		while (true) {
			try {
				// Nhan toa do muon danh tu client
				String str[] = dis.readUTF().split(",");
				int ix = Integer.parseInt(str[0]);
				int iy = Integer.parseInt(str[1]);
				// Co phai client duoc danh hay khong
				if (GameCaroServer.clients.get(0)!=this
						&& GameCaroServer.clients.get(1)!=this)
					continue;
				
				// Luot danh co dung khong
				if (this==GameCaroServer.clients.get(0)
						&& GameCaroServer.dadanh.size()%2==1)
					continue;
				if (this==GameCaroServer.clients.get(1)
						&& GameCaroServer.dadanh.size()%2==0)
					continue;
				
				// O danh co hop le khong
				if (ix<0 || ix>=GameCaroServer.n) continue;
				if (iy<0 || iy>=GameCaroServer.n) continue;
				
				boolean Trung = false;
				for (Point p : GameCaroServer.dadanh) {
					if (ix==p.x && iy == p.y) {
						Trung = true;
						break;
					}
				}
				if (Trung) continue;
				GameCaroServer.dadanh.add(new Point(ix,iy));
				
				// Gui toa do cho TAT CA client de hien thi
				for (XulyCaro x: GameCaroServer.clients) {
					try {
						x.dos.writeUTF(ix+","+iy);
					}catch(Exception e1) {
					}
				}
				
			} catch(Exception e) {
				
			}
		}
	}
	//@runB
}
