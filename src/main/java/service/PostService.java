package service;

import java.util.List;

import dao.PostDAO;
import model.Post;
import model.User;

/**
 * Service class handling operations related to posts.
 */
public class PostService {

	private final PostDAO postDAO = new PostDAO();

	/**
	 * Retrieves a list of posts created by a specific user.
	 *
	 * @param user the user whose posts are to be retrieved
	 * @return a list of Post objects
	 */
	public List<Post> getPostsByUser(User user) {
		return postDAO.findByUser(user);
	}
}