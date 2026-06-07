package service;

import dao.UserDAO;
import model.User;

/**
 * Service class handling user-related operations such as registration, login,
 * password reset, and profile updates.
 */
public class UserService {

	private final UserDAO userDAO = new UserDAO();

	/**
	 * Registers a new user in the system.
	 *
	 * @param fullName        the full name of the user
	 * @param username        the chosen username
	 * @param email           the user's email address
	 * @param password        the chosen password
	 * @param confirmPassword the confirmation password
	 * @param terms           indicates if terms were accepted
	 * @return "SUCCESS" if registration is successful, otherwise an error message
	 */
	public String register(String fullName, String username, String email, String password, String confirmPassword,
			String terms) {

		fullName = safeTrim(fullName);
		username = safeTrim(username);
		email = safeTrim(email);
		password = password == null ? "" : password.trim();
		confirmPassword = confirmPassword == null ? "" : confirmPassword.trim();

		if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()
				|| confirmPassword.isEmpty()) {
			return "יש למלא את כל השדות";
		}

		if (terms == null) {
			return "יש לאשר את תנאי השימוש";
		}

		if (username.length() < 3) {
			return "שם המשתמש חייב להכיל לפחות 3 תווים";
		}

		if (password.length() < 6) {
			return "הסיסמה חייבת להכיל לפחות 6 תווים";
		}

		if (!password.equals(confirmPassword)) {
			return "הסיסמאות אינן תואמות";
		}

		if (userDAO.findByUsername(username) != null) {
			return "שם המשתמש כבר קיים";
		}

		if (userDAO.findByEmail(email) != null) {
			return "כתובת האימייל כבר קיימת";
		}

		User user = new User();
		user.setUsername(username);
		user.setEmail(email);
		user.setPasswordHash(password);
		user.setProfileImage(null);
		user.setProfileColor(generateRandomProfileColor());
		user.setFullName(username);
		user.setBio("כאן אפשר להוסיף תיאור קצר על המשתמש ועל סגנון הטיולים שהוא אוהב");
		user.setLocation("ישראל");
		try {
			userDAO.saveUser(user);
			return "SUCCESS";
		} catch (Exception e) {
			e.printStackTrace();
			return "אירעה שגיאה בשמירת המשתמש";
		}
	}

	/**
	 * Authenticates a user based on their username and password.
	 *
	 * @param username the username
	 * @param password the password
	 * @return the User object if authentication succeeds, null otherwise
	 */
	public User loginUser(String username, String password) {
		username = safeTrim(username);
		password = password == null ? "" : password.trim();

		if (username.isEmpty() || password.isEmpty()) {
			return null;
		}

		return userDAO.login(username, password);
	}

	/**
	 * Trims the given string safely, handling null values.
	 *
	 * @param value the string to trim
	 * @return the trimmed string, or an empty string if null
	 */
	private String safeTrim(String value) {
		return value == null ? "" : value.trim();
	}

	/**
	 * Checks if a user exists with the given username and email for password reset.
	 *
	 * @param username the username
	 * @param email    the email address
	 * @return true if the user exists, false otherwise
	 */
	public boolean checkUserForPasswordReset(String username, String email) {
		return userDAO.existsByUsernameAndEmail(username, email);
	}

	/**
	 * Resets a user's password.
	 *
	 * @param username        the username whose password needs resetting
	 * @param newPassword     the new password
	 * @param confirmPassword the confirmation of the new password
	 * @return "success" if the reset succeeds, otherwise an error message
	 */
	public String resetPassword(String username, String newPassword, String confirmPassword) {

		if (newPassword == null || confirmPassword == null || newPassword.trim().isEmpty()
				|| confirmPassword.trim().isEmpty()) {
			return "יש למלא את כל השדות";
		}

		if (!newPassword.equals(confirmPassword)) {
			return "הסיסמאות לא תואמות";
		}

		userDAO.updatePassword(username, newPassword);
		return "success";
	}

	/**
	 * Retrieves a user by their ID.
	 *
	 * @param userId the ID of the user
	 * @return the User object, or null if not found
	 */
	public User getUserById(Integer userId) {
		return userDAO.findById(userId);
	}

	/**
	 * Updates a user's profile information.
	 *
	 * @param userId   the ID of the user to update
	 * @param fullName the new full name
	 * @param username the new username
	 * @param email    the new email address
	 * @param bio      the new bio
	 * @param location the new location
	 * @return "SUCCESS" if the update is successful, otherwise an error message
	 */
	public String updateProfile(Integer userId, String fullName, String username, String email, String bio,
			String location) {
		fullName = safeTrim(fullName);
		username = safeTrim(username);
		email = safeTrim(email);
		bio = safeTrim(bio);
		location = safeTrim(location);

		if (fullName.isEmpty()) {
			return "יש למלא שם מלא";
		}

		if (username.isEmpty()) {
			return "יש למלא שם משתמש";
		}

		if (email.isEmpty()) {
			return "יש למלא אימייל";
		}

		User existingByUsername = userDAO.findByUsername(username);
		if (existingByUsername != null && !existingByUsername.getUserId().equals(userId)) {
			return "שם המשתמש כבר קיים";
		}

		User existingByEmail = userDAO.findByEmail(email);
		if (existingByEmail != null && !existingByEmail.getUserId().equals(userId)) {
			return "כתובת האימייל כבר קיימת";
		}

		if (location.isEmpty()) {
			location = "ישראל";
		}

		userDAO.updateProfile(userId, fullName, username, email, bio, location);
		return "SUCCESS";
	}

	/**
	 * Generates a random color hex code for the user profile.
	 *
	 * @return the generated color string
	 */
	private String generateRandomProfileColor() {
		int r = 100 + (int) (Math.random() * 156);
		int g = 100 + (int) (Math.random() * 156);
		int b = 100 + (int) (Math.random() * 156);

		return String.format("#%02x%02x%02x", r, g, b);
	}
}