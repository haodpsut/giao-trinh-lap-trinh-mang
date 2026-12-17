// Code 7.1: bo loc dat bang ma UTF-8 cho MOI yeu cau va tra loi cua ung dung, truoc khi
// toi bat ky servlet hay JSP nao. Servlet cu chi goi setContentType("text/html") (khong
// charset) van giu UTF-8, vi dac ta: setContentType khong kem charset khong doi bang ma da dat.
import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;

//@locA
@WebFilter("/*")
public class MaHoaFilter implements Filter {
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		request.setCharacterEncoding("UTF-8");    // than POST
		response.setCharacterEncoding("UTF-8");   // getWriter() ve sau
		long batDau = System.nanoTime();
		chain.doFilter(request, response);        // goi bo loc ke tiep hoac servlet
		long ms = (System.nanoTime() - batDau) / 1_000_000;
		if (ms > 1000) {
			request.getServletContext().log("yeu cau cham: " + ms + " ms");
		}
	}
}
//@locB
