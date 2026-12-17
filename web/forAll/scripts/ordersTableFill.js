document.addEventListener("DOMContentLoaded", () => {
    fetch("/orders/getOrders")
        .then(response => {
            if (!response.ok) throw new Error("Ошибка при загрузке заказов");
            return response.json();
        })
        .then(data => {
            const tbody = document.querySelector("#orders-table tbody");
            if (data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="3">Заказов пока нет</td></tr>';
                return;
            }
            data.forEach(order => {
                const row = document.createElement("tr");
                row.innerHTML = `
                    <td>${order.orderId}</td>
                    <td>${order.createdAt.replace('T', ' ').slice(0, 16)}</td>
                    <td>${order.totalPrice} ₽</td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(err => {
            const tbody = document.querySelector("#orders-table tbody");
            tbody.innerHTML = '<tr><td colspan="3">Ошибка загрузки заказов</td></tr>';
            console.error(err);
        });
});