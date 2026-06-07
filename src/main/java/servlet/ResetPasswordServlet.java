package servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import service.UserService;

/**
 * Servlet handling the final step of the password reset process.
 */
@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();

	/**
	 * Handles POST requests to apply a new password for a user.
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
		String newPassword = request.getParameter("newPassword");
		String confirmPassword = request.getParameter("confirmPassword");

		String result = userService.resetPassword(username, newPassword, confirmPassword);

		if ("success".equals(result)) {
			response.sendRedirect(request.getContextPath() + "/login");
		} else {
			request.setAttribute("username", username);
			request.setAttribute("errorMessage", result);
			request.getRequestDispatcher("/resetPassword.jsp").forward(request, response);
		}
	}
}