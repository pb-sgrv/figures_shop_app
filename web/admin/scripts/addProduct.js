function addCategory() {
    const categoriesList = document.getElementById("categoriesList");
    const div = document.createElement("div");
    div.classList.add("category-entry");

    div.innerHTML = `
        <input type="text" class="category-input" placeholder="Название категории">
        <button type="button" class="remove-btn" onclick="removeCategory(this)">Убрать</button>
    `;

    categoriesList.appendChild(div);
    updateRemoveButtons();
}

function removeCategory(button) {
    button.parentElement.remove();
    updateRemoveButtons();
}

function updateRemoveButtons() {
    const categories = document.querySelectorAll(".category-entry");
    const removeButtons = document.querySelectorAll(".remove-btn");

    // Удаляем кнопку "Убрать" у первой категории (если есть хотя бы одна)
    if (categories.length === 1) {
        removeButtons.forEach(btn => btn.remove());
    }
}

async function submitProduct() {
    const name = document.getElementById("productName").value;
    const manufacturerName = document.getElementById("manufacturer").value;
    const price = parseInt(document.getElementById("price").value);
    const description = document.getElementById("description").value;
    const stock = document.getElementById("stock").value;

    // Собираем категории
    const categories = Array.from(document.querySelectorAll(".category-input")).map(input => input.value).filter(Boolean);

    const productDTO = {
        prodName: name,
        manName: manufacturerName,
        catNames: categories,
        price: price,
        description: description,
        stock: stock
    };

    try {
        const response = await fetch("/products/addProduct", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(productDTO)
        });

        const result = await response.json();

        if (result.code !== 200) {
            alert("Ошибка при добавлении товара!");
        } else {
            alert("Товар успешно добавлен!");
            document.getElementById("productForm").reset();
            document.getElementById("categoriesList").innerHTML = `
                <div class="category-entry">
                    <input type="text" class="category-input" placeholder="Название категории">
                </div>
            `;
        }
    } catch (error) {
        console.error("Ошибка:", error);
        alert("Ошибка при отправке данных");
    }
}

updateRemoveButtons();
