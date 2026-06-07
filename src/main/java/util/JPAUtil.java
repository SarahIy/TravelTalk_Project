package util;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Utility class to manage the JPA EntityManagerFactory lifecycle.
 */
public class JPAUtil {

	private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("traveltalkPU");

	/**
	 * Private constructor to prevent instantiation.
	 */
	private JPAUtil() {
	}

	/**
	 * Provides access to the singleton EntityManagerFactory.
	 *
	 * @return the EntityManagerFactory instance
	 */
	public static EntityManagerFactory getEntityManagerFactory() {
		return emf;
	}
}