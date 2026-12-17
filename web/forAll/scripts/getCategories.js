const endpoint2 = '/categories/getAllCategories';

async function fetchCategories() {
    try {
        const response = await fetch(endpoint2);

        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const categories = await response.json();
        const listElement = document.getElementById('categories-list');

        for (let key in categories) {
              const listItem = document.createElement('li');
              const link = document.createElement('a');
              link.href = '#';
              link.textContent = categories[key];
              // Добавляем обработчик клика для сохранения категории в localStorage
              link.addEventListener('click', function () {
                  localStorage.setItem('selectedCategory', categories[key]);
                  window.location.href = 'prodsOfCategory.html'; // Переход на страницу с товарами
              });
              // Добавляем ссылку в элемент списка
              listItem.appendChild(link);
              listElement.appendChild(listItem);
        }

    } catch (error) {
        console.error('Failed to fetch categories:', error);
    }
}

// Вызов функции для загрузки категорий
fetchCategories();
