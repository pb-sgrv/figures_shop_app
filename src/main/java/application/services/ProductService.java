package application.services;

import application.domain.Product;
import application.dto.ProductPreviewDTO;
import application.exceptionHandler.MyResponse;

import java.util.List;

public interface ProductService {
    MyResponse addProduct(String name, String manufacturerName
            , List<String> categoryNames, int price, String description, int stock);
    List<ProductPreviewDTO> getProds(String catName);
    Product getProdByName(String prodName);
    List<String> getImages(String folderName);
    MyResponse editProduct(String oldName, String name, int price, String description, int stock);
}
