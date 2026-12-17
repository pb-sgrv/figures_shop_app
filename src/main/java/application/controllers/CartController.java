package application.controllers;

import application.domain.Cart;
import application.dto.CartItemDTO;
import application.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;


    // Добавление товара в корзину
    @PostMapping("/add")
    public ResponseEntity<String> addProductToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String prodName,
            @RequestParam int quantity) {
        try {
            cartService.addProductToCart(userDetails.getUsername(), prodName, quantity);
            return ResponseEntity.ok("Товар добавлен в корзину");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    // Получение всех позиций в корзине
    @GetMapping("/items")
    public ResponseEntity<List<CartItemDTO>> getCartItems(@AuthenticationPrincipal UserDetails userDetails) {
        List<CartItemDTO> cartItemDTOS = cartService.getCartItemsDTO(userDetails.getUsername());
        if (cartItemDTOS != null && !cartItemDTOS.isEmpty()) {
            return ResponseEntity.ok(cartItemDTOS);
        } else {
            return ResponseEntity.status(404).body(null);
        }
    }

    // Очистка корзины
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Cart cart = cartService.getCartByUser(userDetails.getUsername());
            cartService.clearCart(cart);
            return ResponseEntity.ok("Корзина очищена");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    // Удаление позиции из корзины
    @DeleteMapping("/removeItem/{productName}")
    public ResponseEntity<String> removeItem(@PathVariable String productName,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        try {
            cartService.deleteItemFromCart(userDetails.getUsername(), productName);
            return ResponseEntity.ok("Товар \"" + productName + "\" удалён из корзины.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ошибка: " + e.getMessage());
        }
    }

    // Получение количества товаров в корзине
    @GetMapping("/getCartQuantity")
    public ResponseEntity<Integer> getCartQuantity(@AuthenticationPrincipal UserDetails userDetails) {
        int quantity = cartService.getCartItemsDTO(userDetails.getUsername()).size();
        return ResponseEntity.ok(quantity);
    }
}
