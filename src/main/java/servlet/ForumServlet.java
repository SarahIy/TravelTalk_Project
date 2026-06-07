package servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import dao.CommentDAO;
import dao.CountryDAO;
import dao.ForumTopicDAO;
import dao.PostDAO;
import model.Comment;
import model.Country;
import model.ForumTopic;
import model.Post;
import model.User;

/**
 * Servlet handling requests for the forum page, including posting messages and
 * comments.
 */
@WebServlet("/forum")
public class ForumServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final CountryDAO countryDAO = new CountryDAO();
	private final ForumTopicDAO forumTopicDAO = new ForumTopicDAO();
	private final PostDAO postDAO = new PostDAO();
	private final CommentDAO commentDAO = new CommentDAO();

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	/**
	 * Handles GET requests to display the forum or load posts via AJAX.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String ajax = request.getParameter("ajax");

		if ("true".equals(ajax)) {
			loadPostsPanelAjax(request, response);
			return;
		}

		loadForumPage(request, response);
	}

	/**
	 * Handles POST requests for adding topics, posts, and comments.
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

		String action = request.getParameter("action");
		String slug = request.getParameter("country");

		if (slug == null || slug.trim().isEmpty()) {
			response.sendRedirect(request.getContextPath() + "/countries");
			return;
		}

		Country selectedCountry = countryDAO.findBySlug(slug);

		if (selectedCountry == null) {
			response.sendRedirect(request.getContextPath() + "/countries");
			return;
		}

		ensureDefaultTopicsForCountry(selectedCountry);

		HttpSession session = request.getSession(false);
		User loggedInUser = null;

		if (session != null) {
			loggedInUser = (User) session.getAttribute("loggedInUser");
		}

		if (loggedInUser == null) {
			response.sendRedirect(request.getContextPath() + "/");
			return;
		}

		if ("addTopic".equals(action)) {
			boolean ajaxRequest = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
			String topicTitle = request.getParameter("topicTitle");

			if (topicTitle == null || topicTitle.trim().isEmpty()) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"יש להזין כותרת לנושא\"}");
					return;
				}
				request.setAttribute("formError", "יש להזין כותרת לנושא");
				loadForumPage(request, response);
				return;
			}

			ForumTopic existingTopic = forumTopicDAO.findByTitleAndCountry(topicTitle.trim(), selectedCountry);

			if (existingTopic != null) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"הנושא כבר קיים\"}");
					return;
				}
				response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug())
						+ "&topicId=" + existingTopic.getTopicId() + "&scrollTo=topic-" + existingTopic.getTopicId());
				return;
			}

			ForumTopic newTopic = new ForumTopic();
			newTopic.setTitle(topicTitle.trim());
			newTopic.setCountry(selectedCountry);

			forumTopicDAO.saveForumTopic(newTopic);

			ForumTopic savedTopic = forumTopicDAO.findByTitleAndCountry(topicTitle.trim(), selectedCountry);

			if (ajaxRequest) {
				response.setContentType("application/json;charset=UTF-8");
				if (savedTopic != null) {
					String titleEscaped = escapeJson(savedTopic.getTitle());
					response.getWriter().write("{\"status\":\"SUCCESS\"," + "\"topicId\":\"" + savedTopic.getTopicId()
							+ "\"," + "\"title\":\"" + titleEscaped + "\"}");
				} else {
					response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"שגיאה בשמירת הנושא\"}");
				}
				return;
			}

			if (savedTopic != null) {
				response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug())
						+ "&topicId=" + savedTopic.getTopicId() + "&scrollTo=topic-" + savedTopic.getTopicId());
				return;
			}

			response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug())
					+ "&scrollTo=topicsList");
			return;
		}

		if ("addPost".equals(action)) {
			boolean ajaxRequest = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
			String topicIdStr = request.getParameter("topicId");
			String postContent = request.getParameter("postContent");

			if (topicIdStr == null || topicIdStr.trim().isEmpty()) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"לא נבחר נושא לפוסט\"}");
					return;
				}
				request.setAttribute("formError", "לא נבחר נושא לפוסט");
				loadForumPage(request, response);
				return;
			}

			if (postContent == null || postContent.trim().isEmpty()) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"יש למלא תוכן לפוסט\"}");
					return;
				}
				request.setAttribute("formError", "יש למלא תוכן לפוסט");
				loadForumPage(request, response);
				return;
			}

			Integer topicId;

			try {
				topicId = Integer.parseInt(topicIdStr);
			} catch (NumberFormatException e) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"נושא לא תקין\"}");
					return;
				}
				request.setAttribute("formError", "נושא לא תקין");
				loadForumPage(request, response);
				return;
			}

			List<ForumTopic> topics = forumTopicDAO.findByCountry(selectedCountry);
			ForumTopic selectedTopic = null;

			for (ForumTopic topic : topics) {
				if (topic.getTopicId().equals(topicId)) {
					selectedTopic = topic;
					break;
				}
			}

			if (selectedTopic == null) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"הנושא שנבחר לא נמצא\"}");
					return;
				}
				request.setAttribute("formError", "הנושא שנבחר לא נמצא");
				loadForumPage(request, response);
				return;
			}

			Post post = new Post();
			post.setTopic(selectedTopic);
			post.setUser(loggedInUser);
			post.setTitle("פוסט");
			post.setContent(postContent.trim());
			post.setCreatedAt(LocalDateTime.now());

			postDAO.savePost(post);

			if (ajaxRequest) {
				response.setContentType("application/json;charset=UTF-8");
				String escapedContent = escapeJson(post.getContent());
				String formattedDate = post.getCreatedAt() != null ? post.getCreatedAt().format(DATE_FORMATTER) : "";
				String usernameStr = escapeJson(loggedInUser.getUsername());
				String profileColor = loggedInUser.getProfileColor() != null
						? escapeJson(loggedInUser.getProfileColor())
						: "#E1306C";
				String initial = usernameStr.length() > 0 ? usernameStr.substring(0, 1).toUpperCase() : "";

				response.getWriter()
						.write("{\"status\":\"SUCCESS\"," + "\"postId\":\"" + post.getPostId() + "\","
								+ "\"content\":\"" + escapedContent + "\"," + "\"createdAt\":\"" + formattedDate + "\","
								+ "\"username\":\"" + usernameStr + "\"," + "\"profileColor\":\"" + profileColor + "\","
								+ "\"initial\":\"" + initial + "\"," + "\"topicTitle\":\""
								+ escapeJson(selectedTopic.getTitle()) + "\"}");
				return;
			}

			String scrollTarget = post.getPostId() != null ? "post-" + post.getPostId() : "newPostForm";

			response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug())
					+ "&topicId=" + selectedTopic.getTopicId() + "&scrollTo=" + encode(scrollTarget));
			return;
		}

		if ("addComment".equals(action)) {
			boolean ajaxRequest = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
			String postIdStr = request.getParameter("postId");
			String commentContent = request.getParameter("commentContent");

			if (postIdStr == null || postIdStr.trim().isEmpty()) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"לא נבחר פוסט לתגובה\"}");
					return;
				}
				request.setAttribute("formError", "לא נבחר פוסט לתגובה");
				loadForumPage(request, response);
				return;
			}

			if (commentContent == null || commentContent.trim().isEmpty()) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"יש לכתוב תגובה\"}");
					return;
				}
				request.setAttribute("formError", "יש לכתוב תגובה");
				loadForumPage(request, response);
				return;
			}

			Integer postId;

			try {
				postId = Integer.parseInt(postIdStr);
			} catch (NumberFormatException e) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"פוסט לא תקין\"}");
					return;
				}
				request.setAttribute("formError", "פוסט לא תקין");
				loadForumPage(request, response);
				return;
			}

			List<ForumTopic> topics = forumTopicDAO.findByCountry(selectedCountry);
			Post selectedPost = null;
			ForumTopic selectedTopic = null;

			for (ForumTopic topic : topics) {
				List<Post> topicPosts = postDAO.findByTopic(topic);

				for (Post post : topicPosts) {
					if (post.getPostId().equals(postId)) {
						selectedPost = post;
						selectedTopic = topic;
						break;
					}
				}

				if (selectedPost != null) {
					break;
				}
			}

			if (selectedPost == null) {
				if (ajaxRequest) {
					response.setContentType("application/json;charset=UTF-8");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"הפוסט שנבחר לא נמצא\"}");
					return;
				}
				request.setAttribute("formError", "הפוסט שנבחר לא נמצא");
				loadForumPage(request, response);
				return;
			}

			Comment comment = new Comment();
			comment.setPost(selectedPost);
			comment.setUser(loggedInUser);
			comment.setContent(commentContent.trim());
			comment.setCreatedAt(LocalDateTime.now());

			commentDAO.saveComment(comment);

			if (ajaxRequest) {
				response.setContentType("application/json;charset=UTF-8");
				String escapedContent = escapeJson(comment.getContent());
				String formattedDate = comment.getCreatedAt() != null ? comment.getCreatedAt().format(DATE_FORMATTER)
						: "";
				String usernameStr = escapeJson(loggedInUser.getUsername());
				response.getWriter().write("{\"status\":\"SUCCESS\"," + "\"content\":\"" + escapedContent + "\","
						+ "\"createdAt\":\"" + formattedDate + "\"," + "\"username\":\"" + usernameStr + "\"}");
				return;
			}

			response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug())
					+ "&topicId=" + selectedTopic.getTopicId() + "&scrollTo=comment-form-" + selectedPost.getPostId());
			return;
		}

		response.sendRedirect(request.getContextPath() + "/forum?country=" + encode(selectedCountry.getSlug()));
	}

	/**
	 * Loads the initial forum page data and forwards to the JSP.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	private void loadForumPage(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String slug = request.getParameter("country");

		if (slug == null || slug.trim().isEmpty()) {
			response.sendRedirect(request.getContextPath() + "/countries");
			return;
		}

		Country selectedCountry = countryDAO.findBySlug(slug);

		if (selectedCountry == null) {
			response.sendRedirect(request.getContextPath() + "/countries");
			return;
		}

		ensureDefaultTopicsForCountry(selectedCountry);

		List<ForumTopic> topics = forumTopicDAO.findByCountry(selectedCountry);

		ForumTopic selectedTopic = null;
		String topicIdParam = request.getParameter("topicId");

		if (topicIdParam != null && !topicIdParam.trim().isEmpty()) {
			try {
				Integer topicId = Integer.parseInt(topicIdParam);

				for (ForumTopic topic : topics) {
					if (topic.getTopicId().equals(topicId)) {
						selectedTopic = topic;
						break;
					}
				}
			} catch (NumberFormatException e) {
			}
		}

		if (selectedTopic == null && !topics.isEmpty()) {
			selectedTopic = topics.get(0);
		}

		List<Post> posts = null;
		Map<Integer, List<Comment>> commentsByPostId = new LinkedHashMap<Integer, List<Comment>>();

		if (selectedTopic != null) {
			posts = postDAO.findByTopic(selectedTopic);

			for (Post post : posts) {
				List<Comment> comments = commentDAO.findByPost(post);
				commentsByPostId.put(post.getPostId(), comments);
			}
		}

		request.setAttribute("selectedCountry", selectedCountry);
		request.setAttribute("topics", topics);
		request.setAttribute("selectedTopic", selectedTopic);
		request.setAttribute("posts", posts);
		request.setAttribute("commentsByPostId", commentsByPostId);

		request.getRequestDispatcher("/forum.jsp").forward(request, response);
	}

	/**
	 * Loads the posts panel via AJAX and writes the HTML response.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws IOException if an I/O error occurs
	 */
	private void loadPostsPanelAjax(HttpServletRequest request, HttpServletResponse response) throws IOException {

		String slug = request.getParameter("country");

		if (slug == null || slug.trim().isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}

		Country selectedCountry = countryDAO.findBySlug(slug);

		if (selectedCountry == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		ensureDefaultTopicsForCountry(selectedCountry);

		List<ForumTopic> topics = forumTopicDAO.findByCountry(selectedCountry);

		ForumTopic selectedTopic = null;
		String topicIdParam = request.getParameter("topicId");

		if (topicIdParam != null && !topicIdParam.trim().isEmpty()) {
			try {
				Integer topicId = Integer.parseInt(topicIdParam);

				for (ForumTopic topic : topics) {
					if (topic.getTopicId().equals(topicId)) {
						selectedTopic = topic;
						break;
					}
				}
			} catch (NumberFormatException e) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}
		}

		if (selectedTopic == null && !topics.isEmpty()) {
			selectedTopic = topics.get(0);
		}

		List<Post> posts = null;
		Map<Integer, List<Comment>> commentsByPostId = new LinkedHashMap<Integer, List<Comment>>();

		if (selectedTopic != null) {
			posts = postDAO.findByTopic(selectedTopic);

			for (Post post : posts) {
				List<Comment> comments = commentDAO.findByPost(post);
				commentsByPostId.put(post.getPostId(), comments);
			}
		}

		HttpSession session = request.getSession(false);
		User loggedInUser = null;

		if (session != null) {
			loggedInUser = (User) session.getAttribute("loggedInUser");
		}

		response.setContentType("text/html; charset=UTF-8");
		response.getWriter()
				.write(buildPostsPanelHtml(selectedCountry, selectedTopic, posts, commentsByPostId, loggedInUser));
	}

	/**
	 * Builds the HTML representation of the posts panel for a specific topic.
	 *
	 * @param selectedCountry  the selected Country
	 * @param selectedTopic    the selected ForumTopic
	 * @param posts            the list of Posts
	 * @param commentsByPostId map of Comments grouped by post ID
	 * @param loggedInUser     the currently logged-in user
	 * @return the generated HTML string
	 */
	private String buildPostsPanelHtml(Country selectedCountry, ForumTopic selectedTopic, List<Post> posts,
			Map<Integer, List<Comment>> commentsByPostId, User loggedInUser) {

		StringBuilder html = new StringBuilder();

		html.append("<div class=\"posts-panel-head\" id=\"postsPanelHead\">");
		html.append("<div>");
		html.append("<span class=\"posts-panel-badge\">").append(escapeHtml(selectedCountry.getNameHe()))
				.append("</span>");

		if (selectedTopic != null) {
			html.append("<h2>").append(escapeHtml(selectedTopic.getTitle())).append("</h2>");
			html.append("<p>כאן מוצגים כל הפוסטים של הנושא שנבחר</p>");
		} else {
			html.append("<h2>בחרי נושא</h2>");
			html.append("<p>כאן יוצגו הפוסטים של הנושא שנבחר</p>");
		}

		html.append("</div>");

		if (selectedTopic != null) {
			html.append(
					"<button class=\"add-post-btn\" type=\"button\" onclick=\"togglePostForm()\">+ פוסט חדש</button>");
		}

		html.append("</div>");

		if (selectedTopic != null) {
			html.append(
					"<form id=\"newPostForm\" class=\"new-topic-form forum-save-scroll-form\" action=\"forum\" method=\"post\" style=\"margin-bottom: 22px;\">");
			html.append("<input type=\"hidden\" name=\"action\" value=\"addPost\">");
			html.append("<input type=\"hidden\" name=\"country\" value=\"")
					.append(escapeHtml(selectedCountry.getSlug())).append("\">");
			html.append("<input type=\"hidden\" name=\"topicId\" value=\"").append(selectedTopic.getTopicId())
					.append("\">");

			html.append("<div class=\"new-topic-form-grid\">");
			html.append("<textarea name=\"postContent\" placeholder=\"כתבי כאן את תוכן הפוסט...\" required ");
			html.append(
					"style=\"min-height: 140px; border: 1px solid #dddddf; border-radius: 16px; padding: 16px; font-family: inherit; font-size: 1rem; background: #fafafe; outline: none; resize: vertical;\"></textarea>");
			html.append("</div>");

			html.append("<div class=\"new-topic-form-actions\">");
			html.append("<button type=\"submit\" class=\"save-topic-btn\">פרסם פוסט</button>");
			html.append(
					"<button type=\"button\" class=\"cancel-topic-btn\" onclick=\"togglePostForm()\">ביטול</button>");
			html.append("</div>");
			html.append("</form>");
		}

		html.append("<div class=\"posts-list\" id=\"postsList\">");

		if (selectedTopic == null) {
			html.append("<div class=\"empty-posts-state\">");
			html.append("<h3>אין נושא נבחר</h3>");
			html.append("<p>בחרי נושא מצד ימין כדי לראות את כל הפוסטים שלו</p>");
			html.append("</div>");
		} else if (posts != null && !posts.isEmpty()) {
			for (Post post : posts) {
				String postUsername = post.getUser() != null ? post.getUser().getUsername() : "";
				String postUserLink = "profile";

				if (loggedInUser != null && post.getUser() != null
						&& !postUsername.equals(loggedInUser.getUsername())) {
					postUserLink = "messages?user=" + encode(postUsername);
				}

				String profileColor = "#E1306C";
				if (post.getUser() != null && post.getUser().getProfileColor() != null
						&& !post.getUser().getProfileColor().trim().isEmpty()) {
					profileColor = post.getUser().getProfileColor();
				}

				String postInitial = "?";
				if (postUsername != null && !postUsername.isEmpty()) {
					postInitial = postUsername.substring(0, 1).toUpperCase();
				}

				html.append("<div class=\"post-card\" id=\"post-").append(post.getPostId()).append("\">");

				html.append("<div class=\"post-card-top\">");
				html.append("<div class=\"post-user\">");

				html.append("<div class=\"post-avatar clickable-user\" ").append("onclick=\"location.href='")
						.append(escapeHtmlAttribute(postUserLink)).append("'\" ").append("style=\"background:")
						.append(escapeHtmlAttribute(profileColor)).append(";\">").append(escapeHtml(postInitial))
						.append("</div>");

				html.append("<div class=\"post-user-info\">");
				html.append("<h3 class=\"post-user-name clickable-user\" onclick=\"location.href='")
						.append(escapeHtmlAttribute(postUserLink)).append("'\">").append(escapeHtml(postUsername))
						.append("</h3>");

				html.append("<span>").append(
						post.getCreatedAt() != null ? escapeHtml(post.getCreatedAt().format(DATE_FORMATTER)) : "")
						.append("</span>");
				html.append("</div>");

				html.append("</div>");

				html.append("<div class=\"post-tag\">").append(escapeHtml(selectedTopic.getTitle())).append("</div>");

				html.append("</div>");

				html.append("<div class=\"post-body\">");
				html.append("<p class=\"post-content\">").append(escapeHtml(post.getContent())).append("</p>");
				html.append("</div>");

				html.append("<div class=\"comments-preview\">");

				List<Comment> postComments = commentsByPostId != null ? commentsByPostId.get(post.getPostId()) : null;

				if (postComments != null && !postComments.isEmpty()) {
					for (Comment comment : postComments) {
						String commentUsername = comment.getUser() != null ? comment.getUser().getUsername() : "";
						String commentUserLink = "profile";

						if (loggedInUser != null && comment.getUser() != null
								&& !commentUsername.equals(loggedInUser.getUsername())) {
							commentUserLink = "messages?user=" + encode(commentUsername);
						}

						html.append("<div class=\"comment-item\">");

						html.append("<span class=\"comment-user clickable-user\" onclick=\"location.href='")
								.append(escapeHtmlAttribute(commentUserLink)).append("'\">")
								.append(escapeHtml(commentUsername)).append(":</span>");

						html.append("<span class=\"comment-text\">").append(escapeHtml(comment.getContent()))
								.append("</span>");

						html.append("<div style=\"margin-top: 6px; font-size: 0.82rem; color: #8a8a95;\">")
								.append(comment.getCreatedAt() != null
										? escapeHtml(comment.getCreatedAt().format(DATE_FORMATTER))
										: "")
								.append("</div>");

						html.append("</div>");
					}
				} else {
					html.append("<div class=\"comment-item\">אין תגובות עדיין</div>");
				}

				html.append("</div>");

				html.append("<form action=\"forum\" method=\"post\" id=\"comment-form-").append(post.getPostId())
						.append("\" class=\"forum-save-scroll-form\" style=\"margin-top: 14px;\">");

				html.append("<input type=\"hidden\" name=\"action\" value=\"addComment\">");
				html.append("<input type=\"hidden\" name=\"country\" value=\"")
						.append(escapeHtml(selectedCountry.getSlug())).append("\">");
				html.append("<input type=\"hidden\" name=\"postId\" value=\"").append(post.getPostId()).append("\">");

				html.append("<div style=\"display: flex; gap: 10px; align-items: center; flex-wrap: wrap;\">");

				html.append("<textarea name=\"commentContent\" placeholder=\"כתבי תגובה...\" required ");
				html.append(
						"style=\"flex: 1; min-height: 60px; border: 1px solid #dddddf; border-radius: 14px; padding: 12px; font-family: inherit; font-size: 0.95rem; background: #fafafe; outline: none; resize: vertical;\"></textarea>");

				html.append("<button type=\"submit\" ");
				html.append(
						"style=\"border: none; border-radius: 14px; padding: 12px 18px; color: #fff; font-family: inherit; font-size: 0.95rem; font-weight: 700; cursor: pointer; background: linear-gradient(135deg, #7c3aed, #ec4899, #f97316);\">");
				html.append("שלח");
				html.append("</button>");

				html.append("</div>");
				html.append("</form>");
				html.append("</div>");
			}
		} else {
			html.append("<div class=\"empty-posts-state\">");
			html.append("<h3>אין פוסטים עדיין</h3>");
			html.append("<p>עדיין לא נכתבו פוסטים בנושא הזה</p>");
			html.append("</div>");
		}

		html.append("</div>");

		return html.toString();
	}

	/**
	 * Ensures default topics exist for the given country.
	 *
	 * @param country the Country object
	 */
	private void ensureDefaultTopicsForCountry(Country country) {
		createTopicIfMissing("קניות", country);
		createTopicIfMissing("מסעדות", country);
		createTopicIfMissing("אטרקציות", country);
	}

	/**
	 * Creates a topic if it does not already exist.
	 *
	 * @param title   the topic title
	 * @param country the Country object
	 */
	private void createTopicIfMissing(String title, Country country) {
		ForumTopic existingTopic = forumTopicDAO.findByTitleAndCountry(title, country);

		if (existingTopic == null) {
			ForumTopic topic = new ForumTopic();
			topic.setTitle(title);
			topic.setCountry(country);
			forumTopicDAO.saveForumTopic(topic);
		}
	}

	/**
	 * URL encodes the given string.
	 *
	 * @param value the string to encode
	 * @return the encoded string
	 */
	private String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	/**
	 * Escapes HTML characters in the given string.
	 *
	 * @param value the string to escape
	 * @return the escaped string
	 */
	private String escapeHtml(String value) {
		if (value == null) {
			return "";
		}

		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#39;");
	}

	/**
	 * Escapes HTML characters for an HTML attribute.
	 *
	 * @param value the string to escape
	 * @return the escaped string
	 */
	private String escapeHtmlAttribute(String value) {
		return escapeHtml(value);
	}

	/**
	 * Escapes specific characters in a string to safely include it in a JSON
	 * response.
	 *
	 * @param text the string to escape
	 * @return the escaped JSON string
	 */
	private String escapeJson(String text) {
		if (text == null) {
			return "";
		}
		return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "\\n");
	}
}