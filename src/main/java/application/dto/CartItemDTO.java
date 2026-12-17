package application.dto;

import application.domain.CartItem;
import lombok.Data;

@Data
public class CartItemDTO {

    private String productName;
    private int quantity;
    private int unitPrice;
    private int totalPrice;

    public CartItemDTO(CartItem item) {
        this.productName = item.getProduct().getProdName();
        this.quantity = item.getQuantity();
        this.unitPrice = item.getProduct().getPrice();
        this.totalPrice = unitPrice * quantity;
    }
}
