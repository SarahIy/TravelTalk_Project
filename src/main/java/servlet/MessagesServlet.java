package servlet;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.PrivateMessage;
import model.User;
import service.PrivateMessageService;

/**
 * Servlet handling the display of private messages and conversations.
 */
@WebServlet("/messages")
public class MessagesServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final PrivateMessageService privateMessageService = new PrivateMessageService();

	/**
	 * Handles GET requests to load and display private conversations for the
	 * logged-in user.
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
			response.sendRedirect("index.jsp");
			return;
		}

		User loggedInUser = (User) session.getAttribute("loggedInUser");

		String selectedUsername = request.getParameter("user");
		if (selectedUsername != null) {
			selectedUsername = selectedUsername.trim();
		}

		List<User> conversationUsers = privateMessageService.getConversationUsers(loggedInUser);
		List<PrivateMessage> conversation = privateMessageService.getConversation(loggedInUser, selectedUsername);
		Map<Integer, PrivateMessage> lastMessageMap = privateMessageService.getLastMessageByUser(loggedInUser);

		request.setAttribute("conversationUsers", conversationUsers);
		request.setAttribute("conversation", conversation);
		request.setAttribute("selectedUsername", selectedUsername);
		request.setAttribute("lastMessageMap", lastMessageMap);

		request.getRequestDispatcher("/messages.jsp").forward(request, response);
	}
}