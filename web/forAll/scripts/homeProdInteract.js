const productImages = document.querySelectorAll('.productImage');
productImages.forEach(image => {
    image.addEventListener('click', function() {
        const productId = image.getAttribute('data-product-id');
        localStorage.setItem("selectedProduct", productId);
        window.location.href = "currentProd.html";
    });
});