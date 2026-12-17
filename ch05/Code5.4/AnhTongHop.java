package Buoi07;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

// Lop do: sinh ANH TONG HOP gia mot man hinh lam viec, thay cho
// Robot.createScreenCapture (Robot can quyen Screen Recording tren macOS va can
// man hinh that). Anh tat dinh theo so khung k, gom:
//   nen desktop chuyen mau, thanh tac vu co dong ho (doi moi 10 khung = 1 s),
//   cua so soan thao: cac dong "chu" (khoi xam), moi khung go them mot "chu",
//   moi 50 khung cuon trang (thay doi lon); mot cua so anh (nhieu chi tiet,
//   kho nen); con tro chuot di chuyen moi khung.
public class AnhTongHop {
	final int w, h;
	final BufferedImage anhNen;           // vung "anh chup" co dinh, nhieu chi tiet

	public AnhTongHop(int w, int h) {
		this.w = w;
		this.h = h;
		anhNen = new BufferedImage(w / 3, h / 2, BufferedImage.TYPE_INT_RGB);
		Random r = new Random(7);
		for (int y = 0; y < anhNen.getHeight(); y++)
			for (int x = 0; x < anhNen.getWidth(); x++) {
				int v = (int) (110 + 60 * Math.sin(x / 17.0) * Math.cos(y / 23.0));
				int n = r.nextInt(40) - 20;
				int R = clamp(v + n + 30), G = clamp(v + n), B = clamp(v + n - 40 + y / 6);
				anhNen.setRGB(x, y, (R << 16) | (G << 8) | B);
			}
	}

	static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}

	public BufferedImage khung(int k) {
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setPaint(new GradientPaint(0, 0, new Color(40, 70, 110), w, h,
				new Color(90, 120, 150)));
		g.fillRect(0, 0, w, h);
		// thanh tac vu + dong ho (so giay = k / 10)
		g.setColor(new Color(30, 30, 35));
		g.fillRect(0, h - 40, w, 40);
		for (int i = 0; i < 6; i++) {
			g.setColor(new Color(80 + 20 * i, 90, 120));
			g.fillRoundRect(60 + 50 * i, h - 34, 36, 28, 6, 6);
		}
		g.setColor(Color.WHITE);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		int giay = k / 10;
		g.drawString(String.format("10:%02d:%02d", (giay / 60) % 60, giay % 60),
				w - 90, h - 15);
		// cua so soan thao
		int x0 = w / 12, y0 = h / 10, cw = w / 2, ch = h * 7 / 10;
		g.setColor(new Color(225, 225, 228));
		g.fillRect(x0, y0, cw, 28);
		g.setColor(Color.WHITE);
		g.fillRect(x0, y0 + 28, cw, ch - 28);
		Random r = new Random(11 + 1000L * (k / 50));   // cuon trang moi 50 khung
		int dong = 0, soChu = 0, tong = 300 + (k % 50) * 1; // go 1 chu / khung
		for (int y = y0 + 44; y < y0 + ch - 16 && soChu < tong; y += 18, dong++) {
			int x = x0 + 14;
			while (x < x0 + cw - 60 && soChu < tong) {
				int dai = 12 + r.nextInt(50);
				g.setColor(dong % 7 == 0 ? new Color(30, 60, 140) : new Color(60, 60, 60));
				g.fillRect(x, y, dai, 8);
				x += dai + 7;
				soChu++;
			}
		}
		// cua so anh
		int ax = w * 2 / 3 - 40, ay = h / 6;
		g.setColor(new Color(225, 225, 228));
		g.fillRect(ax - 6, ay - 28, anhNen.getWidth() + 12, anhNen.getHeight() + 34);
		g.drawImage(anhNen, ax, ay, null);
		// con tro chuot
		int mx = (int) (w / 2 + w / 3 * Math.cos(k / 9.0));
		int my = (int) (h / 2 + h / 3 * Math.sin(k / 7.0));
		g.setColor(Color.BLACK);
		g.fillPolygon(new int[] {mx, mx, mx + 11}, new int[] {my, my + 17, my + 12}, 3);
		g.dispose();
		return img;
	}
}
