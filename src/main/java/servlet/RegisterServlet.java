package servlet;

import java.io.IOException;
import service.UserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet handling the user registration process.
 */

public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();

	/**
	 * Handles GET requests to display the registration form.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/register.jsp").forward(request, response);
	}

	/**
	 * Handles POST requests to register a new user in the system.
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

		String fullName = request.getParameter("fullName");
		String username = request.getParameter("username");
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String confirmPassword = request.getParameter("confirmPassword");
		String terms = request.getParameter("terms");

		String result = userService.register(fullName, username, email, password, confirmPassword, terms);

		if ("SUCCESS".equals(result)) {
			response.sendRedirect("login");
			return;
		}

		request.setAttribute("errorMessage", result);
		request.setAttribute("fullName", fullName);
		request.setAttribute("username", username);
		request.setAttribute("email", email);

		request.getRequestDispatcher("/register.jsp").forward(request, response);
	}
}