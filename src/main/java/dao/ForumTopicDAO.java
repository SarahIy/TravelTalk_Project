package dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import model.Country;
import model.ForumTopic;

/**
 * Data Access Object for ForumTopic entity.
 */
public class ForumTopicDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a forum topic to the database.
	 * 
	 * @param forumTopic the topic to save
	 */
	public void saveForumTopic(ForumTopic forumTopic) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(forumTopic);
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
	 * Retrieves all forum topics.
	 * 
	 * @return list of all topics
	 */
	public List<ForumTopic> findAll() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<ForumTopic> query = em.createQuery("SELECT f FROM ForumTopic f", ForumTopic.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves forum topics by country.
	 * 
	 * @param country the country
	 * @return list of topics for the country
	 */
	public List<ForumTopic> findByCountry(Country country) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<ForumTopic> query = em.createQuery("SELECT f FROM ForumTopic f WHERE f.country = :country",
					ForumTopic.class);
			query.setParameter("country", country);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Finds a forum topic by its title and country.
	 * 
	 * @param title   the topic title
	 * @param country the country
	 * @return the ForumTopic or null if not found
	 */
	public ForumTopic findByTitleAndCountry(String title, Country country) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<ForumTopic> query = em.createQuery(
					"SELECT f FROM ForumTopic f WHERE f.title = :title AND f.country = :country", ForumTopic.class);
			query.setParameter("title", title);
			query.setParameter("country", country);
			List<ForumTopic> results = query.getResultList();
			if (results.isEmpty()) {
				return null;
			}
			return results.get(0);
		} finally {
			em.close();
		}
	}
}