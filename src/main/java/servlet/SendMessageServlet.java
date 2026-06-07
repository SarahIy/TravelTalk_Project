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

import model.PrivateMessage;
import model.User;
import service.PrivateMessageService;

/**
 * Servlet handling the sending of private messages between users.
 */
@WebServlet("/sendMessage")
public class SendMessageServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final PrivateMessageService privateMessageService = new PrivateMessageService();

	/**
	 * Handles POST requests to send a private message, supporting both standard and
	 * AJAX requests.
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
		boolean ajaxRequest = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

		if (session == null || session.getAttribute("loggedInUser") == null) {
			if (ajaxRequest) {
				response.setContentType("application/json;charset=UTF-8");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"יש להתחבר למערכת\"}");
			} else {
				response.sendRedirect("index.jsp");
			}
			return;
		}

		User loggedInUser = (User) session.getAttribute("loggedInUser");

		String receiverUsername = request.getParameter("receiverUsername");
		String content = request.getParameter("content");

		PrivateMessage savedMessage = privateMessageService.sendMessageAndReturn(loggedInUser, receiverUsername,
				content);

		if (ajaxRequest) {
			response.setContentType("application/json;charset=UTF-8");

			if (savedMessage != null) {
				String escapedContent = escapeJson(
						savedMessage.getContent() == null ? "" : savedMessage.getContent().trim());
				response.getWriter().write("{\"status\":\"SUCCESS\",\"content\":\"" + escapedContent
						+ "\",\"messageId\":" + savedMessage.getMessageId() + "}");
			} else {
				String errorMessage = privateMessageService.getLastSendMessageError();
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"" + escapeJson(errorMessage) + "\"}");
			}
			return;
		}

		String encodedUsername = URLEncoder.encode(receiverUsername == null ? "" : receiverUsername,
				StandardCharsets.UTF_8.toString());

		if (savedMessage != null) {
			response.sendRedirect("messages?user=" + encodedUsername);
			return;
		}

		session.setAttribute("messageError", privateMessageService.getLastSendMessageError());
		response.sendRedirect("messages?user=" + encodedUsername);
	}

	/**
	 * Escapes specific characters in a string to safely include it in a JSON
	 * response.
	 *
	 * @param text the string to escape
	 * @return the escaped JSON string
	 */
	private String escapeJson(String text) {
		return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "\\n");
	}
}