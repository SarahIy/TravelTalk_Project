package dao;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import model.User;

/**
 * Data Access Object for User entity.
 */
public class UserDAO {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Saves a new user to the database.
	 * 
	 * @param user the user to save
	 */
	public void saveUser(User user) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(user);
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
	 * Finds a user by their username.
	 * 
	 * @param username the username to search for
	 * @return the User object or null if not found
	 */
	public User findByUsername(String username) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<User> query = em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class);
			query.setParameter("username", username);
			return query.getSingleResult();
		} catch (Exception e) {
			return null;
		} finally {
			em.close();
		}
	}

	/**
	 * Logs a user in using username and password hash.
	 * 
	 * @param username     the username
	 * @param passwordHash the password hash
	 * @return the matched User or null if login fails
	 */
	public User login(String username, String passwordHash) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<User> query = em.createQuery(
					"SELECT u FROM User u WHERE u.username = :username AND u.passwordHash = :password", User.class);
			query.setParameter("username", username);
			query.setParameter("password", passwordHash);
			return query.getSingleResult();
		} catch (Exception e) {
			return null;
		} finally {
			em.close();
		}
	}

	/**
	 * Finds a user by their email address.
	 * 
	 * @param email the email address
	 * @return the User object or null if not found
	 */
	public User findByEmail(String email) {
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<User> query = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class);
			query.setParameter("email", email);
			return query.getSingleResult();
		} catch (Exception e) {
			return null;
		} finally {
			em.close();
		}
	}

	/**
	 * Checks if a user exists with the given username and email.
	 * 
	 * @param username the username
	 * @param email    the email
	 * @return true if user exists, false otherwise
	 */
	public boolean existsByUsernameAndEmail(String username, String email) {
		EntityManager em = emf.createEntityManager();
		try {
			Long count = em
					.createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username AND u.email = :email",
							Long.class)
					.setParameter("username", username).setParameter("email", email).getSingleResult();
			return count > 0;
		} finally {
			em.close();
		}
	}

	/**
	 * Updates the user's password.
	 * 
	 * @param username    the username
	 * @param newPassword the new password hash
	 */
	public void updatePassword(String username, String newPassword) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			User user = em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
					.setParameter("username", username).getSingleResult();
			user.setPasswordHash(newPassword);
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
	 * Finds a user by ID.
	 * 
	 * @param userId the user ID
	 * @return the User object or null if not found
	 */
	public User findById(Integer userId) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.find(User.class, userId);
		} finally {
			em.close();
		}
	}

	/**
	 * Updates the profile details of a user.
	 * 
	 * @param userId   the user ID
	 * @param fullName the full name
	 * @param username the username
	 * @param email    the email
	 * @param bio      the biography
	 * @param location the location
	 */
	public void updateProfile(Integer userId, String fullName, String username, String email, String bio,
			String location) {
		EntityManager em = emf.createEntityManager();
		try {
			em.getTransaction().begin();
			User user = em.find(User.class, userId);
			if (user != null) {
				user.setFullName(fullName);
				user.setUsername(username);
				user.setEmail(email);
				user.setBio(bio);
				user.setLocation(location);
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
}