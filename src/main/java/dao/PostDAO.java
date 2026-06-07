package dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import model.ForumTopic;
import model.Post;
import model.User;

/**
 * Data Access Object for Post entity.
 */
public class PostDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a post to the database.
	 * 
	 * @param post the post to save
	 */
	public void savePost(Post post) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(post);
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
	 * Retrieves all posts.
	 * 
	 * @return list of all posts
	 */
	public List<Post> findAll() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Post> query = em.createQuery("SELECT p FROM Post p", Post.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves posts by forum topic.
	 * 
	 * @param topic the forum topic
	 * @return list of posts in the topic
	 */
	public List<Post> findByTopic(ForumTopic topic) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Post> query = em
					.createQuery("SELECT p FROM Post p WHERE p.topic = :topic ORDER BY p.createdAt DESC", Post.class);
			query.setParameter("topic", topic);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves posts by user.
	 * 
	 * @param user the user who created the posts
	 * @return list of posts by the user
	 */
	public List<Post> findByUser(User user) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Post> query = em
					.createQuery("SELECT p FROM Post p WHERE p.user = :user ORDER BY p.createdAt DESC", Post.class);
			query.setParameter("user", user);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
}