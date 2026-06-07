<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>

<%@ page import="java.util.Map"%>

<%@ page import="model.Country"%>

<%@ page import="model.ForumTopic"%>

<%@ page import="model.Post"%>

<%@ page import="model.Comment"%>

<%@ page import="java.time.format.DateTimeFormatter"%>



<%
DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

Country selectedCountry = (Country) request.getAttribute("selectedCountry");

List<ForumTopic> topics = (List<ForumTopic>) request.getAttribute("topics");

ForumTopic selectedTopic = (ForumTopic) request.getAttribute("selectedTopic");

List<Post> posts = (List<Post>) request.getAttribute("posts");

Map<Integer, List<Comment>> commentsByPostId = (Map<Integer, List<Comment>>) request.getAttribute("commentsByPostId");

String formError = (String) request.getAttribute("formError");

if (selectedCountry == null) {

	response.sendRedirect("countries");

	return;

}
%>



<!DOCTYPE html>

<html lang="he" dir="rtl">

<head>

<meta charset="UTF-8" />

<meta name="viewport" content="width=device-width, initial-scale=1.0" />

<title>TravelTalk - פורום <%=selectedCountry.getNameHe()%></title>



<link rel="preconnect" href="https://fonts.googleapis.com">

<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>

<link
	href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;600;700;800&display=swap"
	rel="stylesheet">



<link rel="stylesheet" href="css/styles.css" />

<link rel="stylesheet" href="css/forum.css" />

</head>



<body class="forum-page">



	<div class="forum-page-shell">



		<header class="site-header">

			<div class="site-topbar">



				<a href="countries"
					style="text-decoration: none; color: inherit; display: flex;">

					<div class="hero-logo" style="cursor: pointer;">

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
						href="messages" class="site-nav-link">הודעות</a> <a
						href="index.jsp" class="site-nav-link">התנתקות</a>

				</nav>

			</div>

		</header>



		<section class="country-hero">

			<div class="country-hero-card">

				<img src="<%=selectedCountry.getImageUrl()%>"
					alt="<%=selectedCountry.getNameHe()%>" class="country-hero-image">



				<div class="country-hero-overlay"></div>



				<div class="country-hero-content">

					<span class="country-hero-badge">פורום מדינה</span>

					<h1><%=selectedCountry.getNameHe()%></h1>

					<p><%=selectedCountry.getDescription()%></p>

				</div>

			</div>

		</section>



		<%
		if (formError != null) {
		%>

		<div
			style="background: #ffe5e5; color: #b30000; padding: 12px 16px; border-radius: 12px; margin-bottom: 18px; font-weight: 700; text-align: center;">

			<%=formError%>

		</div>

		<%
		}
		%>



		<main class="forum-layout">



			<aside class="topics-sidebar" id="topicsSidebar">



				<div class="topics-sidebar-head">

					<div>

						<h2>נושאי הפורום</h2>

					</div>



					<button class="add-topic-btn" type="button"
						onclick="toggleTopicForm()">+ הוספת נושא</button>

				</div>



				<form id="newTopicForm"
					class="new-topic-form forum-save-scroll-form" action="forum"
					method="post">

					<input type="hidden" name="action" value="addTopic"> <input
						type="hidden" name="country"
						value="<%=selectedCountry.getSlug()%>">



					<div class="new-topic-form-grid">

						<input type="text" name="topicTitle" placeholder="כותרת הנושא"
							required>

					</div>



					<div class="new-topic-form-actions">

						<button type="submit" class="save-topic-btn">שמור נושא</button>

						<button type="button" class="cancel-topic-btn"
							onclick="toggleTopicForm()">ביטול</button>

					</div>

				</form>



				<div class="topics-tools">

					<div class="topics-search-box">

						<span class="topics-search-icon">🔎</span> <input type="text"
							id="topicSearch" placeholder="חפש נושא בפורום..."
							onkeyup="filterTopics()">

					</div>

				</div>



				<div class="topics-list" id="topicsList">

					<%
					if (topics != null && !topics.isEmpty()) {
					%>

					<%
					for (ForumTopic topic : topics) {
					%>

					<a
						href="forum?country=<%=selectedCountry.getSlug()%>&topicId=<%=topic.getTopicId()%>"
						id="topic-<%=topic.getTopicId()%>"
						class="topic-list-card <%=(selectedTopic != null && topic.getTopicId().equals(selectedTopic.getTopicId())) ? "active" : ""%>"
						style="text-decoration: none; color: inherit;">



						<div class="topic-card-icon">💬</div>



						<div class="topic-card-content">

							<h3 class="topic-title"><%=topic.getTitle()%></h3>

						</div>

					</a>

					<%
					}
					%>

					<%
					} else {
					%>

					<div class="empty-posts-state">

						<h3>אין נושאים עדיין</h3>

						<p>אפשר להתחיל ביצירת נושא ראשון למדינה הזו</p>

					</div>

					<%
					}
					%>

				</div>

			</aside>



			<section class="posts-panel" id="postsPanel">



				<div class="posts-panel-head" id="postsPanelHead">

					<div>

						<span class="posts-panel-badge"><%=selectedCountry.getNameHe()%></span>



						<%
						if (selectedTopic != null) {
						%>

						<h2><%=selectedTopic.getTitle()%></h2>

						<p>כאן מוצגים כל הפוסטים של הנושא שנבחר</p>

						<%
						} else {
						%>

						<h2>בחרי נושא</h2>

						<p>כאן יוצגו הפוסטים של הנושא שנבחר</p>

						<%
						}
						%>

					</div>



					<%
					if (selectedTopic != null) {
					%>

					<button class="add-post-btn" type="button"
						onclick="togglePostForm()">+ פוסט חדש</button>

					<%
					}
					%>

				</div>



				<%
				if (selectedTopic != null) {
				%>

				<form id="newPostForm" class="new-topic-form forum-save-scroll-form"
					action="forum" method="post" style="margin-bottom: 22px;">

					<input type="hidden" name="action" value="addPost"> <input
						type="hidden" name="country"
						value="<%=selectedCountry.getSlug()%>"> <input
						type="hidden" name="topicId"
						value="<%=selectedTopic.getTopicId()%>">



					<div class="new-topic-form-grid">

						<textarea name="postContent"
							placeholder="כתבי כאן את תוכן הפוסט..." required
							style="min-height: 140px; border: 1px solid #dddddf; border-radius: 16px; padding: 16px; font-family: inherit; font-size: 1rem; background: #fafafe; outline: none; resize: vertical;"></textarea>

					</div>



					<div class="new-topic-form-actions">

						<button type="submit" class="save-topic-btn">פרסם פוסט</button>

						<button type="button" class="cancel-topic-btn"
							onclick="togglePostForm()">ביטול</button>

					</div>

				</form>

				<%
				}
				%>



				<div class="posts-list" id="postsList">

					<%
					if (selectedTopic == null) {
					%>

					<div class="empty-posts-state">

						<h3>אין נושא נבחר</h3>

						<p>בחרי נושא מצד ימין כדי לראות את כל הפוסטים שלו</p>

					</div>

					<%
					} else if (posts != null && !posts.isEmpty()) {
					%>

					<%
					for (Post post : posts) {
					%>

					<div class="post-card" id="post-<%=post.getPostId()%>">

						<div class="post-card-top">

							<div class="post-user">

								<div class="post-avatar"
									style="background:<%=post.getUser().getProfileColor() != null && !post.getUser().getProfileColor().isEmpty()
		? post.getUser().getProfileColor()
		: "#E1306C"%>;">
									<%=post.getUser().getUsername().substring(0, 1).toUpperCase()%>
								</div>



								<div class="post-user-info">

									<h3 class="post-user-name"><%=post.getUser().getUsername()%></h3>

									<span><%=post.getCreatedAt() != null ? post.getCreatedAt().format(dateFormatter) : ""%></span>

								</div>

							</div>



							<div class="post-tag"><%=selectedTopic.getTitle()%></div>

						</div>



						<div class="post-body">

							<p class="post-content"><%=post.getContent()%></p>

						</div>



						<div class="comments-preview">

							<%
							List<Comment> postComments = commentsByPostId != null ? commentsByPostId.get(post.getPostId()) : null;
							%>



							<%
							if (postComments != null && !postComments.isEmpty()) {
							%>

							<%
							for (Comment comment : postComments) {
							%>

							<div class="comment-item">

								<span class="comment-user"><%=comment.getUser().getUsername()%>:</span>

								<span class="comment-text"><%=comment.getContent()%></span>

								<div
									style="margin-top: 6px; font-size: 0.82rem; color: #8a8a95;">

									<%=comment.getCreatedAt() != null ? comment.getCreatedAt().format(dateFormatter) : ""%>

								</div>

							</div>

							<%
							}
							%>

							<%
							} else {
							%>

							<div class="comment-item">אין תגובות עדיין</div>

							<%
							}
							%>

						</div>



						<form action="forum" method="post"
							id="comment-form-<%=post.getPostId()%>"
							class="forum-save-scroll-form" style="margin-top: 14px;">

							<input type="hidden" name="action" value="addComment"> <input
								type="hidden" name="country"
								value="<%=selectedCountry.getSlug()%>"> <input
								type="hidden" name="postId" value="<%=post.getPostId()%>">



							<div
								style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">

								<textarea name="commentContent" placeholder="כתבי תגובה..."
									required
									style="flex: 1; min-height: 60px; border: 1px solid #dddddf; border-radius: 14px; padding: 12px; font-family: inherit; font-size: 0.95rem; background: #fafafe; outline: none; resize: vertical;"></textarea>



								<button type="submit"
									style="border: none; border-radius: 14px; padding: 12px 18px; color: #fff; font-family: inherit; font-size: 0.95rem; font-weight: 700; cursor: pointer; background: linear-gradient(135deg, #7c3aed, #ec4899, #f97316);">

									שלח</button>

							</div>

						</form>

					</div>

					<%
					}
					%>

					<%
					} else {
					%>

					<div class="empty-posts-state">

						<h3>אין פוסטים עדיין</h3>

						<p>עדיין לא נכתבו פוסטים בנושא הזה</p>

					</div>

					<%
					}
					%>

				</div>

			</section>



		</main>

	</div>



	<script>
    function toggleTopicForm() {
        const form = document.getElementById("newTopicForm");

        if (form) {
            form.classList.toggle("show");
        }
    }

    function togglePostForm() {
        const form = document.getElementById("newPostForm");

        if (form) {
            form.classList.toggle("show");
        }
    }

    function filterTopics() {
        const input = document.getElementById("topicSearch").value.toLowerCase();
        const cards = document.querySelectorAll(".topic-list-card");

        cards.forEach(card => {
            const titleEl = card.querySelector(".topic-title");
            const title = titleEl ? titleEl.textContent.toLowerCase() : "";

            if (title.includes(input)) {
                card.style.display = "flex";
            } else {
                card.style.display = "none";
            }
        });
    }

    function scrollToSavedTarget() {
        const params = new URLSearchParams(window.location.search);
        const scrollTargetId = params.get("scrollTo");

        if (!scrollTargetId) {
            return false;
        }

        const targetElement = document.getElementById(scrollTargetId);

        if (!targetElement) {
            return false;
        }

        const savedOffset = sessionStorage.getItem("forumTargetViewportOffset");

        setTimeout(function () {
            const rect = targetElement.getBoundingClientRect();
            const currentTop = rect.top + window.pageYOffset;

            if (savedOffset !== null) {
                const offsetNumber = parseInt(savedOffset, 10);

                window.scrollTo({
                    top: currentTop - offsetNumber,
                    behavior: "auto"
                });

                sessionStorage.removeItem("forumTargetViewportOffset");
            } else {
                targetElement.scrollIntoView({
                    behavior: "auto",
                    block: "center"
                });
            }
        }, 50);

        return true;
    }

    function restoreTopicScrollPosition() {
        const savedScrollY = sessionStorage.getItem("forumScrollY");

        if (savedScrollY === null) {
            return;
        }

        window.scrollTo({
            top: parseInt(savedScrollY, 10),
            behavior: "auto"
        });

        sessionStorage.removeItem("forumScrollY");
    }

    document.addEventListener("DOMContentLoaded", function () {
        const didScrollToTarget = scrollToSavedTarget();

        if (!didScrollToTarget) {
            restoreTopicScrollPosition();
        }

        const topicLinks = document.querySelectorAll(".topic-list-card");

        topicLinks.forEach(link => {
            link.addEventListener("click", function () {
                sessionStorage.setItem("forumScrollY", window.scrollY);
            });
        });

        const forms = document.querySelectorAll(".forum-save-scroll-form");

        forms.forEach(form => {
            form.addEventListener("submit", function () {
                const rect = form.getBoundingClientRect();
                sessionStorage.setItem("forumTargetViewportOffset", Math.round(rect.top));
            });
        });
    });
</script>



</body>

</html>

