package servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import service.UserService;

/**
 * Servlet handling requests for the password recovery process.
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();

	/**
	 * Handles GET requests to display the forgot password form.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
	}

	/**
	 * Handles POST requests to verify user credentials before allowing a password
	 * reset.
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
		String email = request.getParameter("email");

		boolean exists = userService.checkUserForPasswordReset(username, email);

		if (exists) {
			request.setAttribute("username", username);
			request.getRequestDispatcher("/resetPassword.jsp").forward(request, response);
		} else {
			request.setAttribute("errorMessage", "שם המשתמש או האימייל שגויים");
			request.setAttribute("username", username);
			request.setAttribute("email", email);
			request.getRequestDispatcher("/forgotPassword.jsp").forward(request, response);
		}
	}
}