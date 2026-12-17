const prodName = localStorage.getItem("selectedProduct");
let endpoint = '/products/getProdByName/';


fetch(endpoint + prodName)
.then(response => response.json())
.then(data => {
  let prod_name = document.getElementById('prod_name');
  let price = document.getElementById('price');
  let manufacturer = document.getElementById('manufacturer');
  let description = document.getElementById('description')
  let stock = document.getElementById('stock')


  prod_name.innerHTML = data["prodName"];
  const formatted = new Intl.NumberFormat('ru-RU').format(data["price"]);
  price.innerHTML = formatted  + " ₽";
  manufacturer.innerHTML = data["manName"];
  description.innerHTML = data["description"];
  if(data["stock"] === 0) {
    stock.innerHTML = "Нет в наличии";
  } else {
    stock.innerHTML = data["stock"] + " шт.";
  }


  // Фиксация просмотра
  fetch("/products/view", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded"
    },
    body: new URLSearchParams({
      prodName: prodName // используем уже полученное значение
    })
  })
  .then(response => {
    if (!response.ok) {
      throw new Error("Не удалось зафиксировать просмотр");
    }
    return response.text();
  })
  .then(msg => {
    console.log("Просмотр зафиксирован:", msg);
  })
  .catch(error => {
    console.error("Ошибка при фиксации просмотра:", error);
  });

})
.catch(error => {
        console.error('There was a problem with the fetch operation:', error);
});

