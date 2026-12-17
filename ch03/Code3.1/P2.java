package GiaoTiep2TienTrinh;

import java.io.DataInputStream;
import java.io.PipedInputStream;

import javax.swing.JFrame;
import javax.swing.JLabel;

public class P2 extends JFrame implements Runnable{
	PipedInputStream pis;
	JLabel l;
	public P2(PipedInputStream pis) {
		this.setTitle("Tien Trinh 2");
		this.setSize(300, 200);
		this.setDefaultCloseOperation(3);
		this.pis = pis;
		
		l = new JLabel("Test");
		this.add(l);
		
		this.setVisible(true);
		new Thread(this).start();
	}
	public void run() {
		while (true) {
			try {
				DataInputStream dis = new DataInputStream(pis);
				l.setText(dis.readUTF());
			}catch(Exception e) {
				
			}
		}
	}

}
