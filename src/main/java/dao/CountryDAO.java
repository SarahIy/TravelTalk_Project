package dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import model.Country;

/**
 * Data Access Object for Country entity.
 */
public class CountryDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a country to the database.
	 * 
	 * @param country the country to save
	 */
	public void saveCountry(Country country) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(country);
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

	/**
	 * Finds a country by its slug.
	 * 
	 * @param slug the country slug
	 * @return the Country object or null if not found
	 */
	public Country findBySlug(String slug) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Country> query = em.createQuery("SELECT c FROM Country c WHERE c.slug = :slug", Country.class);
			query.setParameter("slug", slug);
			return query.getSingleResult();
		} catch (NoResultException e) {
			return null;
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves all countries.
	 * 
	 * @return list of all countries
	 */
	public List<Country> findAll() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Country> query = em.createQuery("SELECT c FROM Country c ORDER BY c.nameHe ASC", Country.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves popular countries.
	 * 
	 * @return list of popular countries
	 */
	public List<Country> findPopularCountries() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Country> query = em
					.createQuery("SELECT c FROM Country c WHERE c.popular = true ORDER BY c.nameHe ASC", Country.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves countries by region.
	 * 
	 * @param region the region to filter by
	 * @return list of countries in the region
	 */
	public List<Country> findByRegion(String region) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Country> query = em.createQuery(
					"SELECT c FROM Country c WHERE c.region = :region ORDER BY c.nameHe ASC", Country.class);
			query.setParameter("region", region);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
}
