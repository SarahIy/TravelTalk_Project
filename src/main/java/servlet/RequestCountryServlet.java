package servlet;

import java.io.IOException;
import java.time.LocalDateTime;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import dao.CountryRequestDAO;
import model.CountryRequest;
import model.User;

/**
 * Servlet handling requests for new countries to be added.
 */
@WebServlet("/requestCountry")
public class RequestCountryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final CountryRequestDAO countryRequestDAO = new CountryRequestDAO();

	/**
	 * Handles GET requests by redirecting to the countries page.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.sendRedirect(request.getContextPath() + "/countries");
	}

	/**
	 * Handles POST requests to submit a request for a new country.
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
		User loggedInUser = null;

		if (session != null) {
			loggedInUser = (User) session.getAttribute("loggedInUser");
		}

		if (loggedInUser == null) {
			response.sendRedirect(request.getContextPath() + "/");
			return;
		}

		String countryName = request.getParameter("countryName");

		if (countryName == null || countryName.trim().isEmpty()) {
			response.sendRedirect(request.getContextPath() + "/countries?countryRequestError=empty");
			return;
		}

		CountryRequest countryRequest = new CountryRequest();
		countryRequest.setCountryName(countryName.trim());
		countryRequest.setRequestedBy(loggedInUser.getUsername());
		countryRequest.setCreatedAt(LocalDateTime.now());

		countryRequestDAO.saveRequest(countryRequest);

		response.sendRedirect(request.getContextPath() + "/countries?countryRequestSuccess=true");
	}
}