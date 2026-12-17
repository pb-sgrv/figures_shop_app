let currentProducts = [];
async function fetchProducts() {
    const category = localStorage.getItem("selectedCategory");
    if (!category) {
        alert("Категория не выбрана!");
        return;
    }

    document.getElementById("categoryName").textContent = category; // Отображаем название категории
    let internalCategory = category; // Используем копию

    // Приводим к внутреннему имени (если нужно)
    if (internalCategory === "Фигурки 1/6") {
        internalCategory = "Фигурки 1к6";
    } else if (internalCategory === "Фигурки 1/12") {
        internalCategory = "Фигурки 1к12";
    }

    // Кодируем для URL
    const encoded = encodeURIComponent(internalCategory);
    try {
        const response = await fetch(`/products/getProds/${encoded}`);
        if (!response.ok) {
            throw new Error(`Ошибка: ${response.statusText}`);
        }
        const products = await response.json();
        currentProducts = products;
        displayProducts(currentProducts);
    } catch (error) {
        console.error("Ошибка загрузки товаров:", error);
        alert("Не удалось загрузить товары.");
    }
}

function displayProducts(products) {
    const productList = document.getElementById("productList");
    productList.innerHTML = "";

    if (!products || products.length === 0) {
        productList.innerHTML = "<p>Товаров нет.</p>";
        return;
    }

    products.forEach(product => {
        const itemDiv = document.createElement("div");
        itemDiv.className = "product-item";

        const img = document.createElement("img");
        img.src = product.imageBase64;
        img.alt = product.name;
        console.log(product);

        const title = document.createElement("p");
        title.textContent = product.name;
        title.style.textAlign = "center";

        itemDiv.appendChild(img);
        itemDiv.appendChild(title);

        itemDiv.addEventListener("click", () => {
            localStorage.setItem("selectedProduct", product.name);
            window.location.href = "currentProd.html";
        });

        productList.appendChild(itemDiv);
    });
}



document.addEventListener("DOMContentLoaded", () => {
    fetchProducts();

    const sortSelect = document.getElementById("sortSelect");
    sortSelect.addEventListener("change", () => {
        const value = sortSelect.value;
        let sorted = [...currentProducts];
        if (value === "az") {
            sorted.sort((a, b) => a.name.localeCompare(b.name));
        } else if (value === "za") {
            sorted.sort((a, b) => b.name.localeCompare(a.name));
        }
        displayProducts(sorted);
    });
});