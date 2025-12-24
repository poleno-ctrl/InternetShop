let stompClient = null;

async function connect() {
    const rawUserId = document.getElementById('userId').value;
    const userId = rawUserId ? rawUserId.trim() : null;

    if (!userId) {
        alert("Введите ID!");
        return;
    }

    if (stompClient !== null) {
        stompClient.disconnect();
        console.log("Предыдущее соединение закрыто.");
    }

    console.log(`Попытка подключения для UserID: '${userId}'`);

    const socket = new SockJS(`http://localhost:8080/ws?userId=${userId}`);
    stompClient = Stomp.over(socket);

    stompClient.debug = function (str) {
        console.log(str);
    };

    stompClient.connect({}, function (frame) {
        console.log('Connected: ' + frame);
        updateStatus(true);

        if (typeof showToast === 'function') {
            showToast("WebSocket подключен! Слушаем топик...", "info");
        }

        const topicName = `/topic/orders/${userId}`;
        console.log(`Subscribing to: ${topicName}`);

        stompClient.subscribe(topicName, function (notification) {
            console.log("Получено сообщение:", notification.body);

            try {
                const order = JSON.parse(notification.body);

                if (order.status === 'FINISHED') {
                    if (typeof showToast === 'function') showToast(`Заказ #${order.id} оплачен!`, "success");
                } else if (order.status === 'CANCELLED') {
                    if (typeof showToast === 'function') showToast(`Заказ #${order.id} отменен!`, "error");
                } else {
                    if (typeof showToast === 'function') showToast(`Заказ #${order.id}: ${order.status}`, "info");
                }
            } catch (e) {
                console.error("Ошибка обработки JSON:", e);
            }
        });

    }, function (error) {
        console.error("WS Error:", error);
        updateStatus(false);
        if (typeof showToast === 'function') showToast("Ошибка WebSocket", "error");
    });
}

function updateStatus(isConnected) {
    const el = document.getElementById('status');
    const btn = document.getElementById('connectBtn');
    if (isConnected) {
        el.innerText = "Статус: Подключено";
        el.className = "status-online";
        btn.disabled = true;
        btn.innerText = "Подключено";
    } else {
        el.innerText = "Статус: Ошибка";
        el.className = "status-offline";
        btn.disabled = false;
    }
}


async function createOrder() {
    const userId = document.getElementById('userId').value;
    const amount = document.getElementById('amount').value;
    const desc = document.getElementById('desc').value;

    if(!stompClient) {
        alert("Сначала нажмите 'Подключиться', чтобы увидеть результат оплаты!");
    }

    try {
        const response = await fetch('http://localhost:8080/api/orders', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                userId: parseInt(userId),
                amount: parseFloat(amount),
                description: desc
            })
        });

        if (response.ok) {
            showToast("Заказ отправлен в обработку... (Wait for Push)", "info");
        } else {
            showToast("Ошибка создания заказа", "error");
        }
    } catch (e) {
        console.error(e);
        showToast("Ошибка сети (Gateway недоступен)", "error");
    }
}

function showToast(message, type) {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerText = message;

    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 500);
    }, 5000);
}