let stompClient = null;
let connected = false;
let currentRoom = null;
let currentUsername = null;
let subscription = null;

function setConnected(state) {
    connected = state;
    document.getElementById("sendBtn").disabled = !state;
    document.getElementById("messageInput").disabled = !state;

    if (state) {
        document.getElementById("login-section").classList.add("hidden");
        document.getElementById("chat-section").classList.add("active");
        document.getElementById("roomInfo").innerHTML =
            `<span class="status-indicator status-connected"></span>Room: ${currentRoom} • User: ${currentUsername}`;
    }
}

function connect() {
    if (connected) return;

    const username = document.getElementById("usernameInput").value.trim();
    const room = document.getElementById("roomInput").value.trim();

    if (!username) {
        alert("Please enter your name");
        return;
    }

    if (!room) {
        alert("Please enter a room name");
        return;
    }

    currentUsername = username;
    currentRoom = room;

    const socket = new SockJS("/chat");
    stompClient = Stomp.over(socket);

    stompClient.connect({ username }, () => {
        setConnected(true);

        // Subscribe to history queue
        stompClient.subscribe("/user/queue/history", (payload) => {
            showMessage(JSON.parse(payload.body));
        });

        // Subscribe to room
        joinRoom(room);
    }, (error) => {
        console.error("Connection error:", error);
        alert("Failed to connect. Please try again.");
    });
}

function joinRoom(room) {
    if (subscription) {
        subscription.unsubscribe();
    }

    currentRoom = room;

    subscription = stompClient.subscribe(
        `/topic/chat/${room}`,
        (payload) => showMessage(JSON.parse(payload.body))
    );
}

function sendMessage() {
    if (!connected || !currentRoom) return;

    const message = document.getElementById("messageInput").value.trim();
    if (!message) return;

    stompClient.send(
        "/app/sendMessage",
        {},
        JSON.stringify({
            message: message,
            room: currentRoom
        })
    );

    document.getElementById("messageInput").value = "";
}

function showMessage(msg) {
    const chat = document.getElementById("chat-box");
    const div = document.createElement("div");

    if (msg.type === "JOIN") {
        div.className = "message system join";
        div.textContent = `🟢 ${msg.sender} joined the room`;
    } else if (msg.type === "LEAVE") {
        div.className = "message system leave";
        div.textContent = `🔴 ${msg.sender} left the room`;
    } else if (msg.type === "CHAT") {
        // Determine if message is sent by me or received from others
        const isMe = msg.sender === currentUsername;
        const messageTypeClass = isMe ? "sent" : "received";

        div.className = `message chat ${messageTypeClass}`;
        div.innerHTML = `
                <div class="message-sender">${msg.sender}</div>
                <div class="message-text">${escapeHtml(msg.message)}</div>
            `;
    }

    chat.appendChild(div);
    chat.scrollTop = chat.scrollHeight;
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Event Listeners
document.addEventListener('DOMContentLoaded', () => {
    document.getElementById("joinBtn").onclick = connect;
    document.getElementById("sendBtn").onclick = sendMessage;

    document.getElementById("messageInput").addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
            sendMessage();
        }
    });

    document.getElementById("usernameInput").addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
            document.getElementById("roomInput").focus();
        }
    });

    document.getElementById("roomInput").addEventListener("keypress", (e) => {
        if (e.key === "Enter") {
            connect();
        }
    });
});