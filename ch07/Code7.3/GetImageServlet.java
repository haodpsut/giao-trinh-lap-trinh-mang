// Code 7.3 (code mau tren lop). Giu nguyen logic; chi ngat dong dai.
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//@anhA
@WebServlet("/GetImageServlet")
public class GetImageServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public GetImageServlet() {
		super();
	}

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("image/apng");
		BufferedImage img = new BufferedImage(400, 400,
				BufferedImage.TYPE_4BYTE_ABGR);
		Graphics g = img.getGraphics();
		g.setColor(Color.LIGHT_GRAY);
		g.fillRect(0, 0, 400, 400);
		g.setColor(Color.BLUE);
		g.setFont(new Font("Edwardian Script ITC", Font.PLAIN, 200));
		g.drawString("Hello", 30, 300);
		ImageIO.write(img, "png", response.getOutputStream());
	}
//@anhB

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
