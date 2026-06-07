package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.User;
import service.UserService;
import service.PrivateMessageService;

/**
 * Servlet handling user authentication and login operations.
 */

public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();

	private final PrivateMessageService privateMessageService = new PrivateMessageService();

	/**
	 * Handles GET requests to display the login page.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/index.jsp").forward(request, response);
	}

	/**
	 * Handles POST requests to authenticate the user and establish a session.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String username = request.getParameter("username");
		String password = request.getParameter("password");

		User user = userService.loginUser(username, password);

		if (user != null) {
			HttpSession session = request.getSession();

			session.setAttribute("loggedInUser", user);
			session.setAttribute("username", user.getUsername());
			session.setAttribute("userId", user.getUserId());

			privateMessageService.cleanupMessagesForUser(user.getUserId());

			String redirectAfterLogin = (String) session.getAttribute("redirectAfterLogin");

			if (redirectAfterLogin != null && !redirectAfterLogin.trim().isEmpty()) {
				session.removeAttribute("redirectAfterLogin");
				response.sendRedirect(request.getContextPath() + redirectAfterLogin);
			} else {
				response.sendRedirect(request.getContextPath() + "/countries");
			}

			return;
		}

		request.setAttribute("errorMessage", "שם משתמש או סיסמה שגויים");
		request.setAttribute("username", username);
		request.getRequestDispatcher("/index.jsp").forward(request, response);
	}
}