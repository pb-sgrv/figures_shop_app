async function fetchCartItems() {
    const response = await fetch('/cart/items');
    if (response.ok) {
        const items = await response.json();
        displayCartItems(items); // updateTotalPrice вызывается внутри неё
    } else {
        document.getElementById('cartList').innerHTML = '<li>Корзина пуста</li>';
        updateTotalPrice([]); // если ошибка — обнуляем сумму
    }
}

function updateTotalPrice(items) {
    // Удаляем старые элементы
    document.getElementById('priceAndButtonContainer')?.remove();

    if (items.length === 0) return;

    const total = items.reduce((sum, item) => sum + item.totalPrice, 0);

    // Создаем обёртку для суммы и кнопки
    const container = document.createElement('div');
    container.id = 'priceAndButtonContainer';
    container.style.marginTop = '30px';
    container.style.display = 'flex';
    container.style.flexDirection = 'column';
    container.style.alignItems = 'center';
    container.style.gap = '15px';

    // Элемент с итоговой суммой
    const totalPriceEl = document.createElement('div');
    totalPriceEl.id = 'totalPrice';
    totalPriceEl.style.fontWeight = 'bold';
    totalPriceEl.style.color = '#6a329f';
    totalPriceEl.style.font = 'Comic Sans MS';
    totalPriceEl.style.fontSize = '20px';
    totalPriceEl.textContent = `Итого: ${total} ₽`;

    // Кнопка оформления
    const btn = document.createElement('button');
    btn.id = 'checkoutBtn';
    btn.textContent = 'Оформить заказ';
    btn.style.fontSize = '15px';
    btn.style.backgroundColor = '#6a329f';
    btn.style.color = 'white';
    btn.style.padding = '10px 20px';
    btn.style.border = 'none';
    btn.style.borderRadius = '4px';
    btn.style.cursor = 'pointer';

    btn.onclick = () => {
        window.location.href = '/client/payment.html'; // изменить путь при необходимости
    };

    // Добавляем всё в контейнер и в документ
    container.appendChild(totalPriceEl);
    container.appendChild(btn);
    document.body.appendChild(container);
}


function displayCartItems(items) {
    const list = document.getElementById('cartList');
    list.innerHTML = '';

    if (items.length === 0) {
        list.innerHTML = '<li>Корзина пуста</li>';
    } else {
        items.forEach(item => {
            const li = document.createElement('li');
            li.textContent = `${item.productName} — ${item.quantity} шт. по ${item.unitPrice} ₽ = ${item.totalPrice} ₽ `;

            const deleteBtn = document.createElement('button');
            deleteBtn.textContent = 'Удалить';
            deleteBtn.onclick = () => removeItem(item.productName);

            li.appendChild(deleteBtn);
            list.appendChild(li);
        });
    }

    updateTotalPrice(items);
}

async function removeItem(productName) {
    const response = await fetch(`/cart/removeItem/${encodeURIComponent(productName)}`, {
        method: 'DELETE'
    });
    if (response.ok || response.status === 204) {
        fetchCartItems(); // обновим корзину и сумму
        updateCartCount();
    } else {
        alert('Не удалось удалить товар');
    }
}

fetchCartItems();
