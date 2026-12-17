async function updateProduct() {
    const oldName = document.getElementById("oldProductName").value
    const name = document.getElementById("productName").value;
    const price = parseInt(document.getElementById("price").value);
    const description = document.getElementById("description").value;
    const stock = document.getElementById("stock").value;

    const productDTO = {
        oldName: oldName,
        prodName: name,
        price: price,
        description: description,
        stock: stock
    };

    try {
        const response = await fetch("/products/editProduct", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(productDTO)
        });

        const result = await response.json();

        if (result.code !== 200) {
            alert("Ошибка при изменении товара!");
        } else {
            alert("Товар успешно изменен!");
            document.getElementById("editProductForm").reset();
            window.location.href = "selectProdToEdit.html";

        }
    } catch (error) {
        console.error("Ошибка:", error);
        alert("Ошибка при отправке данных");
    }
}
