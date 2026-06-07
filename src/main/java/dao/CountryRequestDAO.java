package dao;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import model.CountryRequest;

/**
 * Data Access Object for CountryRequest entity.
 */
public class CountryRequestDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a country request to the database.
	 * 
	 * @param countryRequest the request to save
	 */
	public void saveRequest(CountryRequest countryRequest) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(countryRequest);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
		} finally {
			em.close();
		}
	}
}