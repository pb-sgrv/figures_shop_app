let quantity = 1;

const quantityDisplay = document.getElementById("quantity");
const increaseBtn = document.getElementById("increase");
const decreaseBtn = document.getElementById("decrease");
const productNameSpan = document.getElementById("prod_name");
const addToCartBtn = document.querySelector(".add-to-cart"); // Кнопка "Добавить в корзину"
const quantityContainer = document.querySelector("li:has(#quantity)"); // Контейнер для поля количества

function getStockFromDOM() {
    const stockElement = document.getElementById("stock");
    if (!stockElement) return 0;

    const match = stockElement.textContent.match(/\d+/); // Найти число
    if (!match) {
        return 0; // Если число не найдено, возвращаем 0
    }
    return parseInt(match[0]);
}

function updateButtons() {
    const stockAvailable = getStockFromDOM();
    const maxQuantity = Math.min(5, stockAvailable);

    increaseBtn.disabled = quantity >= maxQuantity;
    decreaseBtn.disabled = quantity <= 1;

    // Логика для кнопки "Добавить в корзину"
    if (stockAvailable <= 0) {
        addToCartBtn.disabled = true;
        addToCartBtn.style.backgroundColor = "#ccc"; // Серый цвет для неактивной кнопки
        addToCartBtn.style.cursor = "not-allowed"; // Убираем курсор
        quantityContainer.style.display = "none"; // Скрываем поле количество
    } else {
        addToCartBtn.disabled = false;
        addToCartBtn.style.backgroundColor = "#ffe135"; // Исходный цвет кнопки
        addToCartBtn.style.cursor = "pointer"; // Восстанавливаем курсор
        quantityContainer.style.display = "block"; // Показываем поле количество
    }
}

increaseBtn.addEventListener("click", () => {
    const stockAvailable = getStockFromDOM();
    const maxQuantity = Math.min(5, stockAvailable);

    if (quantity < maxQuantity) {
        quantity++;
        quantityDisplay.textContent = quantity;
        updateButtons();
    }
});

decreaseBtn.addEventListener("click", () => {
    if (quantity > 1) {
        quantity--;
        quantityDisplay.textContent = quantity;
        updateButtons();
    }
});

addToCartBtn.addEventListener("click", async () => {
    const prodName = productNameSpan.textContent.trim();

    if (!prodName || isNaN(quantity) || quantity <= 0) {
        alert("Некорректные данные для добавления в корзину.");
        return;
    }

    try {
        const response = await fetch("/cart/add", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({
                prodName: prodName,
                quantity: quantity
            })
        });

        if (response.ok) {
            const message = await response.text();
            updateCartCount();
        } else {
            const error = await response.text();
            alert("Ошибка: " + error);
        }
    } catch (err) {
        console.error("Ошибка при добавлении товара в корзину:", err);
        alert("Не удалось добавить товар в корзину.");
    }
});
window.addEventListener("load", () => {
    setTimeout(updateButtons, 200); // Ждём загрузки stock
});
