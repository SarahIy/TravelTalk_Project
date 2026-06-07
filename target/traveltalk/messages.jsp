<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="model.User" %>
<%@ page import="model.PrivateMessage" %>

<%!
private String getAvatarColor(String text) {
    if (text == null || text.trim().isEmpty()) {
        return "linear-gradient(135deg, #833AB4, #E1306C)";
    }

    int hash = Math.abs(text.trim().toLowerCase().hashCode());
    int hue = hash % 360;

    return "hsl(" + hue + ", 70%, 55%)";
}

private String getAvatarStyle(String text) {
    return "background:" + getAvatarColor(text) + ";";
}
%>

<%
request.setCharacterEncoding("UTF-8");

User loggedInUser = (User) session.getAttribute("loggedInUser");
if (loggedInUser == null) {
    response.sendRedirect("index.jsp");
    return;
}

List<User> conversationUsers = (List<User>) request.getAttribute("conversationUsers");
List<PrivateMessage> conversation = (List<PrivateMessage>) request.getAttribute("conversation");
String selectedUsername = (String) request.getAttribute("selectedUsername");
String messageError = (String) session.getAttribute("messageError");

Map<Integer, PrivateMessage> lastMessageMap =
        (Map<Integer, PrivateMessage>) request.getAttribute("lastMessageMap");

DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

if (messageError != null) {
    session.removeAttribute("messageError");
}
%>

<!DOCTYPE html>
<html lang="he" dir="rtl">

<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>הודעות פרטיות - TravelTalk</title>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link
    href="https://fonts.googleapis.com/css2?family=Heebo:wght@300;400;500;600;700;800&display=swap"
    rel="stylesheet">

<link
    href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css"
    rel="stylesheet">

<link rel="stylesheet" href="css/styles.css">
<link rel="stylesheet" href="css/messages.css">
</head>

<body class="messages-page-body">

    <div class="messages-page-shell">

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
                    <a href="profile" class="site-nav-link">הפרופיל שלי</a>
                    <a href="messages" class="site-nav-link active">הודעות</a>
                    <a href="index.jsp" class="site-nav-link">התנתקות</a>
                </nav>
            </div>
        </header>

        <div class="messages-main">
            <div class="messages-card">

                <aside class="messages-sidebar">
                    <div class="messages-sidebar-header">
                        <div class="sidebar-title-wrap">
                            <div class="auth-icon">💌</div>
                            <h1>הודעות פרטיות</h1>
                            <p>כאן תוכלו לנהל שיחות פרטיות עם חברי הקהילה</p>
                        </div>

                        <button class="new-message-btn" type="button"
                            onclick="toggleNewMessageBox()">
                            <i class="bi bi-plus-lg"></i> הודעה חדשה
                        </button>
                    </div>

                    <div class="messages-search">
                        <i class="bi bi-search search-icon"></i>
                        <input type="text" id="conversationSearch"
                            placeholder="חפש שיחה..." onkeyup="filterConversations()" />
                    </div>

                    <div id="newMessageBox" class="start-conversation-box">
                        <h3>פתיחת שיחה חדשה</h3>

                        <form class="start-conversation-form" action="sendMessage"
                            method="post">
                            <input type="text" name="receiverUsername"
                                placeholder="שם משתמש של הנמען" required />
                            <textarea name="content"
                                placeholder="כתבי כאן את ההודעה הראשונה..." required></textarea>
                            <button class="new-message-btn" type="submit">
                                <i class="bi bi-send"></i> שלחי הודעה
                            </button>
                        </form>
                    </div>

                    <%
                    if (conversationUsers != null && !conversationUsers.isEmpty()) {
                    %>
                    <div class="messages-list" id="conversationList">
                        <%
                        for (User user : conversationUsers) {
                            boolean active = selectedUsername != null && selectedUsername.equals(user.getUsername());

                            PrivateMessage lastMessage = lastMessageMap != null ? lastMessageMap.get(user.getUserId()) : null;

                            String previewText = "לחצי כדי לפתוח את השיחה";
                            String previewTime = "";

                            if (lastMessage != null) {
                                previewText = lastMessage.getContent();

                                if (previewText != null && previewText.length() > 28) {
                                    previewText = previewText.substring(0, 28) + "...";
                                }

                                if (lastMessage.getCreatedAt() != null) {
                                    previewTime = lastMessage.getCreatedAt().format(timeFormatter);
                                }
                            }
                        %>
                        <a
                            href="messages?user=<%= URLEncoder.encode(user.getUsername(), "UTF-8") %>"
                            class="conversation-user-card <%= active ? "active" : "" %> conversation-item"
                            data-username="<%= user.getUsername().toLowerCase() %>">

                            <div class="conversation-user-top">
                                <div class="conversation-user-avatar"
                                     style="<%= getAvatarStyle(user.getUsername()) %>">
                                    <%= user.getUsername().substring(0, 1).toUpperCase() %>
                                </div>

                                <div class="conversation-user-meta">
                                    <h3 class="conversation-user-name"><%= user.getUsername() %></h3>
                                    <p class="conversation-user-text"><%= previewText %></p>
                                </div>

                                <span class="conversation-user-time"><%= previewTime %></span>
                            </div>
                        </a>
                        <%
                        }
                        %>
                    </div>
                    <%
                    } else {
                    %>
                    <div class="empty-sidebar-state">
                        <div class="empty-state-icon">📭</div>
                        <h3>אין שיחות עדיין</h3>
                        <p>ברגע שתשלחי הודעה חדשה או תקבלי הודעה, כאן תופיע רשימת
                            השיחות שלך.</p>
                    </div>
                    <%
                    }
                    %>
                </aside>

                <section class="chat-panel-custom chat-panel-filled">

                    <div class="chat-top-error" id="chatTopError"
                        style="<%= (messageError != null && !messageError.isEmpty()) ? "" : "display:none;" %>">
                        <div class="inline-error-message" id="chatErrorMessage">
                            <%= messageError != null ? messageError : "" %>
                        </div>
                    </div>

                    <%
                    if (selectedUsername != null && !selectedUsername.trim().isEmpty()) {
                    %>

                    <div class="chat-topbar">
                        <div class="chat-user-box">
                            <div class="chat-user-avatar"
                                 style="<%= getAvatarStyle(selectedUsername) %>">
                                <%= selectedUsername.substring(0, 1).toUpperCase() %>
                            </div>

                            <div class="chat-user-details">
                                <h2><%= selectedUsername %></h2>
                                <p>שיחה פרטית</p>
                            </div>
                        </div>
                    </div>

                    <div class="chat-messages-area" id="chatMessagesArea">
                        <%
                        if (conversation != null && !conversation.isEmpty()) {
                            for (PrivateMessage message : conversation) {
                                boolean sentByMe = message.getSender().getUserId().equals(loggedInUser.getUserId());
                        %>
                        <div class="message-row <%= sentByMe ? "received" : "sent" %>">
                            <div class="message-bubble">
                                <div class="message-content"><%= message.getContent() %></div>

                                <div class="message-meta">
                                    <span class="message-time">
                                        <%= message.getCreatedAt() != null ? message.getCreatedAt().format(timeFormatter) : "" %>
                                    </span>

                                    <%
                                    if (sentByMe) {
                                    %>
                                    <form action="deleteMessage" method="post"
                                        class="delete-message-form ajax-delete-form">
                                        <input type="hidden" name="messageId"
                                            value="<%= message.getMessageId() %>" />
                                        <input type="hidden" name="receiverUsername"
                                            value="<%= selectedUsername %>" />
                                        <button type="submit" class="delete-message-btn"
                                            title="מחקי הודעה">
                                            <i class="bi bi-trash3"></i>
                                        </button>
                                    </form>
                                    <%
                                    }
                                    %>
                                </div>
                            </div>
                        </div>
                        <%
                            }
                        } else {
                        %>
                        <div class="no-conversation-yet" id="noConversationYet">
                            עדיין אין הודעות בשיחה הזאת.<br>
                            אפשר לשלוח עכשיו את ההודעה הראשונה.
                        </div>
                        <%
                        }
                        %>
                    </div>

                    <div class="chat-form-wrap">
                        <form class="chat-form" id="chatForm" action="sendMessage" method="post">
                            <input type="hidden" name="receiverUsername"
                                value="<%= selectedUsername %>" />
                            <input type="text" id="chatMessageInput" name="content"
                                placeholder="כתבי הודעה..." autocomplete="off" required />
                            <button class="send-message-btn" id="sendMessageBtn" type="submit">
                                <i class="bi bi-send"></i> שלחי
                            </button>
                        </form>
                    </div>

                    <%
                    } else {
                    %>

                    <div class="empty-chat-content">
                        <div class="empty-chat-icon">💬</div>
                        <h2>עדיין לא נבחרה שיחה</h2>
                        <p>
                            בחרי שיחה קיימת מהרשימה,<br>
                            או לחצי על "הודעה חדשה" כדי להתחיל שיחה חדשה.
                        </p>

                        <button class="new-message-btn empty-chat-btn" type="button"
                            onclick="toggleNewMessageBox()">
                            <i class="bi bi-envelope-plus"></i> התחילי שיחה חדשה
                        </button>
                    </div>

                    <%
                    }
                    %>

                </section>

            </div>
        </div>

    </div>

    <script>
        function toggleNewMessageBox() {
            const box = document.getElementById('newMessageBox');
            box.classList.toggle('open');

            if (box.classList.contains('open')) {
                setTimeout(function() {
                    box.scrollIntoView({
                        behavior : 'smooth',
                        block : 'nearest'
                    });
                }, 80);
            }
        }

        function filterConversations() {
            const input = document.getElementById('conversationSearch');
            const filter = input.value.toLowerCase();
            const items = document.querySelectorAll('.conversation-item');

            items.forEach(function(item) {
                const username = item.getAttribute('data-username');
                item.style.display = username.includes(filter) ? 'block' : 'none';
            });
        }

        function scrollChatToBottom() {
            const chatArea = document.getElementById('chatMessagesArea');

            if (chatArea) {
                chatArea.scrollTop = chatArea.scrollHeight;
            }
        }

        function getCurrentTimeText() {
            const now = new Date();
            const hours = String(now.getHours()).padStart(2, '0');
            const minutes = String(now.getMinutes()).padStart(2, '0');
            return hours + ":" + minutes;
        }

        function showChatError(message) {
            const errorWrap = document.getElementById('chatTopError');
            const errorMessage = document.getElementById('chatErrorMessage');

            if (errorWrap && errorMessage) {
                errorMessage.textContent = message;
                errorWrap.style.display = 'block';
            }
        }

        function clearChatError() {
            const errorWrap = document.getElementById('chatTopError');
            const errorMessage = document.getElementById('chatErrorMessage');

            if (errorWrap && errorMessage) {
                errorMessage.textContent = '';
                errorWrap.style.display = 'none';
            }
        }

        function bindDeleteForms() {
            const deleteForms = document.querySelectorAll('.ajax-delete-form');

            deleteForms.forEach(function(form) {
                if (form.dataset.bound === 'true') {
                    return;
                }

                form.dataset.bound = 'true';

                form.addEventListener('submit', function(event) {
                    event.preventDefault();

                    clearChatError();

                    const formData = new URLSearchParams();
                    formData.append('messageId', form.querySelector('input[name="messageId"]').value);
                    formData.append('receiverUsername', form.querySelector('input[name="receiverUsername"]').value);

                    fetch('deleteMessage', {
                        method : 'POST',
                        headers : {
                            'X-Requested-With' : 'XMLHttpRequest',
                            'Content-Type' : 'application/x-www-form-urlencoded; charset=UTF-8'
                        },
                        body : formData.toString()
                    })
                    .then(function(response) {
                        if (!response.ok) {
                            throw new Error('אירעה שגיאה במחיקת ההודעה');
                        }

                        const messageRow = form.closest('.message-row');

                        if (messageRow) {
                            messageRow.remove();
                        }

                        const chatArea = document.getElementById('chatMessagesArea');

                        if (chatArea && !chatArea.querySelector('.message-row')) {
                            const emptyState = document.createElement('div');
                            emptyState.className = 'no-conversation-yet';
                            emptyState.id = 'noConversationYet';
                            emptyState.innerHTML = 'עדיין אין הודעות בשיחה הזאת.<br>אפשר לשלוח עכשיו את ההודעה הראשונה.';
                            chatArea.appendChild(emptyState);
                        }
                    })
                    .catch(function(error) {
                        showChatError(error.message || 'אירעה שגיאה במחיקת ההודעה');
                    });
                });
            });
        }

        function appendMyMessage(content, messageId) {
            const chatArea = document.getElementById('chatMessagesArea');
            const emptyState = document.getElementById('noConversationYet');
            const receiverUsernameInput = document.querySelector('#chatForm input[name="receiverUsername"]');

            if (!chatArea) {
                return;
            }

            if (emptyState) {
                emptyState.remove();
            }

            const receiverUsername = receiverUsernameInput ? receiverUsernameInput.value : '';

            const messageRow = document.createElement('div');
            messageRow.className = 'message-row received';

            const messageBubble = document.createElement('div');
            messageBubble.className = 'message-bubble';

            const messageContent = document.createElement('div');
            messageContent.className = 'message-content';
            messageContent.textContent = content;

            const messageMeta = document.createElement('div');
            messageMeta.className = 'message-meta';

            const messageTime = document.createElement('span');
            messageTime.className = 'message-time';
            messageTime.textContent = getCurrentTimeText();

            const deleteForm = document.createElement('form');
            deleteForm.action = 'deleteMessage';
            deleteForm.method = 'post';
            deleteForm.className = 'delete-message-form ajax-delete-form';

            const messageIdInput = document.createElement('input');
            messageIdInput.type = 'hidden';
            messageIdInput.name = 'messageId';
            messageIdInput.value = messageId;

            const receiverInput = document.createElement('input');
            receiverInput.type = 'hidden';
            receiverInput.name = 'receiverUsername';
            receiverInput.value = receiverUsername;

            const deleteButton = document.createElement('button');
            deleteButton.type = 'submit';
            deleteButton.className = 'delete-message-btn';
            deleteButton.title = 'מחקי הודעה';
            deleteButton.innerHTML = '<i class="bi bi-trash3"></i>';

            deleteForm.appendChild(messageIdInput);
            deleteForm.appendChild(receiverInput);
            deleteForm.appendChild(deleteButton);

            messageMeta.appendChild(messageTime);
            messageMeta.appendChild(deleteForm);

            messageBubble.appendChild(messageContent);
            messageBubble.appendChild(messageMeta);
            messageRow.appendChild(messageBubble);
            chatArea.appendChild(messageRow);

            bindDeleteForms();
            scrollChatToBottom();
        }

        window.addEventListener('load', function() {
            const chatArea = document.getElementById('chatMessagesArea');
            const chatForm = document.getElementById('chatForm');
            const chatInput = document.getElementById('chatMessageInput');
            const sendButton = document.getElementById('sendMessageBtn');

            if (chatArea) {
                scrollChatToBottom();
            }

            if (chatInput) {
                chatInput.focus();
            }

            bindDeleteForms();

            if (chatForm && chatInput) {
                chatForm.addEventListener('submit', function(event) {
                    event.preventDefault();

                    const content = chatInput.value.trim();

                    if (!content) {
                        return;
                    }

                    const formData = new URLSearchParams();
                    formData.append('receiverUsername', chatForm.querySelector('input[name="receiverUsername"]').value);
                    formData.append('content', content);

                    clearChatError();

                    if (sendButton) {
                        sendButton.disabled = true;
                    }

                    fetch('sendMessage', {
                        method : 'POST',
                        headers : {
                            'X-Requested-With' : 'XMLHttpRequest',
                            'Content-Type' : 'application/x-www-form-urlencoded; charset=UTF-8'
                        },
                        body : formData.toString()
                    })
                    .then(async function(response) {
                        const data = await response.json();

                        if (!response.ok || data.status !== 'SUCCESS') {
                            throw new Error(data.message || 'אירעה שגיאה בשליחת ההודעה');
                        }

                        appendMyMessage(content, data.messageId);
                        chatInput.value = '';
                        chatInput.focus();
                    })
                    .catch(function(error) {
                        showChatError(error.message || 'אירעה שגיאה בשליחת ההודעה');
                        chatInput.focus();
                    })
                    .finally(function() {
                        if (sendButton) {
                            sendButton.disabled = false;
                        }
                    });
                });
            }
        });
    </script>

</body>
</html>