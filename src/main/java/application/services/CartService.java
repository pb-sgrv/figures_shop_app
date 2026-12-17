package application.services;

import application.domain.Cart;
import application.dto.CartItemDTO;

import java.util.List;

public interface CartService {

    Cart getCartByUser(String login);

    void addProductToCart(String login, String prodName, int quantity);

    List<CartItemDTO> getCartItemsDTO(String login);

    void clearCart(Cart cart);

    void deleteItemFromCart(String login, String prodName);
}
