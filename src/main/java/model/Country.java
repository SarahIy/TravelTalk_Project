package model;

import javax.persistence.*;

/**
 * Entity representing a Country.
 */
@Entity
@Table(name = "countries")
public class Country {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "country_id")
	private Integer countryId;

	@Column(name = "name_he", nullable = false)
	private String nameHe;

	@Column(name = "name_en", nullable = false)
	private String nameEn;

	@Column(name = "slug", nullable = false, unique = true)
	private String slug;

	@Column(name = "image_url", nullable = false, length = 500)
	private String imageUrl;

	@Column(name = "region", nullable = false)
	private String region;

	@Column(name = "description", nullable = false, length = 255)
	private String description;

	@Column(name = "is_popular", nullable = false)
	private Boolean popular = false;

	/**
	 * Default constructor for Country.
	 */
	public Country() {
	}

	public Integer getCountryId() {
		return countryId;
	}

	public void setCountryId(Integer countryId) {
		this.countryId = countryId;
	}

	public String getNameHe() {
		return nameHe;
	}

	public void setNameHe(String nameHe) {
		this.nameHe = nameHe;
	}

	public String getNameEn() {
		return nameEn;
	}

	public void setNameEn(String nameEn) {
		this.nameEn = nameEn;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getPopular() {
		return popular;
	}

	public void setPopular(Boolean popular) {
		this.popular = popular;
	}

	public boolean isPopular() {
		return Boolean.TRUE.equals(popular);
	}
}
