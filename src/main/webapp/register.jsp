<%-- 
  =============================================================
  Page: register.jsp
  Description: User registration page for creating a new TravelTalk account.
  Attributes expected:
  - errorMessage (String, optional): Error message if registration fails.
  - fullName (String, optional): Pre-fill value for full name.
  - username (String, optional): Pre-fill value for username.
  - email (String, optional): Pre-fill value for email.
  =============================================================
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="he" dir="rtl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>TravelTalk - הרשמה</title>

<link rel="preconnect" href="https://fonts.googleapis.com" />
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
<link
	href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;700;800&display=swap"
	rel="stylesheet" />

<link rel="stylesheet" href="css/styles.css" />
<link rel="icon" href="<%=request.getContextPath()%>/images/favicon.svg" />
</head>

<body class="auth-page">
	<%
	String errorMessage = (String) request.getAttribute("errorMessage");
	String fullNameValue = (String) request.getAttribute("fullName");
	String usernameValue = (String) request.getAttribute("username");
	String emailValue = (String) request.getAttribute("email");

	if (fullNameValue == null)
		fullNameValue = "";
	if (usernameValue == null)
		usernameValue = "";
	if (emailValue == null)
		emailValue = "";
	%>

	<main class="page-shell">
		<section class="welcome-card register-card">
			<div class="form-panel">
				<div class="auth-header">
					<div class="auth-icon">🧳</div>
					<h1>הרשמה</h1>
					<p>צרי חשבון חדש והתחילי לשתף חוויות, טיפים והמלצות עם קהילת
						המטיילים</p>
				</div>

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

				<form class="auth-form" action="/traveltalk/register" method="post">
					<div class="form-group">
						<label for="fullName">שם מלא</label>
						<div class="input-wrapper">
							<span class="input-icon">👤</span> <input type="text"
								id="fullName" name="fullName"
								placeholder="הכנסי את השם המלא שלך" value="<%=fullNameValue%>"
								required />
						</div>
					</div>

					<div class="form-group">
						<label for="username">שם משתמש</label>
						<div class="input-wrapper">
							<span class="input-icon">🆔</span> <input type="text"
								id="username" name="username" placeholder="בחרי שם משתמש"
								value="<%=usernameValue%>" required />
						</div>
					</div>

					<div class="form-group">
						<label for="email">אימייל</label>
						<div class="input-wrapper">
							<span class="input-icon">📧</span> <input type="email" id="email"
								name="email" placeholder="הכניסי כתובת אימייל"
								value="<%=emailValue%>" required />
						</div>
					</div>

					<div class="form-group">
						<label for="password">סיסמה</label>
						<div class="input-wrapper">
							<span class="input-icon">🔒</span> <input type="password"
								id="password" name="password" placeholder="בחרי סיסמה" required />
						</div>
					</div>

					<div class="form-group">
						<label for="confirmPassword">אימות סיסמה</label>
						<div class="input-wrapper">
							<span class="input-icon">🔐</span> <input type="password"
								id="confirmPassword" name="confirmPassword"
								placeholder="הכניסי שוב את הסיסמה" required />
						</div>
					</div>

					<div class="form-row">
						<label class="remember-me"> <input type="checkbox"
							name="terms" required /> <span>אני מאשרת את תנאי השימוש</span>
						</label>
					</div>

					<button type="submit" class="login-btn">הירשמי עכשיו</button>
				</form>

				<div class="divider"></div>

				<div class="bottom-text">
					כבר יש לך חשבון? <a href="logout">להתחברות</a>
				</div>

				<div class="features">
					<div class="feature-item">
						<div class="feature-icon">🌍</div>
						<div class="feature-text">פורומים לפי מדינות</div>
					</div>

					<div class="feature-item">
						<div class="feature-icon">💬</div>
						<div class="feature-text">שיתוף חוויות</div>
					</div>

					<div class="feature-item">
						<div class="feature-icon">📸</div>
						<div class="feature-text">טיפים והמלצות</div>
					</div>
				</div>
			</div>

			<div class="hero-panel">
				<img class="hero-image"
					src="https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80"
					alt="Travel background" />

				<div class="hero-overlay"></div>

				<div class="hero-content">
					<div class="hero-logo">
						<span>TravelTalk</span>
						<svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
							stroke-width="2">
                <path
								d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z" />
              </svg>
					</div>

					<p class="hero-subtitle">הצטרפי עכשיו לקהילה שמדברת טיולים</p>
				</div>
			</div>
		</section>
	</main>
</body>
</html>
