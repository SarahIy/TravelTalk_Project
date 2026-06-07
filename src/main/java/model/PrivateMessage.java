package model;

import java.time.LocalDateTime;
import javax.persistence.*;

/**
 * Entity representing a PrivateMessage.
 */
@Entity
@Table(name = "private_messages")
public class PrivateMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "message_id")
	private Integer messageId;

	@ManyToOne
	@JoinColumn(name = "sender_id", nullable = false)
	private User sender;

	@ManyToOne
	@JoinColumn(name = "receiver_id", nullable = false)
	private User receiver;

	@Column(name = "content", nullable = false, columnDefinition = "TEXT")
	private String content;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "deleted_by_sender")
	private boolean deletedBySender;

	@Column(name = "deleted_by_receiver")
	private boolean deletedByReceiver;

	/**
	 * Default constructor for PrivateMessage.
	 */
	public PrivateMessage() {
	}

	public Integer getMessageId() {
		return messageId;
	}

	public void setMessageId(Integer messageId) {
		this.messageId = messageId;
	}

	public User getSender() {
		return sender;
	}

	public void setSender(User sender) {
		this.sender = sender;
	}

	public User getReceiver() {
		return receiver;
	}

	public void setReceiver(User receiver) {
		this.receiver = receiver;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public boolean isDeletedBySender() {
		return deletedBySender;
	}

	public void setDeletedBySender(boolean deletedBySender) {
		this.deletedBySender = deletedBySender;
	}

	public boolean isDeletedByReceiver() {
		return deletedByReceiver;
	}

	public void setDeletedByReceiver(boolean deletedByReceiver) {
		this.deletedByReceiver = deletedByReceiver;
	}
}