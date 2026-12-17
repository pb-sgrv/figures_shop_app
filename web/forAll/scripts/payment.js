async function handlePayment() {
    try {
        // 1. Оформляем заказ
        const orderResponse = await fetch('/orders/place', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (!orderResponse.ok) {
            const errorText = await orderResponse.text();
            alert("Ошибка при оформлении заказа: " + errorText);
            return;
        }

        // 2. Очищаем корзину
        const clearResponse = await fetch('/cart/clear', {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (!clearResponse.ok) {
            const errorText = await clearResponse.text();
            alert("Ошибка при очистке корзины: " + errorText);
            return;
        }

        // 3. Переход на страницу успешной оплаты
        window.location.href = '/client/successfulPayment.html';

    } catch (error) {
        alert("Сетевая ошибка: " + error.message);
    }
}