package servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.CountryDAO;
import model.Country;

/**
 * Servlet handling requests for the countries display page.
 */
@WebServlet("/countries")
public class CountriesServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final CountryDAO countryDAO = new CountryDAO();

	/**
	 * Handles GET requests to retrieve and display lists of countries categorized
	 * by region.
	 *
	 * @param request  the HttpServletRequest object
	 * @param response the HttpServletResponse object
	 * @throws ServletException if a servlet-specific error occurs
	 * @throws IOException      if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		List<Country> allCountries = countryDAO.findAll();
		List<Country> popularCountries = countryDAO.findPopularCountries();
		List<Country> europeCountries = countryDAO.findByRegion("Europe");
		List<Country> asiaCountries = countryDAO.findByRegion("Asia");
		List<Country> americaCountries = countryDAO.findByRegion("America");
		List<Country> africaCountries = countryDAO.findByRegion("Africa");

		request.setAttribute("allCountries", allCountries);
		request.setAttribute("popularCountries", popularCountries);
		request.setAttribute("europeCountries", europeCountries);
		request.setAttribute("asiaCountries", asiaCountries);
		request.setAttribute("americaCountries", americaCountries);
		request.setAttribute("africaCountries", africaCountries);

		request.getRequestDispatcher("/countries.jsp").forward(request, response);
	}
}