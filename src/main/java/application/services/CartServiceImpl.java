package application.services;

import application.domain.*;
import application.dto.CartItemDTO;
import application.repositories.CartItemRepository;
import application.repositories.CartRepository;
import application.repositories.ProductRepository;
import application.repositories.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserAccountRepository userAccountRepository;

    public Cart getCartByUser(String login) {
        UserAccount user = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        return cartRepository.findByUserAccount(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserAccount(user);
                    return cartRepository.save(newCart);
                });
    }

    @Transactional
    public void addProductToCart(String login, String prodName, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        UserAccount user = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Product product = productRepository.findByProdName(prodName)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        if (product.getStock() < quantity) {
            throw new RuntimeException("Недостаточно товара на складе");
        }

        Cart cart = getCartByUser(login);

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElse(null);

        int existingQuantity = cartItem == null ? 0 : cartItem.getQuantity();
        if ((long) existingQuantity + quantity > product.getStock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
        }

        cartItemRepository.save(cartItem);
    }

    public List<CartItemDTO> getCartItemsDTO(String login) {
        Cart cart = getCartByUser(login);
        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
        return cartItems.stream()
                .map(CartItemDTO::new)
                .toList();
    }


    public void clearCart(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCart(cart);
        cartItemRepository.deleteAll(items);
    }

    @Override
    @Transactional
    public void deleteItemFromCart(String login, String prodName) {
        UserAccount user = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Product product = productRepository.findByProdName(prodName)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        Cart cart = getCartByUser(login);

        cartItemRepository.findByCartAndProduct(cart, product).ifPresent(cartItemRepository::delete);

    }

}

