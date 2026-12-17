package GiaoTiep2TienTrinh;

import java.io.PipedInputStream;
import java.io.PipedOutputStream;

public class MainProgram {

	public static void main(String[] args) throws Exception{
		PipedOutputStream pos = new PipedOutputStream();
		PipedInputStream pis = new PipedInputStream(pos);
		
		new P1(pos);
		new P2(pis);
	}

}
