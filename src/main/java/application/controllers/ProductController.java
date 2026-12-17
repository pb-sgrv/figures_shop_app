package application.controllers;

import application.domain.Product;
import application.dto.ProductDTO;
import application.dto.ProductPreviewDTO;
import application.exceptionHandler.MyResponse;
import application.services.ProductService;
import application.services.ViewHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ViewHistoryService viewHistoryService;

    // Добавление товара
    @PostMapping("/addProduct")
    public MyResponse addProduct(@RequestBody ProductDTO productDTO) {
        return productService.addProduct(
                productDTO.getProdName(),
                productDTO.getManName(),
                productDTO.getCatNames(),
                productDTO.getPrice(),
                productDTO.getDescription(),
                productDTO.getStock());
    }

    // Редактирование товара
    @PostMapping("/editProduct")
    public MyResponse editProduct(@RequestBody ProductDTO productDTO) {
        return productService.editProduct(
                productDTO.getOldName(),
                productDTO.getProdName(),
                productDTO.getPrice(),
                productDTO.getDescription(),
                productDTO.getStock());
    }

    // Получение товара по названию
    @GetMapping("/getProdByName/{prodName}")
    public ProductDTO getProductByName(@PathVariable String prodName) {
        ProductDTO currentProd = new ProductDTO();
        Product prodByName = productService.getProdByName(prodName);
        currentProd.setProdName(prodByName.getProdName());
        currentProd.setPrice(prodByName.getPrice());
        currentProd.setManName(prodByName.getManufacturer().getManName());
        currentProd.setDescription(prodByName.getDescription());
        currentProd.setStock(prodByName.getStock());
        return currentProd;
    }

    // Получение фотографий товара
    @GetMapping("/images/{folderName}")
    public List<String> getImages(@PathVariable String folderName) throws IOException {
        return productService.getImages(folderName);
    }

    // Получение товаров определенной категории
    @GetMapping("/getProds/{categoryName}")
    public List<ProductPreviewDTO> getProdsOfCategory(@PathVariable String categoryName) {
        return productService.getProds(categoryName);
    }

    // Фиксация просмотра товара пользователем
    @PostMapping("/view")
    public ResponseEntity<String> recordView(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String prodName) {
        viewHistoryService.saveView(userDetails, prodName);
        viewHistoryService.getCurrentUserVector(userDetails);
        return ResponseEntity.ok("Просмотр зафиксирован");
    }

}
