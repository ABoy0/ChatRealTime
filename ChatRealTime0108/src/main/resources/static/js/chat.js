document.addEventListener("DOMContentLoaded", () => {
  const apiUrl = "http://localhost:7575/api/auth";


  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      const username = document.getElementById("username").value.trim();
      const password = document.getElementById("password").value.trim();
      const roomId = document.getElementById("roomSelect").value;

      try {
        const res = await fetch(`${apiUrl}/login`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ username, password }),
        });

        if (res.ok) {
          const data = await res.json();
          let jwt = "";

          try {
            const inner = JSON.parse(data.token);
            jwt = inner.token;
          } catch (e) {
            jwt = data.token;
          }

          localStorage.setItem("token", jwt);
          localStorage.setItem("username", username);
          localStorage.setItem("roomId", roomId);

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
          body: JSON.stringify({ username, password, role: "STUDENT" }),
        });

        if (res.ok) {
          alert("Đăng ký thành công! Mời đăng nhập.");
          window.location.href = "/login";
        } else {
          alert("Đăng ký thất bại. Tên người dùng đã tồn tại?");
        }
      } catch (err) {
        console.error("Lỗi đăng ký:", err);
        alert("Không thể kết nối đến máy chủ.");
      }
    });
  }


  if (window.location.pathname === "/chat") {
    const messagesDiv = document.getElementById("messages");
    const messageForm = document.getElementById("messageForm");
    const messageInput = document.getElementById("messageInput");
    const userList = document.getElementById("userList");

    const token = localStorage.getItem("token");
    const username = localStorage.getItem("username");
    const roomId = localStorage.getItem("roomId");

    if (!token?.startsWith("eyJ") || !username || !roomId) {
      alert("Bạn chưa đăng nhập hoặc thiếu thông tin.");
      window.location.href = "/login";
      return;
    }

    let stompClient;
    const socket = new SockJS("/ws");
    stompClient = Stomp.over(socket);

    stompClient.connect(
      {
        Authorization: "Bearer " + token,
        username: username,
        roomId: roomId
      },
      () => {
        console.log("✅ STOMP đã kết nối");


        stompClient.subscribe(`/topic/room/${roomId}`, (message) => {
          const msg = JSON.parse(message.body);
          appendMessage(msg);
        });


        stompClient.subscribe(`/topic/room/${roomId}/users`, (message) => {
          const users = JSON.parse(message.body);
          userList.innerHTML = "";
          users.forEach((u) => {
            const li = document.createElement("li");
            li.textContent = `${u.username} ${u.online ? "✅" : "❌"}`;
            li.className = u.online ? "online" : "offline";
            userList.appendChild(li);
          });
        });


        stompClient.send("/app/chat.addUser", {}, JSON.stringify({
          sender: username,
          type: "JOIN",
          roomId: roomId
        }));

        stompClient.send("/app/chat.getUsers", {}, JSON.stringify({
          roomId: roomId
        }));
      },
      (error) => {
        console.error("⛔ Lỗi STOMP:", error);
        alert("Không thể kết nối WebSocket.");
        window.location.href = "/login";
      }
    );


    messageForm.addEventListener("submit", (e) => {
      e.preventDefault();
      const message = messageInput.value.trim();
      if (message && stompClient?.connected) {
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify({
          sender: username,
          content: message,
          type: "CHAT",
          roomId: roomId
        }));
        messageInput.value = "";
      }
    });

    function scrollToBottom() {
      messagesDiv.scrollTop = messagesDiv.scrollHeight;
    }

    function escapeHtml(text) {
      const div = document.createElement("div");
      div.innerText = text;
      return div.innerHTML;
    }
  }

});
