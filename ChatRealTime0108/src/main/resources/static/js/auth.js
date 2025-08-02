document.addEventListener("DOMContentLoaded", () => {
  const apiUrl = "http://localhost:7575/api/auth";

  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      const username = document.getElementById("username").value.trim();
      const password = document.getElementById("password").value.trim();

      try {
        const res = await fetch(`${apiUrl}/login`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ username, password }),
        });

        if (res.ok) {
          const data = await res.json();
          localStorage.setItem("token", data.token);
          localStorage.setItem("username", username);
          localStorage.setItem("loginTime", new Date().toISOString());
          window.location.href = "/chat";
        } else {
          alert("Đăng nhập thất bại. Sai thông tin?");
        }
      } catch (err) {
        console.error("Lỗi đăng nhập:", err);
        alert("Không thể kết nối đến máy chủ.");
      }
    });
  }

 
  const registerForm = document.getElementById("registerForm");
  if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      const username = document.getElementById("username").value.trim();
      const password = document.getElementById("password").value.trim();

      try {
        const res = await fetch(`${apiUrl}/register`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ username, password }),
        });

        if (res.ok) {
          alert("Đăng ký thành công! Mời đăng nhập.");
          window.location.href = "/login.html";
        } else {
          alert("Đăng ký thất bại. Tên đã tồn tại?");
        }
      } catch (err) {
        console.error("Lỗi đăng ký:", err);
        alert("Không thể kết nối đến máy chủ.");
      }
    });
  }

 
  if (window.location.pathname.includes("chat")) {
    const messagesDiv = document.getElementById("messages");
    const messageForm = document.getElementById("messageForm");
    const messageInput = document.getElementById("messageInput");
    const userList = document.getElementById("userList");
    const currentUserSpan = document.getElementById("currentUser");
    const audio = new Audio("/sounds/notify.mp3");

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");

    if (!token || !username || token.length < 20) {
      alert("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.");
      window.location.href = "/login.html";
      return;
    }

    currentUserSpan.textContent = username;

    const socket = new WebSocket(`ws://localhost:7575/ws/chat?token=${token}`);

    socket.onopen = () => {
      console.log("✅ WebSocket đã kết nối.");
      messageInput.focus();
    };

    socket.onerror = (error) => {
      console.error("WebSocket lỗi:", error);
      alert("Không thể kết nối đến máy chủ chat.");
      window.location.href = "/login.html";
    };

    socket.onmessage = (event) => {
      const msg = JSON.parse(event.data);

      if (msg.type === "MESSAGE") {
        const time = new Date().toLocaleTimeString();
        const div = document.createElement("div");
        div.innerHTML = `<span>[${time}] <b>${msg.sender}:</b> ${msg.content}</span>`;
        messagesDiv.appendChild(div);
        messagesDiv.scrollTop = messagesDiv.scrollHeight;
        audio.play();
      }

      if (msg.type === "USERS") {
        userList.innerHTML = "";
        const onlineUsers = msg.users
          .filter((u) => u.online)
          .sort((a, b) => a.username.localeCompare(b.username));
        const offlineUsers = msg.users.filter((u) => !u.online);

        onlineUsers.concat(offlineUsers).forEach((u) => {
          const li = document.createElement("li");
          li.textContent = `${u.username} ${u.online ? "✅" : "❌"}`;
          li.className = u.online ? "online" : "offline";
          userList.appendChild(li);
        });
      }
    };

    socket.onclose = (event) => {
      console.warn("WebSocket đóng:", event);
      alert("⛔ Mất kết nối hoặc phiên đăng nhập hết hạn.");
      window.location.href = "/login.html";
    };

    messageForm.addEventListener("submit", (e) => {
      e.preventDefault();
      const message = messageInput.value.trim();
      if (message && socket.readyState === WebSocket.OPEN) {
        socket.send(JSON.stringify({ type: "MESSAGE", content: message }));
        messageInput.value = "";
      }
    });
  }
});