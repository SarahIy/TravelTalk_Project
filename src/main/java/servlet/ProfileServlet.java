package servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.util.List;
import model.Post;
import service.PostService;

import model.User;
import service.UserService;

/**
 * Servlet handling user profile display and updates.
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();
	private final PostService postService = new PostService();

	/**
	 * Handles GET requests to display the user's profile and their posts.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("loggedInUser") == null) {
			response.sendRedirect("login");
			return;
		}

		Integer userId = (Integer) session.getAttribute("userId");
		User user = userService.getUserById(userId);

		if (user == null) {
			response.sendRedirect("login");
			return;
		}

		session.setAttribute("loggedInUser", user);
		request.setAttribute("user", user);

		List<Post> myPosts = postService.getPostsByUser(user);
		request.setAttribute("myPosts", myPosts);

		request.getRequestDispatcher("/profile.jsp").forward(request, response);
	}

	/**
	 * Handles POST requests to update the user's profile information.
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

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("loggedInUser") == null) {
			response.sendRedirect("login");
			return;
		}

		Integer userId = (Integer) session.getAttribute("userId");

		String fullName = request.getParameter("fullName");
		String username = request.getParameter("username");
		String email = request.getParameter("email");
		String bio = request.getParameter("bio");
		String location = request.getParameter("location");

		String result = userService.updateProfile(userId, fullName, username, email, bio, location);

		if ("SUCCESS".equals(result)) {
			User updatedUser = userService.getUserById(userId);
			session.setAttribute("loggedInUser", updatedUser);
			response.sendRedirect("profile");
			return;
		}

		User user = userService.getUserById(userId);
		request.setAttribute("user", user);
		request.setAttribute("errorMessage", result);
		request.getRequestDispatcher("/profile.jsp").forward(request, response);
	}
}