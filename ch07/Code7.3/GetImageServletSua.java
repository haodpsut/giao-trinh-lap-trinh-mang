// Code 7.3, ban sua: khai dung image/png, chon phong chu co that tren may chu
// (thu lan luot, cuoi cung la phong logic "Serif" luon co), anh khong can kenh trong suot,
// giai phong Graphics, va cho trinh duyet dem lai anh trong mot gio.
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/GetImageSua")
public class GetImageServletSua extends HttpServlet {
	private static final long serialVersionUID = 1L;

//@anhsuaA
	static String chonPhongChu(String... uuTien) {
		List<String> coSan = Arrays.asList(GraphicsEnvironment
				.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
		for (String ten : uuTien) {
			if (coSan.contains(ten)) return ten;
		}
		return Font.SERIF;   // phong logic, JVM nao cung co
	}

	@Override
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("image/png");
		response.setHeader("Cache-Control", "max-age=3600");
		BufferedImage img = new BufferedImage(400, 400,
				BufferedImage.TYPE_INT_RGB);   // khong can kenh alpha
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setColor(Color.LIGHT_GRAY);
			g.fillRect(0, 0, 400, 400);
			g.setColor(Color.BLUE);
			String ten = chonPhongChu("Edwardian Script ITC", "Brush Script MT");
			g.setFont(new Font(ten, Font.PLAIN, 160));
			g.drawString("Hello", 30, 300);
		} finally {
			g.dispose();
		}
		ImageIO.write(img, "png", response.getOutputStream());
	}
//@anhsuaB
}
