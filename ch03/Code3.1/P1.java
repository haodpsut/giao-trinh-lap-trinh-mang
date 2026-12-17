package GiaoTiep2TienTrinh;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataOutputStream;
import java.io.PipedOutputStream;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFrame;

public class P1 extends JFrame {
	public P1(PipedOutputStream pos) {
		this.setTitle("Tien Trinh 1");
		this.setSize(300, 200);
		this.setDefaultCloseOperation(3);

		JButton b = new JButton("Send");
		b.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				Random rand = new Random();
				try {
					DataOutputStream dos = new DataOutputStream(pos);
					dos.writeUTF("Toi "+rand.nextInt(100)+" tuoi!");
				} catch (Exception e1) {

				}
			}
		});
		this.add(b);

		this.setVisible(true);
	}

}
