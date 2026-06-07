<%-- 
  =============================================================
  Page: profile.jsp
  Description: User profile page displaying details and user's posts.
  Attributes expected:
  - user (User)
  - myPosts (List<Post>)
  - errorMessage (String, optional)
  =============================================================
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="model.User"%>
<%@ page import="model.Post"%>
<%@ page import="java.util.List"%>
<!DOCTYPE html>
<html lang="he" dir="rtl">

<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>TravelTalk - פרופיל אישי</title>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link
	href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;600;700;800&display=swap"
	rel="stylesheet">

<link rel="stylesheet" href="css/styles.css" />
<link rel="stylesheet" href="css/profile.css" />
<link rel="icon" href="<%=request.getContextPath()%>/images/favicon.svg">
</head>

<body class="profile-page">

	<%
	User user = (User) request.getAttribute("user");
	List<Post> myPosts = (List<Post>) request.getAttribute("myPosts");

	if (user == null) {
		response.sendRedirect("login");
		return;
	}

	String errorMessage = (String) request.getAttribute("errorMessage");

	String fullName = user.getFullName() != null && !user.getFullName().trim().isEmpty()
			? user.getFullName()
			: user.getUsername();

	String displayBio = user.getBio() != null && !user.getBio().trim().isEmpty()
			? user.getBio()
			: "עדיין לא הוספת תיאור אישי. זה המקום לספר לנו קצת על עצמך ועל סגנון הטיולים שלך!";

	String editBio = user.getBio() != null ? user.getBio() : "";

	String location = user.getLocation() != null && !user.getLocation().trim().isEmpty() ? user.getLocation() : "ישראל";

	String memberSince = "2026";
	if (user.getCreatedAt() != null) {
		memberSince = String.valueOf(user.getCreatedAt().toLocalDateTime().getYear());
	}

	String firstLetter = fullName.substring(0, 1);

	String profileColor = user.getProfileColor() != null && !user.getProfileColor().trim().isEmpty()
			? user.getProfileColor()
			: "#E1306C";
	%>

	<div class="page-container">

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
					<a href="profile" class="site-nav-link active">הפרופיל שלי</a> <a
						href="messages" class="site-nav-link">הודעות</a> <a href="logout"
						class="site-nav-link">התנתקות</a>
				</nav>

			</div>
		</header>

		<main class="profile-shell">

			<section class="profile-top-card">

				<div class="profile-cover">
					<div class="profile-cover-overlay"></div>
					<div class="profile-cover-content">
						<p class="profile-cover-subtitle">המקום לשתף חוויות, מסלולים
							והמלצות</p>
					</div>
				</div>

				<div class="profile-summary">

					<div class="profile-avatar-wrap">
						<div class="profile-avatar-xl"
							style="background:<%=profileColor%>;">
							<%=firstLetter%>
						</div>
					</div>

					<h1 class="profile-name" id="profileNameText"><%=fullName%></h1>

					<p class="profile-bio" id="profileBioText"><%=displayBio%></p>

					<div class="profile-meta-row">
						<span id="profileLocationText">📍 <%=location%></span> <span>🗓️
							חברה מאז <%=memberSince%></span>
					</div>

					<div class="profile-actions single-action">
						<button class="login-btn profile-main-btn" type="button"
							id="openEditProfileBtn">עריכת פרופיל</button>
					</div>
				</div>
			</section>

			<section class="profile-content-card">
				<h2 style="margin-bottom: 16px;">הפוסטים שלי</h2>

				<div class="profile-main-feed">

					<div id="myPostsContent">
						<%
						if (myPosts == null || myPosts.isEmpty()) {
						%>
						<div class="empty-profile-state">
							<div class="empty-profile-icon">📝</div>
							<h3>עדיין אין פוסטים</h3>
							<p>כאן יוצגו הפוסטים שהמשתמש יפרסם בהמשך</p>
						</div>
						<%
						} else {
						for (Post post : myPosts) {
						%>
						<div class="profile-post-card" style="cursor: pointer;"
							onclick="window.location.href='forum?country=<%=post.getTopic().getCountry().getSlug()%>&topicId=<%=post.getTopic().getTopicId()%>&scrollTo=post-<%=post.getPostId()%>'">
							<h3><%=post.getTitle() != null ? post.getTitle() : "פוסט"%></h3>
							<p><%=post.getContent()%></p>
							<span>🗓️ <%=post.getCreatedAt()%></span>
						</div>
						<%
						}
						}
						%>
					</div>
				</div>
			</section>

		</main>
	</div>

	<div class="profile-modal-overlay" id="profileModal">
		<div class="profile-modal">

			<button class="profile-modal-close" type="button"
				id="closeEditProfileBtn">×</button>

			<h2 class="profile-modal-title">עריכת פרופיל</h2>

			<%
			if (errorMessage != null) {
			%>
			<div
				style="background: #ffe5e5; color: #b30000; padding: 12px 16px; border-radius: 12px; margin-bottom: 18px; font-weight: 700; text-align: center;">
				<%=errorMessage%>
			</div>
			<%
			}
			%>

			<div class="profile-upload-box">
				<div id="modalAvatarFallback" class="modal-avatar-fallback"
					style="background:<%=profileColor%>;">
					<%=firstLetter%>
				</div>
			</div>

			<form action="profile" method="post">

				<div class="form-group">
					<label for="editName">שם מלא</label>
					<div class="input-wrapper">
						<span class="input-icon">👤</span> <input type="text"
							id="editName" name="fullName" value="<%=fullName%>"
							placeholder="שם מלא" />
					</div>
				</div>

				<div class="form-group">
					<label for="editUsername">שם משתמש</label>
					<div class="input-wrapper">
						<span class="input-icon">👤</span> <input type="text"
							id="editUsername" name="username"
							value="<%=user.getUsername()%>" placeholder="שם משתמש" />
					</div>
				</div>

				<div class="form-group">
					<label for="editEmail">אימייל</label>
					<div class="input-wrapper">
						<span class="input-icon">📧</span> <input type="email"
							id="editEmail" name="email" value="<%=user.getEmail()%>"
							placeholder="אימייל" />
					</div>
				</div>

				<div class="form-group">
					<label for="editLocation">מיקום</label>
					<div class="input-wrapper">
						<span class="input-icon">📍</span> <input type="text"
							id="editLocation" name="location" value="<%=location%>"
							placeholder="ישראל" />
					</div>
				</div>

				<div class="form-group">
					<label for="editBio">תיאור קצר</label>
					<div class="input-wrapper textarea-wrapper">
						<span class="input-icon textarea-icon">📝</span>
						<textarea id="editBio" name="bio"
							placeholder="ספר/י קצת על עצמך ועל סגנון הטיולים שאת/ה אוהב/ת"><%=editBio%></textarea>
					</div>
				</div>

				<button class="login-btn profile-save-btn" type="submit">שמירת
					שינויים</button>
			</form>

		</div>
	</div>

	<script>
	const modal = document.getElementById('profileModal');
	const openBtn = document.getElementById('openEditProfileBtn');
	const closeBtn = document.getElementById('closeEditProfileBtn');

	const myPostsTab = document.getElementById('myPostsTab');
	const myPostsContent = document.getElementById('myPostsContent');
	
	function showMyPosts() {
	  myPostsTab.classList.add('active');
	  savedPostsTab.classList.remove('active');
	  myPostsContent.style.display = 'block';
	  savedPostsContent.style.display = 'none';
	}
	openBtn.addEventListener('click', () => {
	  modal.classList.add('active');
	});

	closeBtn.addEventListener('click', () => {
	  modal.classList.remove('active');
	});

	modal.addEventListener('click', (e) => {
	  if (e.target === modal) {
	    modal.classList.remove('active');
	  }
	});

	myPostsTab.addEventListener('click', showMyPosts);

	showMyPosts();

	<%if (errorMessage != null) {%>
	  modal.classList.add('active');
	<%}%>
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