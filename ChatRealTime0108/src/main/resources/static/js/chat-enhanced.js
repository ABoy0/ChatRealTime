let stompClient;
let username;
let typingTimeout;

function getCurrentTimestamp() {
  const now = new Date();
  const tzOffset = now.getTimezoneOffset() * 60000; // phút → mili giây
  const localTime = new Date(now - tzOffset);
  return localTime.toISOString(); // ISO theo giờ máy người dùng
}

document.addEventListener("DOMContentLoaded", () => {
  const rawToken = localStorage.getItem("token");
  const roomId = localStorage.getItem("roomId");
  let token;

  try {
    const parsed = JSON.parse(rawToken);
    token = parsed.token;
    username = parsed.username;
  } catch {
    token = rawToken;
    username = localStorage.getItem("username");
  }

  if (!token || !username || !roomId || token.length < 20 || !token.startsWith("eyJ")) {
    alert("Bạn cần đăng nhập để vào phòng chat.");
    window.location.href = "/login";
    return;
  }

  applySavedTheme();
  connect(token, roomId);

  fetch(`/api/messages/${roomId}`, {
    headers: { "Authorization": `Bearer ${token}` }
  })
    .then(res => res.json())
    .then(messages => messages.forEach(msg => appendMessage(msg)))
    .catch(err => console.error("❌ Không thể tải tin nhắn:", err));

  document.getElementById("messageForm").addEventListener("submit", e => {
    e.preventDefault();
    sendMessage();
  });

  document.getElementById("messageInput").addEventListener("input", () => {
    if (stompClient?.connected) {
      stompClient.send("/app/chat.typing", {}, JSON.stringify({ username, typing: true }));
      clearTimeout(typingTimeout);
      typingTimeout = setTimeout(() => {
        stompClient.send("/app/chat.typing", {}, JSON.stringify({ username, typing: false }));
      }, 2000);
    }
  });

  document.getElementById("imageInput").addEventListener("change", sendImage);
  document.getElementById("fileInput").addEventListener("change", sendFile);
});

function connect(token, roomId) {
  const socket = new SockJS("/ws");
  stompClient = Stomp.over(socket);

  stompClient.connect(
    { Authorization: `Bearer ${token}`, username, roomId },
    () => {
      stompClient.subscribe(`/topic/room/${roomId}`, message => appendMessage(JSON.parse(message.body)));

      stompClient.subscribe(`/topic/room/${roomId}/users`, message => {
        const users = JSON.parse(message.body);
        updateUserList(users);
      });

      stompClient.subscribe(`/topic/room/${roomId}/typing`, message => {
        const { username: u, typing } = JSON.parse(message.body);
        if (u !== username) showTyping(u, typing);
      });

      stompClient.send("/app/chat.addUser", {}, JSON.stringify({
        sender: username,
        type: "JOIN",
        content: "",
        roomId
      }));

      stompClient.send("/app/chat.getUsers", {}, JSON.stringify({ roomId }));
    },
    error => {
      console.error("⛔ WebSocket lỗi:", error);
      alert("Không thể kết nối máy chủ.");
      window.location.href = "/login";
    }
  );
}

function sendMessage() {
  const content = document.getElementById("messageInput").value.trim();
  const replyRef = document.getElementById("replyRef")?.textContent.trim();
  const roomId = localStorage.getItem("roomId");

  // Không gửi nếu đang reply tin hệ thống "vào phòng" hoặc "rời phòng"
  const isSystemJoinLeave =
    replyRef?.includes("đã vào phòng") || replyRef?.includes("đã rời phòng");

  if (isSystemJoinLeave) {
    // Xóa nội dung reply để tránh gửi
    document.getElementById("replyRef").textContent = '';
    document.getElementById("replyBox").style.display = "none";
    return;
  }

  if (content && stompClient?.connected) {
    const fullContent = replyRef
      ? `<div class="reply-box"><i>${escapeHtml(replyRef)}</i></div><div>${escapeHtml(content)}</div>`
      : escapeHtml(content);

    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
      sender: username,
      content: fullContent,
      type: "CHAT",
      roomId,
      timestamp: getCurrentTimestamp()
    }));

    document.getElementById("messageInput").value = '';
    document.getElementById("replyRef").textContent = '';
    document.getElementById("replyBox").style.display = "none";

    stompClient.send("/app/chat.typing", {}, JSON.stringify({ username, typing: false }));
  }
}

function sendImage(event) {
  const file = event.target.files[0];
  if (!file) return;
  const roomId = localStorage.getItem("roomId");

  const reader = new FileReader();
  reader.onload = () => {
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
      sender: username,
      content: `<img src="${reader.result}" style="max-width:200px;" />`,
      type: "IMAGE",
      roomId,
      timestamp: getCurrentTimestamp(),

      // 👇 Gửi metadata cho backend lưu attachments
      fileName: file.name,
      fileType: file.type,
      fileSize: file.size,
      fileUrl: reader.result
    }));
  };
  reader.readAsDataURL(file);
}

function sendFile(event) {
  const file = event.target.files[0];
  if (!file) return;
  const roomId = localStorage.getItem("roomId");

  const reader = new FileReader();
  reader.onload = () => {
    const link = `<a href="${reader.result}" download="${file.name}" style="color:#00bcd4;">📎 ${file.name}</a>`;
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
      sender: username,
      content: link,
      type: "FILE",
      roomId,
      timestamp: getCurrentTimestamp(),
      // 👇 Gửi metadata cho backend lưu attachments
      fileName: file.name,
      fileType: file.type,
      fileSize: file.size,
      fileUrl: reader.result
    }));
  };
  reader.readAsDataURL(file);
}

function appendMessage(msg) {
  const container = document.createElement("div");
  container.className = "message-container";

  const div = document.createElement("div");
  const isSender = msg.sender === username;
  div.className = isSender ? "message sent" : "message received";

  const timeSpan = document.createElement("div");
  timeSpan.className = "timestamp";
  timeSpan.textContent = msg.timestamp ? new Date(msg.timestamp).toLocaleString("vi-VN") : getCurrentTimestamp();

  if (msg.type === "JOIN") {
    div.innerHTML = `<span style="color: violet;"><i class="fa fa-user"></i> ${msg.sender} đã vào phòng.</span>`;
  } else if (msg.type === "LEAVE") {
    div.innerHTML = `<span style="color: #ff6666;"><i class="fa fa-sign-out"></i> ${msg.sender} đã rời phòng.</span>`;
  } else {
    const senderTag = !isSender ? `<b>${msg.sender}:</b><br/>` : "";
    div.innerHTML = `${senderTag}${msg.content}`;
  }

  const replyBtn = document.createElement("button");
  replyBtn.textContent = "↩️ Trả lời";
  replyBtn.className = "reply-btn";
  replyBtn.onclick = () => {
    document.getElementById("replyBox").style.display = "block";
    document.getElementById("replyRef").textContent = msg.content.replace(/<[^>]+>/g, '');
    document.getElementById("messageInput").focus();
  };

  container.appendChild(div);
  container.appendChild(timeSpan);
  if (msg.type !== "JOIN" && msg.type !== "LEAVE") {
    container.appendChild(replyBtn);
  }

  document.getElementById("messages").appendChild(container);
  autoScroll();

  if (msg.type === "CHAT" && isSoundEnabled()) {
    playSound();
  }
}
function updateUserList(users) {
  const userList = document.getElementById("userList");
  userList.innerHTML = "";
  users.forEach(u => {
    const li = document.createElement("li");
    const dot = document.createElement("span");
    dot.className = "status-dot " + (u.online ? "online" : "offline");
    li.appendChild(dot);
    li.appendChild(document.createTextNode(" " + u.username));
    userList.appendChild(li);
  });
}

function showTyping(user, isTyping) {
  let el = document.getElementById(`typing-${user}`);
  if (isTyping) {
    if (!el) {
      el = document.createElement("div");
      el.id = `typing-${user}`;
      el.className = "typing-indicator";
      el.textContent = `${user} đang nhập...`;
document.getElementById("messages").appendChild(el);
    }
  } else {
    if (el) el.remove();
  }
}

function cancelReply() {
  document.getElementById("replyBox").style.display = "none";
  document.getElementById("replyRef").textContent = "";
}

function escapeHtml(text) {
  const div = document.createElement("div");
  div.innerText = text;
  return div.innerHTML;
}

function autoScroll() {
  const chat = document.getElementById("messages");
  chat.scrollTop = chat.scrollHeight;
}

function toggleEmoji() {
  const picker = document.getElementById("emojiPicker");
  picker.style.display = picker.style.display === "none" ? "block" : "none";
}

function addEmoji(e) {
  const input = document.getElementById("messageInput");
  input.value += e;
  input.focus();
}

function playSound() {
  const audio = document.getElementById("notifySound");
  if (audio) audio.play().catch(() => {});
}

function isSoundEnabled() {
  return localStorage.getItem("sound") !== "off";
}

function toggleSound() {
  const current = isSoundEnabled();
  localStorage.setItem("sound", current ? "off" : "on");
  alert(!current ? "🔔 Âm thanh bật" : "🔕 Âm thanh tắt");
}

function toggleTheme() {
  const isLight = document.body.classList.toggle("light");
  localStorage.setItem("theme", isLight ? "light" : "dark");
  document.body.classList.toggle("dark-mode", !isLight);
}

function applySavedTheme() {
  const saved = localStorage.getItem("theme");
  if (saved === "light") {
    document.body.classList.add("light");
    document.body.classList.remove("dark-mode");
  } else {
    document.body.classList.add("dark-mode");
  }
}

function logout() {
  const username = localStorage.getItem("username");
  const roomId = localStorage.getItem("roomId");

  if (stompClient?.connected) {
    // Gửi thông báo rời phòng
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
      sender: username,
      content: "",
      type: "LEAVE",
      roomId,
      timestamp: getCurrentTimestamp()
    }));

    // Gửi sự kiện userLeft để xoá khỏi danh sách
    stompClient.send("/app/userLeft", {}, JSON.stringify({ username }));

    // Ngắt kết nối và chuyển trang
    stompClient.disconnect(() => {
      console.log("✅ Ngắt kết nối WebSocket");
      localStorage.clear();
      window.location.href = "/login";
    });
  } else {
    localStorage.clear();
    window.location.href = "/login";
  }
}

// Lắng nghe sự kiện userLeft để xoá tên khỏi danh sách
stompClient.subscribe("/topic/room/" + roomId + "/users", (message) => {
  const users = JSON.parse(message.body);
  const userList = document.getElementById("userList");
  userList.innerHTML = "";

  users.forEach((user) => {
    const li = document.createElement("li");
    li.textContent = user.username;
    userList.appendChild(li);
  });
});
function toggleSettings() {
  const panel = document.getElementById("settingsPanel");
  panel.style.display = panel.style.display === "none" ? "block" : "none";
}

let soundReady = false;
window.addEventListener("click", () => {
  if (!soundReady) {
    const audio = document.getElementById("notifySound");
    if (audio) audio.play().catch(() => {});
    soundReady = true;
  }
});
