<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="he" dir="rtl">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>TravelTalk - שחזור סיסמה</title>

<link rel="preconnect" href="https://fonts.googleapis.com" />
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
<link
    href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;600;700;800&display=swap"
    rel="stylesheet" />

<link rel="stylesheet" href="css/styles.css" />
</head>

<body class="auth-page">

    <%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String usernameValue = (String) request.getAttribute("username");
    String emailValue = (String) request.getAttribute("email");

    if (usernameValue == null) usernameValue = "";
    if (emailValue == null) emailValue = "";
    %>

    <main class="page-shell">
        <section class="welcome-card login-card">

            <div class="hero-panel">
                <img
                    src="https://images.unsplash.com/photo-1503220317375-aaad61436b1b?w=1200&h=800&fit=crop"
                    alt="Travel" class="hero-image" />

                <div class="hero-overlay"></div>

                <div class="floating-emoji emoji-1">🔑</div>
                <div class="floating-emoji emoji-2">🌍</div>
                <div class="floating-emoji emoji-3">✈️</div>
                <div class="floating-emoji emoji-4">🧳</div>

                <div class="hero-content">
                    <div class="hero-logo">
                        <span>TravelTalk</span>
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z" />
                        </svg>
                    </div>

                    <p class="hero-subtitle">כמה פרטים קטנים ונעזור לך לחזור לחשבון</p>
                </div>
            </div>

            <div class="form-panel">
                <div class="auth-header">
                    <div class="auth-icon">🔐</div>
                    <h1>שחזור סיסמה</h1>
                    <p>הזיני את שם המשתמש והאימייל שלך כדי לעבור לאיפוס סיסמה</p>
                </div>

                <% if (errorMessage != null) { %>
                    <div style="background:#ffe5e5;color:#b30000;padding:12px 16px;border-radius:12px;margin-bottom:18px;font-weight:700;text-align:center;">
                        <%= errorMessage %>
                    </div>
                <% } %>

                <form class="auth-form" action="forgot-password" method="post">
                    <div class="form-group">
                        <label for="username">שם משתמש</label>
                        <div class="input-wrapper">
                            <span class="input-icon">👤</span>
                            <input type="text"
                                   id="username"
                                   name="username"
                                   placeholder="הכנסי את שם המשתמש שלך"
                                   value="<%= usernameValue %>"
                                   required />
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="email">אימייל</label>
                        <div class="input-wrapper">
                            <span class="input-icon">📧</span>
                            <input type="email"
                                   id="email"
                                   name="email"
                                   placeholder="הכנסי את כתובת האימייל שלך"
                                   value="<%= emailValue %>"
                                   required />
                        </div>
                    </div>

                    <button type="submit" class="login-btn">המשך לאיפוס סיסמה</button>
                </form>

                <div class="divider"></div>

                <div class="bottom-text">
                    נזכרת בסיסמה? <a href="login">חזרה להתחברות</a>
                </div>

                <div class="features">
                    <div class="feature-item">
                        <div class="feature-icon">🛡️</div>
                        <div class="feature-text">גישה מאובטחת</div>
                    </div>

                    <div class="feature-item">
                        <div class="feature-icon">⚡</div>
                        <div class="feature-text">תהליך קצר ופשוט</div>
                    </div>

                    <div class="feature-item">
                        <div class="feature-icon">🌍</div>
                        <div class="feature-text">חזרה מהירה לקהילה</div>
                    </div>
                </div>
            </div>

        </section>
    </main>
</body>
</html>