package servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.User;
import service.PrivateMessageService;

/**
 * Servlet handling requests to delete private messages.
 */
@WebServlet("/deleteMessage")
public class DeleteMessageServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final PrivateMessageService privateMessageService = new PrivateMessageService();

	/**
	 * Handles POST requests for deleting a specific private message.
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
			response.sendRedirect("index.jsp");
			return;
		}

		User loggedInUser = (User) session.getAttribute("loggedInUser");

		String messageIdParam = request.getParameter("messageId");
		String receiverUsername = request.getParameter("receiverUsername");

		Integer messageId = null;
		try {
			messageId = Integer.valueOf(messageIdParam);
		} catch (Exception e) {
			session.setAttribute("messageError", "אירעה שגיאה במחיקת ההודעה");
		}

		if (messageId != null) {
			String result = privateMessageService.deleteMessage(messageId, loggedInUser);

			if (!"SUCCESS".equals(result)) {
				session.setAttribute("messageError", result);
			}
		}

		String encodedUsername = receiverUsername == null ? ""
				: URLEncoder.encode(receiverUsername, StandardCharsets.UTF_8.toString());

		response.sendRedirect("messages?user=" + encodedUsername);
	}
}