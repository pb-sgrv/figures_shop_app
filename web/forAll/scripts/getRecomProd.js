document.addEventListener("DOMContentLoaded", () => {
    fetch("/recommendation/send-user-vector", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        }
    })
    .then(async (response) => {
        if (!response.ok) {
            throw new Error("Ошибка при получении рекомендаций");
        }
        return await response.json();
    })
    .then((recommendations) => {
        const container = document.querySelector(".recommended-list");
        container.innerHTML = ""; // убираем "Загрузка..."

        if (recommendations.length === 0) {
            container.textContent = "Рекомендации не найдены.";
            return;
        }
        recommendations.forEach((item) => {
            const card = document.createElement("div");
            card.className = "recommended-item";
            card.style.border = "1px solid #ccc";
            card.style.padding = "10px";
            card.style.margin = "10px";
            card.style.textAlign = "center";
            card.style.borderRadius = "8px";
            card.style.backgroundColor = "#f9f9f9";
            card.style.width = "270px";
            card.style.boxShadow = "0 2px 5px rgba(0, 0, 0, 0.1)";
            card.style.cursor = "pointer";

            const image = document.createElement("img");
            image.src = item.imageBase64 || "";
            image.alt = item.name;
            image.style.width = "100%";


            const title = document.createElement("p");
            title.textContent = item.name;
            title.style.marginTop = "10px";
            title.style.fontWeight = "bold";
            title.style.fontSize = "14px";

            card.appendChild(image);
            card.appendChild(title);

            card.addEventListener("click", () => {
                localStorage.setItem("selectedProduct", item.name);
                window.location.href = "currentProd.html";
            });

            container.appendChild(card);
        });
    })
    .catch((error) => {
        console.error("Ошибка загрузки рекомендаций:", error);
        const container = document.querySelector(".recommended-list");
        container.textContent = "Не удалось загрузить рекомендации.";
    });
});
