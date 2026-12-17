const prodName = localStorage.getItem("selectedProduct");
let endpoint = '/products/getProdByName/';


fetch(endpoint + prodName)
.then(response => response.json())
.then(data => {
  let prod_name = document.getElementById('productName');
  let price = document.getElementById('price');
  let description = document.getElementById('description')
  let stock = document.getElementById('stock')
  let oldName = document.getElementById('oldProductName')


  prod_name.value = data["prodName"];
  price.value = data["price"];
  description.value = data["description"];
  stock.value = data["stock"];
  oldName.value = data["prodName"];

})
.catch(error => {
        console.error('There was a problem with the fetch operation:', error);
});
