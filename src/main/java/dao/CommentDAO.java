package dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import model.Comment;
import model.Post;
import model.User;

/**
 * Data Access Object for Comment entity.
 */
public class CommentDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a comment to the database.
	 * 
	 * @param comment the comment to save
	 */
	public void saveComment(Comment comment) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(comment);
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
	 * Retrieves all comments.
	 * 
	 * @return list of all comments
	 */
	public List<Comment> findAll() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Comment> query = em.createQuery("SELECT c FROM Comment c", Comment.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves comments by post.
	 * 
	 * @param post the post
	 * @return list of comments on the post
	 */
	public List<Comment> findByPost(Post post) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Comment> query = em.createQuery("SELECT c FROM Comment c WHERE c.post = :post", Comment.class);
			query.setParameter("post", post);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves comments by user.
	 * 
	 * @param user the user
	 * @return list of comments by the user
	 */
	public List<Comment> findByUser(User user) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Comment> query = em.createQuery("SELECT c FROM Comment c WHERE c.user = :user", Comment.class);
			query.setParameter("user", user);
			return query.getResultList();
		} finally {
			em.close();
		}
	}
}