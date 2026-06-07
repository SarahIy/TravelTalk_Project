package dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import model.PrivateMessage;
import model.User;

/**
 * Data Access Object for PrivateMessage entity.
 */
public class PrivateMessageDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a private message to the database.
	 * 
	 * @param privateMessage the message to save
	 */
	public void savePrivateMessage(PrivateMessage privateMessage) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(privateMessage);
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
	 * Retrieves all private messages.
	 * 
	 * @return list of all messages
	 */
	public List<PrivateMessage> findAll() {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<PrivateMessage> query = em
					.createQuery("SELECT pm FROM PrivateMessage pm ORDER BY pm.createdAt DESC", PrivateMessage.class);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves messages sent by a specific user.
	 * 
	 * @param sender the sender user
	 * @return list of sent messages
	 */
	public List<PrivateMessage> findBySender(User sender) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<PrivateMessage> query = em.createQuery(
					"SELECT pm FROM PrivateMessage pm WHERE pm.sender = :sender ORDER BY pm.createdAt DESC",
					PrivateMessage.class);
			query.setParameter("sender", sender);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves messages received by a specific user.
	 * 
	 * @param receiver the receiver user
	 * @return list of received messages
	 */
	public List<PrivateMessage> findByReceiver(User receiver) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<PrivateMessage> query = em.createQuery(
					"SELECT pm FROM PrivateMessage pm WHERE pm.receiver = :receiver ORDER BY pm.createdAt DESC",
					PrivateMessage.class);
			query.setParameter("receiver", receiver);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves all non-deleted messages for a specific user.
	 * 
	 * @param user the user
	 * @return list of messages involving the user
	 */
	public List<PrivateMessage> findMessagesForUser(User user) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<PrivateMessage> query = em.createQuery("SELECT pm FROM PrivateMessage pm "
					+ "WHERE ((pm.sender = :user AND pm.deletedBySender = false) "
					+ "   OR (pm.receiver = :user AND pm.deletedByReceiver = false)) " + "ORDER BY pm.createdAt DESC",
					PrivateMessage.class);
			query.setParameter("user", user);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Retrieves a conversation between two users.
	 * 
	 * @param user1 first user
	 * @param user2 second user
	 * @return list of messages between the two users
	 */
	public List<PrivateMessage> findConversation(User user1, User user2) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<PrivateMessage> query = em.createQuery("SELECT pm FROM PrivateMessage pm "
					+ "WHERE ((pm.sender = :user1 AND pm.receiver = :user2 AND pm.deletedBySender = false) "
					+ "    OR (pm.sender = :user2 AND pm.receiver = :user1 AND pm.deletedByReceiver = false)) "
					+ "ORDER BY pm.createdAt ASC", PrivateMessage.class);
			query.setParameter("user1", user1);
			query.setParameter("user2", user2);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	/**
	 * Updates an existing private message.
	 * 
	 * @param privateMessage the message to update
	 */
	public void updatePrivateMessage(PrivateMessage privateMessage) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.merge(privateMessage);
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
	 * Finds a private message by its ID.
	 * 
	 * @param messageId the message ID
	 * @return the PrivateMessage or null if not found
	 */
	public PrivateMessage findById(Integer messageId) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.find(PrivateMessage.class, messageId);
		} finally {
			em.close();
		}
	}

	/**
	 * Hard deletes a message by its ID.
	 * 
	 * @param messageId the message ID
	 */
	public void deleteMessageById(int messageId) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			PrivateMessage message = em.find(PrivateMessage.class, messageId);
			if (message != null) {
				em.remove(message);
			}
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
	 * Cleans up messages older than 3 years.
	 */
	public void cleanupOldMessages() {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			LocalDateTime threeYearsAgo = LocalDateTime.now().minusYears(3);
			em.createQuery("DELETE FROM PrivateMessage m WHERE m.createdAt < :date").setParameter("date", threeYearsAgo)
					.executeUpdate();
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
	 * Ensures conversations between two users don't exceed a specific limit (e.g.
	 * 2000 messages).
	 * 
	 * @param user1Id first user's ID
	 * @param user2Id second user's ID
	 */
	public void cleanupConversationLimit(int user1Id, int user2Id) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			List<Integer> oldMessageIds = em
					.createQuery("SELECT m.messageId FROM PrivateMessage m "
							+ "WHERE (m.sender.userId = :user1 AND m.receiver.userId = :user2) "
							+ "   OR (m.sender.userId = :user2 AND m.receiver.userId = :user1) "
							+ "ORDER BY m.createdAt DESC", Integer.class)
					.setParameter("user1", user1Id).setParameter("user2", user2Id).setFirstResult(2000).getResultList();

			if (!oldMessageIds.isEmpty()) {
				em.createQuery("DELETE FROM PrivateMessage m WHERE m.messageId IN :ids")
						.setParameter("ids", oldMessageIds).executeUpdate();
			}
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
	 * Cleans up conversations for a specific user to prevent them from exceeding
	 * limits.
	 * 
	 * @param userId the user ID
	 */
	public void cleanupUserConversationsLimit(int userId) {
		EntityManager em = emf.createEntityManager();
		try {
			List<Integer> otherUserIds = em
					.createQuery("SELECT DISTINCT CASE " + "WHEN m.sender.userId = :userId THEN m.receiver.userId "
							+ "ELSE m.sender.userId END " + "FROM PrivateMessage m "
							+ "WHERE m.sender.userId = :userId OR m.receiver.userId = :userId", Integer.class)
					.setParameter("userId", userId).getResultList();

			for (Integer otherUserId : otherUserIds) {
				cleanupConversationLimit(userId, otherUserId);
			}
		} finally {
			em.close();
		}
	}
}