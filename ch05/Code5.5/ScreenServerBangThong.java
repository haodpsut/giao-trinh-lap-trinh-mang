package Buoi07;

import java.awt.AWTException;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

// Code 5.5: phat man hinh TRUONG HOP 2, toi uu theo bang thong.
// Khung: 4 byte do dai (writeInt) + JPEG. Client tra 1 byte xac nhan sau moi
// khung; server do thoi gian tu luc gui toi luc nhan xac nhan, uoc luong bang
// thong, roi chon MUC (ti le thu nho, chat luong JPEG) cho khung sau.
//   java Buoi07.ScreenServerBangThong [cong=5556] [fps muc tieu=10]
public class ScreenServerBangThong {
	public static void main(String[] args) {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 5556;
		int fps = args.length > 1 ? Integer.parseInt(args[1]) : 10;
		try (ServerSocket server = new ServerSocket(port)) {
			while (true) {
				Socket soc = server.accept();
				new XulyBangThong(soc, ScreenServerBangThong::chup, fps, 0, null)
						.start();
			}
		} catch (IOException e) {
			System.err.println("Khong mo duoc cong " + port + ": " + e);
		}
	}

	static BufferedImage chup() {                  // nguon anh that: Robot
		try {
			Robot r = new Robot();
			return r.createScreenCapture(new Rectangle(
					Toolkit.getDefaultToolkit().getScreenSize()));
		} catch (AWTException e) {
			throw new IllegalStateException(e);
		}
	}

	// thu nho anh theo ti le tl roi ma hoa JPEG voi chat luong cl (0..1)
	static byte[] maHoa(BufferedImage img, double tl, float cl) throws IOException {
		BufferedImage nho = img;
		if (tl < 1) {
			int w = (int) (img.getWidth() * tl), h = (int) (img.getHeight() * tl);
			nho = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = nho.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(img, 0, 0, w, h, null);
			g.dispose();
		}
		ImageWriter wr = ImageIO.getImageWritersByFormatName("jpg").next();
		ImageWriteParam p = wr.getDefaultWriteParam();
		p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		p.setCompressionQuality(cl);
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try (ImageOutputStream ios = ImageIO.createImageOutputStream(bos)) {
			wr.setOutput(ios);
			wr.write(null, new IIOImage(nho, null, null), p);
		}
		wr.dispose();
		return bos.toByteArray();
	}
}
