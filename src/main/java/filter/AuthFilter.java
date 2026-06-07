package filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Filter to handle authentication and secure routes.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		// Initialization code if needed
	}

	/**
	 * Filters requests to ensure users are logged in before accessing restricted
	 * pages.
	 */
	@Override
	public void doFilter(javax.servlet.ServletRequest request, javax.servlet.ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;

		String path = req.getRequestURI().substring(req.getContextPath().length());

		boolean publicPage = path.equals("/") || path.equals("/login") || path.equals("/register")
				|| path.equals("/forgot-password") || path.equals("/reset-password") || path.equals("/index.jsp")
				|| path.equals("/register.jsp") || path.equals("/forgotPassword.jsp")
				|| path.equals("/resetPassword.jsp") || path.equals("/countries") || path.equals("/countries.jsp")
				|| path.startsWith("/css/") || path.startsWith("/images/") || path.startsWith("/js/");

		HttpSession session = req.getSession(false);
		boolean loggedIn = session != null && session.getAttribute("userId") != null;

		if (loggedIn || publicPage) {
			chain.doFilter(request, response);
		} else {
			String queryString = req.getQueryString();
			String targetUrl = path + (queryString != null ? "?" + queryString : "");

			HttpSession newSession = req.getSession();
			newSession.setAttribute("redirectAfterLogin", targetUrl);

			resp.sendRedirect(req.getContextPath() + "/login");
		}
	}
	
	// Cleanup code if needed
	@Override
	public void destroy() {
		
	}
}