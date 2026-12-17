let productName = localStorage.getItem("selectedProduct");
productName = productName.replace(/\s+/g, '_');

let img_endpoint = '/products/images/';


fetch(img_endpoint + productName)
    .then(res => res.json())
    .then(photos => {
        const carousel = document.querySelector('.carousel'); // Находим элемент карусели

        photos.forEach((base64Image, index) => {
            // Создаем элемент div с классом item
            const itemDiv = document.createElement('div');
            itemDiv.classList.add('item');

            // Если это первый элемент, добавляем класс active
            if (index === 0) {
                itemDiv.classList.add('active');
            }

            // Создаем элемент img
            const img = document.createElement('img');
            img.src = base64Image; // Используем уже готовую строку с префиксом
            img.alt = `Image ${index + 1}`; // Устанавливаем альтернативный текст
            itemDiv.style.backgroundColor = 'rgba(0, 0, 0, 0.2)';
            // Добавляем img в itemDiv
            itemDiv.appendChild(img);

            // Вставляем itemDiv в карусель перед стрелками
            carousel.insertBefore(itemDiv, carousel.querySelector('.btn.prev'));
        });

        // Теперь вызываем функцию для инициализации точек и обработчиков событий
        initializeCarousel();
    })
    .catch(error => {
        console.error('Ошибка при загрузке изображений:', error);
    });

// Функция для инициализации карусели
function initializeCarousel() {
    let carousel = document.querySelector(".carousel");
    let items = carousel.querySelectorAll(".item");
    let dotsContainer = document.querySelector(".dots");

    // Вставляем точки в DOM
    items.forEach((_, index) => {
        let dot = document.createElement("span");
        dot.classList.add("dot");
        if (index === 0) dot.classList.add("active");
        dot.dataset.index = index;
        dotsContainer.appendChild(dot);
    });

    let dots = document.querySelectorAll(".dot");

    // Функция для отображения конкретного элемента
    function showItem(index) {
        items.forEach((item, idx) => {
            item.classList.remove("active");
            dots[idx].classList.remove("active");
            if (idx === index) {
                item.classList.add("active");
                dots[idx].classList.add("active");
            }
        });
    }

    // Обработчики событий для кнопок
    document.querySelector(".prev").addEventListener("click", () => {
        let index = [...items].findIndex((item) =>
            item.classList.contains("active")
        );
        showItem((index - 1 + items.length) % items.length);
    });

    document.querySelector(".next").addEventListener("click", () => {
        let index = [...items].findIndex((item) =>
            item.classList.contains("active")
        );
        showItem((index + 1) % items.length);
    });

    // Обработчики событий для точек
    dots.forEach((dot) => {
        dot.addEventListener("click", () => {
            let index = parseInt(dot.dataset.index);
            showItem(index);
        });
    });
}
