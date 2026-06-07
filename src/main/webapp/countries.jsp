<%--=============================================================Page: countries.jsp Description: Displays a list of
  countries for users to select, filter by region, and search. Attributes expected: - allCountries (List<Country>) -
  popularCountries (List<Country>) - europeCountries (List<Country>) - asiaCountries (List<Country>) - americaCountries
        (List<Country>) - africaCountries (List<Country>) =============================================================
            --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="model.Country"%>
<%!private String js(String value) {
		if (value == null) {
			return "";
		}
		return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'");
	}%>
<%
List<Country> allCountries = (List<Country>) request.getAttribute("allCountries");
List<Country> popularCountries = (List<Country>) request.getAttribute("popularCountries");
List<Country> europeCountries = (List<Country>) request.getAttribute("europeCountries");
List<Country> asiaCountries = (List<Country>) request.getAttribute("asiaCountries");
List<Country> americaCountries = (List<Country>) request.getAttribute("americaCountries");
List<Country> africaCountries = (List<Country>) request.getAttribute("africaCountries");
%>

<!DOCTYPE html>
<html lang="he" dir="rtl">

<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>TravelTalk - בחירת מדינה</title>

<link rel="preconnect" href="https://fonts.googleapis.com" />
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
<link
	href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;600;700;800&display=swap"
	rel="stylesheet" />

<link rel="stylesheet" href="css/styles.css" />
<link rel="stylesheet" href="css/countries.css" />
<link rel="icon" href="<%=request.getContextPath()%>/images/favicon.svg" />
</head>

<body class="countries-body">
	<main class="countries-page">
		<div class="countries-container">
			<header class="site-header">
				<div class="site-topbar">
					<a href="countries" class="site-logo-link">
						<div class="hero-logo">
							<span>TravelTalk</span>
							<svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
								stroke-width="2">
                                                      <path
									d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z" />
                                                    </svg>
						</div>
					</a>

					<nav class="site-nav-links">
						<a href="profile" class="site-nav-link">הפרופיל שלי</a> <a
							href="messages" class="site-nav-link">הודעות</a> <a href="logout"
							class="site-nav-link">התנתקות</a>
					</nav>
				</div>
			</header>

			<section class="countries-header-box" id="top">
				<div class="countries-heading">
					<h1>צאו לבלות בעולם</h1>
					<div class="subtext-split">
						<span>חפשו יעד שמעניין אתכם</span>
						<div class="plane-spacer"></div>
						<span>ובחרו מדינה כדי להיכנס לפורום</span>
					</div>
				</div>

				<img src="images/plane.png" class="hero-plane-overlay" alt="Plane">
			</section>

			<div class="search-section-bg">
				<div class="countries-search-row">
					<div class="input-wrapper country-search-box">
						<input type="text" id="countrySearchInput"
							placeholder="חפשו מדינה..." autocomplete="off" /> <span
							class="input-icon">🔎</span>
						<div id="searchResults" class="search-results"></div>
						<div id="searchMessage" class="search-message"></div>
					</div>
					<button type="button" id="searchBtn" class="login-btn search-btn">חיפוש</button>
				</div>

				<%
				if ("empty".equals(request.getParameter("countryRequestError"))) {
				%>
				<div class="country-request-feedback error-message">יש להזין
					שם מדינה</div>
				<%
				}
				%>

				<div class="quick-filters">
					<a href="#popular" class="filter-chip active">הכל</a> <a
						href="#europe" class="filter-chip">אירופה</a> <a href="#asia"
						class="filter-chip">אסיה</a> <a href="#america"
						class="filter-chip">אמריקה</a> <a href="#africa"
						class="filter-chip">אפריקה</a>
				</div>
			</div>

			<section class="countries-grid-section region-section"
				id="liveSearchSection" style="display: none">
				<div class="section-title-row">
					<h2 id="liveSearchTitle">תוצאות חיפוש</h2>
				</div>

				<div class="modern-countries-grid region-grid"
					id="liveSearchResults"></div>

				<div id="liveSearchEmpty" class="live-search-empty"
					style="display: none">
					<h3 class="live-search-empty-title">לא נמצאו מדינות</h3>
					<p class="live-search-empty-text">
						לא מצאת את המדינה שחיפשת? <a href="#" id="requestCountryLink"
							class="request-country-link">שלח בקשה להוספת מדינה</a>
					</p>
				</div>
			</section>

			<section class="countries-grid-section" id="popular">
				<div class="section-title-row">
					<h2>יעדים פופולריים</h2>
				</div>

				<div class="popular-circles-row region-grid" id="popularRow">
					<%
					if (popularCountries != null) {
						for (Country country : popularCountries) {
					%>

					<a href="forum?country=<%=country.getSlug()%>"
						class="popular-circle-card">
						<div class="popular-circle-image">
							<img src="<%=country.getImageUrl()%>"
								alt="<%=country.getNameHe()%>" />
						</div>
						<h3>
							<%=country.getNameHe()%>
						</h3>
					</a>

					<%
					}
					}
					%>
				</div>
			</section>

			<section class="countries-grid-section region-section" id="europe">
				<div class="section-title-row">
					<h2>אירופה</h2>
				</div>

				<div class="modern-countries-grid region-grid">
					<%
					if (europeCountries != null) {
						for (Country country : europeCountries) {
					%>

					<a href="forum?country=<%=country.getSlug()%>"
						class="modern-country-card image-card">
						<div class="country-image-wrap">
							<img src="<%=country.getImageUrl()%>"
								alt="<%=country.getNameHe()%>" />
							<div class="country-image-overlay"></div>
							<div class="country-code-badge">
								<%=country.getRegion().toUpperCase()%>
								<span>📍</span>
							</div>
							<div class="country-overlay-content">
								<h3>
									<%=country.getNameHe()%>
								</h3>
								<p>
									<%=country.getDescription()%>
								</p>
							</div>
						</div>
					</a>

					<%
					}
					}
					%>
				</div>
			</section>

			<section class="countries-grid-section region-section" id="asia">
				<div class="section-title-row">
					<h2>אסיה</h2>
				</div>

				<div class="modern-countries-grid region-grid">
					<%
					if (asiaCountries != null) {
						for (Country country : asiaCountries) {
					%>

					<a href="forum?country=<%=country.getSlug()%>"
						class="modern-country-card image-card">
						<div class="country-image-wrap">
							<img src="<%=country.getImageUrl()%>"
								alt="<%=country.getNameHe()%>" />
							<div class="country-image-overlay"></div>
							<div class="country-code-badge">
								<%=country.getRegion().toUpperCase()%>
								<span>📍</span>
							</div>
							<div class="country-overlay-content">
								<h3>
									<%=country.getNameHe()%>
								</h3>
								<p>
									<%=country.getDescription()%>
								</p>
							</div>
						</div>
					</a>

					<%
					}
					}
					%>
				</div>
			</section>

			<section class="countries-grid-section region-section" id="america">
				<div class="section-title-row">
					<h2>אמריקה</h2>
				</div>

				<div class="modern-countries-grid region-grid">
					<%
					if (americaCountries != null) {
						for (Country country : americaCountries) {
					%>

					<a href="forum?country=<%=country.getSlug()%>"
						class="modern-country-card image-card">
						<div class="country-image-wrap">
							<img src="<%=country.getImageUrl()%>"
								alt="<%=country.getNameHe()%>" />
							<div class="country-image-overlay"></div>
							<div class="country-code-badge">
								<%=country.getRegion().toUpperCase()%>
								<span>📍</span>
							</div>
							<div class="country-overlay-content">
								<h3>
									<%=country.getNameHe()%>
								</h3>
								<p>
									<%=country.getDescription()%>
								</p>
							</div>
						</div>
					</a>

					<%
					}
					}
					%>
				</div>
			</section>

			<section class="countries-grid-section region-section" id="africa">
				<div class="section-title-row">
					<h2>אפריקה</h2>
				</div>

				<div class="modern-countries-grid region-grid">
					<%
					if (africaCountries != null) {
						for (Country country : africaCountries) {
					%>

					<a href="forum?country=<%=country.getSlug()%>"
						class="modern-country-card image-card">
						<div class="country-image-wrap">
							<img src="<%=country.getImageUrl()%>"
								alt="<%=country.getNameHe()%>" />
							<div class="country-image-overlay"></div>
							<div class="country-code-badge">
								<%=country.getRegion().toUpperCase()%>
								<span>📍</span>
							</div>
							<div class="country-overlay-content">
								<h3>
									<%=country.getNameHe()%>
								</h3>
								<p>
									<%=country.getDescription()%>
								</p>
							</div>
						</div>
					</a>

					<%
					}
					}
					%>
				</div>
			</section>
		</div>
	</main>

	<script>
    const urlParams = new URLSearchParams(window.location.search);

    // Shows success message only after a country request was submitted successfully.
    if (urlParams.get("countryRequestSuccess") === "true") {
        alert("הבקשה נשלחה בהצלחה");

        // Removes the URL parameter to prevent the alert from appearing again after refresh.
        window.history.replaceState({}, document.title, window.location.pathname);
    }

    // Countries data loaded from the server.
    const countries = [
        <%if (allCountries != null) {
	for (int i = 0; i < allCountries.size(); i++) {
		Country country = allCountries.get(i);%>
        {
            nameHe: "<%=js(country.getNameHe())%>",
            nameEn: "<%=js(country.getNameEn())%>",
            slug: "<%=js(country.getSlug())%>",
            imageUrl: "<%=js(country.getImageUrl())%>",
            region: "<%=js(country.getRegion())%>",
            description: "<%=js(country.getDescription())%>"
        } <%=(i < allCountries.size() - 1) ? "," : ""%>
        <%}
}%>
    ];

    const searchInput = document.getElementById("countrySearchInput");
    const searchResults = document.getElementById("searchResults");
    const searchMessage = document.getElementById("searchMessage");
    const searchBtn = document.getElementById("searchBtn");
    const liveSearchSection = document.getElementById("liveSearchSection");
    const liveSearchResults = document.getElementById("liveSearchResults");
    const liveSearchEmpty = document.getElementById("liveSearchEmpty");
    const liveSearchTitle = document.getElementById("liveSearchTitle");
    const popularSection = document.getElementById("popular");
    const requestCountryLink = document.getElementById("requestCountryLink");
    const contextPath = "<%=request.getContextPath()%>";

    // Normalizes text for search comparison.
    function normalizeText(text) {
        return text.trim().toLowerCase();
    }

    // Builds the HTML structure for a country card.
    function buildCountryCardHtml(country) {
        return ''
            + '<a href="forum?country=' + country.slug + '" class="modern-country-card image-card">'
            + '<div class="country-image-wrap">'
            + '<img src="' + country.imageUrl + '" alt="' + country.nameHe + '" />'
            + '<div class="country-image-overlay"></div>'
            + '<div class="country-code-badge">' + country.region.toUpperCase() + ' <span>📍</span></div>'
            + '<div class="country-overlay-content">'
            + '<h3>' + country.nameHe + '</h3>'
            + '<p>' + country.description + '</p>'
            + '</div>'
            + '</div>'
            + '</a>';
    }

    // Displays country suggestions in the dropdown.
    function renderDropdownResults(filteredCountries) {
        searchResults.innerHTML = "";

        if (filteredCountries.length === 0) {
            searchResults.classList.remove("show");
            return;
        }

        filteredCountries.forEach(country => {
            const item = document.createElement("div");
            item.className = "search-result-item";
            item.textContent = country.nameHe + " / " + country.nameEn;

            item.addEventListener("click", function () {
                window.location.href = "forum?country=" + country.slug;
            });

            searchResults.appendChild(item);
        });

        searchResults.classList.add("show");
    }

    // Displays live search results as country cards.
    function renderLiveSearchCards(filteredCountries, value) {
        if (value === "") {
            liveSearchSection.style.display = "none";
            popularSection.style.display = "block";
            liveSearchResults.innerHTML = "";
            liveSearchEmpty.style.display = "none";
            return;
        }

        liveSearchSection.style.display = "block";
        popularSection.style.display = "none";
        liveSearchTitle.textContent = 'תוצאות חיפוש עבור "' + value + '"';

        if (filteredCountries.length === 0) {
            liveSearchResults.innerHTML = "";
            liveSearchEmpty.style.display = "block";
            return;
        }

        liveSearchEmpty.style.display = "none";
        liveSearchResults.innerHTML = filteredCountries.map(buildCountryCardHtml).join("");
    }

    // Scrolls the page to the live search results section.
    function scrollToLiveResults() {
        liveSearchSection.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }

    // Handles typing inside the search input.
    function handleSearchInput() {
        const rawValue = searchInput.value.trim();
        const value = normalizeText(rawValue);
        searchMessage.textContent = "";

        if (value === "") {
            searchResults.innerHTML = "";
            searchResults.classList.remove("show");
            renderLiveSearchCards([], "");
            return;
        }

        const filteredCountries = countries.filter(country =>
            normalizeText(country.nameHe).includes(value) ||
            normalizeText(country.nameEn).includes(value)
        );

        renderDropdownResults(filteredCountries);
        renderLiveSearchCards(filteredCountries, rawValue);

        if (filteredCountries.length === 0) {
            searchMessage.textContent = "לא נמצאו מדינות מתאימות";
        }
    }

    // Searches for a country and redirects if an exact match is found.
    function goToCountry() {
        const rawValue = searchInput.value.trim();
        const value = normalizeText(rawValue);

        if (value === "") {
            searchMessage.textContent = "צריך להקליד שם של מדינה";
            searchResults.classList.remove("show");
            renderLiveSearchCards([], "");
            return;
        }

        const exactCountry = countries.find(country =>
            normalizeText(country.nameHe) === value ||
            normalizeText(country.nameEn) === value
        );

        if (exactCountry) {
            window.location.href = "forum?country=" + exactCountry.slug;
            return;
        }

        const filteredCountries = countries.filter(country =>
            normalizeText(country.nameHe).includes(value) ||
            normalizeText(country.nameEn).includes(value)
        );

        renderDropdownResults(filteredCountries);
        renderLiveSearchCards(filteredCountries, rawValue);

        if (filteredCountries.length === 0) {
            searchMessage.textContent = "לא נמצאו מדינות מתאימות";
            searchResults.classList.remove("show");
            scrollToLiveResults();
        } else {
            searchMessage.textContent = "";
            scrollToLiveResults();
        }
    }

    // Sends a request to add a missing country.
    function submitCountryRequest(prefilledValue) {
        const suggestedName = (prefilledValue || "").trim();
        const countryName = prompt("איזו מדינה תרצי להוסיף?", suggestedName);

        if (countryName === null) {
            return;
        }

        const trimmedCountryName = countryName.trim();

        if (trimmedCountryName === "") {
            window.location.href = contextPath + "/countries?countryRequestError=empty";
            return;
        }

        const form = document.createElement("form");
        form.method = "post";
        form.action = contextPath + "/requestCountry";
        form.style.display = "none";

        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "countryName";
        input.value = trimmedCountryName;

        form.appendChild(input);
        document.body.appendChild(form);
        form.submit();
    }

    if (requestCountryLink) {
        requestCountryLink.addEventListener("click", function (event) {
            event.preventDefault();
            submitCountryRequest(searchInput.value);
        });
    }

    searchInput.addEventListener("input", handleSearchInput);

    searchInput.addEventListener("keydown", function (event) {
        if (event.key === "Enter") {
            event.preventDefault();
            goToCountry();
        }
    });

    searchBtn.addEventListener("click", goToCountry);

    // Closes the search dropdown when clicking outside the search box.
    document.addEventListener("click", function (event) {
        const searchBox = document.querySelector(".country-search-box");

        if (!searchBox.contains(event.target)) {
            searchResults.classList.remove("show");
        }
    });

    // Scrolls the popular countries row horizontally.
    function scrollPopular(direction) {
        const container = document.getElementById("popularRow");
        const scrollAmount = 760;

        container.scrollBy({
            left: direction * scrollAmount,
            behavior: "smooth"
        });
    }
</script>

	<footer class="site-footer">
		<div class="footer-container">
			<div class="footer-logo">
				<div class="hero-logo">
					<span>TravelTalk</span>
					<svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
						stroke-width="2">
                                                  <path
							d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z" />
                                                </svg>
				</div>
			</div>

			<div class="footer-about">TravelTalk היא פלטפורמה לשיתוף
				חוויות, המלצות וטיפים למטיילים מכל העולם. כאן תוכלו לגלות מקומות
				חדשים, לשאול שאלות ולקבל השראה לטיול הבא שלכם ✈️</div>

			<div class="footer-contact">
				<span>📞 03-1234567</span> <span>✉️ contact@traveltalk.com</span>
			</div>

			<div class="footer-text">© TravelTalk 2026</div>
		</div>
	</footer>
</body>

</html>