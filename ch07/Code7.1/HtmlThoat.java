// Code 7.1: thoat ky tu HTML truoc khi in du lieu do nguoi dung gui vao trang,
// chan tiem ma kich ban (XSS). Dung chung cho moi servlet cua chuong.
public final class HtmlThoat {
	private HtmlThoat() {
	}

//@thoatA
	// Doi nam ky tu co nghia trong HTML thanh thuc the; null thanh chuoi rong.
	public static String thoat(String s) {
		if (s == null) {
			return "";
		}
		StringBuilder b = new StringBuilder(s.length() + 16);
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
				case '<': b.append("&lt;"); break;
				case '>': b.append("&gt;"); break;
				case '&': b.append("&amp;"); break;
				case '"': b.append("&quot;"); break;
				case '\'': b.append("&#39;"); break;
				default: b.append(c);
			}
		}
		return b.toString();
	}
//@thoatB
}
