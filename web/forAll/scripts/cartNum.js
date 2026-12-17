function updateCartCount() {
    fetch('/cart/getCartQuantity')  // Путь к вашему API для получения количества товаров в корзине
        .then(response => response.json())
        .then(data => {
            const cartCountElement = document.getElementById('cart-count');
            if (cartCountElement) {
                if (data === 0) {
                    cartCountElement.style.display = 'none';  // Скрываем элемент, если товаров в корзине 0
                } else {
                    cartCountElement.style.display = 'inline';  // Показываем элемент, если есть товары
                    cartCountElement.textContent = data;  // Обновляем отображаемое количество
                }
            }
        })
        .catch(error => console.error('Ошибка при обновлении корзины:', error));
}
window.onload = updateCartCount;