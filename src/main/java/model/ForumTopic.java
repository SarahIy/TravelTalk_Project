package model;

import javax.persistence.*;

/**
 * Entity representing a ForumTopic.
 */
@Entity
@Table(name = "forum_topics", uniqueConstraints = { @UniqueConstraint(columnNames = { "country_id", "title" }) })
public class ForumTopic {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "topic_id")
	private Integer topicId;

	@Column(name = "title", nullable = false)
	private String title;

	@ManyToOne
	@JoinColumn(name = "country_id", nullable = false)
	private Country country;

	/**
	 * Default constructor for ForumTopic.
	 */
	public ForumTopic() {
	}

	public Integer getTopicId() {
		return topicId;
	}

	public void setTopicId(Integer topicId) {
		this.topicId = topicId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}
}