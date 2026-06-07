package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dao.PrivateMessageDAO;
import dao.UserDAO;
import model.PrivateMessage;
import model.User;

/**
 * Service class handling private messaging operations between users.
 */
public class PrivateMessageService {

	private final PrivateMessageDAO privateMessageDAO = new PrivateMessageDAO();
	private final UserDAO userDAO = new UserDAO();

	private String lastSendMessageError = "אירעה שגיאה בשליחת ההודעה";

	/**
	 * Sends a private message and returns a status string.
	 *
	 * @param sender           the user sending the message
	 * @param receiverUsername the username of the receiver
	 * @param content          the content of the message
	 * @return "SUCCESS" if sent successfully, otherwise an error message
	 */
	public String sendMessage(User sender, String receiverUsername, String content) {
		PrivateMessage savedMessage = sendMessageAndReturn(sender, receiverUsername, content);
		return savedMessage != null ? "SUCCESS" : lastSendMessageError;
	}

	/**
	 * Sends a private message and returns the created message entity.
	 *
	 * @param sender           the user sending the message
	 * @param receiverUsername the username of the receiver
	 * @param content          the content of the message
	 * @return the saved PrivateMessage object, or null if sending failed
	 */
	public PrivateMessage sendMessageAndReturn(User sender, String receiverUsername, String content) {

		receiverUsername = safeTrim(receiverUsername);
		content = safeTrim(content);

		if (sender == null) {
			lastSendMessageError = "יש להתחבר למערכת";
			return null;
		}

		if (receiverUsername.isEmpty()) {
			lastSendMessageError = "יש להזין שם משתמש של הנמען";
			return null;
		}

		if (content.isEmpty()) {
			lastSendMessageError = "לא ניתן לשלוח הודעה ריקה";
			return null;
		}

		User receiver = userDAO.findByUsername(receiverUsername);

		if (receiver == null) {
			lastSendMessageError = "המשתמש שאליו ניסית לשלוח הודעה לא קיים";
			return null;
		}

		if (sender.getUserId().equals(receiver.getUserId())) {
			lastSendMessageError = "לא ניתן לשלוח הודעה לעצמך";
			return null;
		}

		PrivateMessage privateMessage = new PrivateMessage();
		privateMessage.setSender(sender);
		privateMessage.setReceiver(receiver);
		privateMessage.setContent(content);
		privateMessage.setCreatedAt(LocalDateTime.now());
		privateMessage.setDeletedBySender(false);
		privateMessage.setDeletedByReceiver(false);

		try {
			privateMessageDAO.savePrivateMessage(privateMessage);
			lastSendMessageError = "SUCCESS";
			return privateMessage;

		} catch (Exception e) {
			e.printStackTrace();
			lastSendMessageError = "אירעה שגיאה בשליחת ההודעה";
			return null;
		}
	}

	/**
	 * Retrieves the last error encountered during message sending.
	 *
	 * @return the error message string
	 */
	public String getLastSendMessageError() {
		return lastSendMessageError;
	}

	/**
	 * Retrieves the full conversation between the logged-in user and another user.
	 *
	 * @param loggedInUser  the currently logged-in user
	 * @param otherUsername the username of the other participant
	 * @return a list of PrivateMessage objects
	 */
	public List<PrivateMessage> getConversation(User loggedInUser, String otherUsername) {

		if (loggedInUser == null) {
			return new ArrayList<>();
		}

		otherUsername = safeTrim(otherUsername);

		if (otherUsername.isEmpty()) {
			return new ArrayList<>();
		}

		User otherUser = userDAO.findByUsername(otherUsername);

		if (otherUser == null) {
			return new ArrayList<>();
		}

		return privateMessageDAO.findConversation(loggedInUser, otherUser);
	}

	/**
	 * Retrieves a list of users with whom the logged-in user has conversations.
	 *
	 * @param loggedInUser the logged-in user
	 * @return a list of User objects
	 */
	public List<User> getConversationUsers(User loggedInUser) {

		List<User> conversationUsers = new ArrayList<>();

		if (loggedInUser == null) {
			return conversationUsers;
		}

		List<PrivateMessage> messages = privateMessageDAO.findMessagesForUser(loggedInUser);
		Map<Integer, User> uniqueUsers = new LinkedHashMap<>();

		for (PrivateMessage message : messages) {
			User otherUser;

			if (message.getSender().getUserId().equals(loggedInUser.getUserId())) {
				otherUser = message.getReceiver();
			} else {
				otherUser = message.getSender();
			}

			uniqueUsers.putIfAbsent(otherUser.getUserId(), otherUser);
		}

		conversationUsers.addAll(uniqueUsers.values());
		return conversationUsers;
	}

	/**
	 * Deletes a specific message for the logged-in user.
	 *
	 * @param messageId    the ID of the message to delete
	 * @param loggedInUser the user requesting the deletion
	 * @return "SUCCESS" if deleted, otherwise an error message
	 */
	public String deleteMessage(int messageId, User loggedInUser) {

		if (loggedInUser == null) {
			return "אירעה שגיאה במחיקת ההודעה";
		}

		PrivateMessage privateMessage = privateMessageDAO.findById(messageId);

		if (privateMessage == null) {
			return "ההודעה לא נמצאה";
		}

		if (!privateMessage.getSender().getUserId().equals(loggedInUser.getUserId())) {
			return "אפשר למחוק רק הודעות ששלחת";
		}

		try {
			privateMessageDAO.deleteMessageById(messageId);
			return "SUCCESS";

		} catch (Exception e) {
			e.printStackTrace();
			return "אירעה שגיאה במחיקת ההודעה";
		}
	}

	/**
	 * Retrieves the last message exchanged with each user.
	 *
	 * @param loggedInUser the logged-in user
	 * @return a map linking each user's ID to the last PrivateMessage
	 */
	public Map<Integer, PrivateMessage> getLastMessageByUser(User loggedInUser) {

		Map<Integer, PrivateMessage> lastMessageMap = new LinkedHashMap<>();

		if (loggedInUser == null) {
			return lastMessageMap;
		}

		List<PrivateMessage> messages = privateMessageDAO.findMessagesForUser(loggedInUser);

		for (PrivateMessage message : messages) {
			User otherUser;

			if (message.getSender().getUserId().equals(loggedInUser.getUserId())) {
				otherUser = message.getReceiver();
			} else {
				otherUser = message.getSender();
			}

			lastMessageMap.putIfAbsent(otherUser.getUserId(), message);
		}

		return lastMessageMap;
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
	 * Cleans up old messages for a user based on limits.
	 *
	 * @param userId the ID of the user whose messages need cleanup
	 */
	public void cleanupMessagesForUser(int userId) {
		privateMessageDAO.cleanupOldMessages();
		privateMessageDAO.cleanupUserConversationsLimit(userId);
	}
}