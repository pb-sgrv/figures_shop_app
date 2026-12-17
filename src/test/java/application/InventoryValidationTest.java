package application;

import application.domain.*;
import application.repositories.*;
import application.services.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class InventoryValidationTest {
    @Test
    void cartRejectsNonPositiveQuantityBeforeAccessingDatabase() {
        var users = mock(UserAccountRepository.class);
        var service = new CartServiceImpl(mock(CartRepository.class),
                mock(CartItemRepository.class), mock(ProductRepository.class), users);
        assertThrows(IllegalArgumentException.class,
                () -> service.addProductToCart("customer", "product", -1));
        assertThrows(IllegalArgumentException.class,
                () -> service.addProductToCart("customer", "product", 0));
        verifyNoInteractions(users);
    }

    @Test
    void repeatedAdditionCannotExceedStock() {
        var users = mock(UserAccountRepository.class);
        var products = mock(ProductRepository.class);
        var carts = mock(CartRepository.class);
        var items = mock(CartItemRepository.class);
        var user = new UserAccount();
        var product = new Product();
        product.setStock(3);
        var cart = new Cart();
        var item = new CartItem();
        item.setQuantity(2);
        when(users.findByLogin("customer")).thenReturn(Optional.of(user));
        when(products.findByProdName("product")).thenReturn(Optional.of(product));
        when(carts.findByUserAccount(user)).thenReturn(Optional.of(cart));
        when(items.findByCartAndProduct(cart, product)).thenReturn(Optional.of(item));
        var service = new CartServiceImpl(carts, items, products, users);
        assertThrows(IllegalArgumentException.class,
                () -> service.addProductToCart("customer", "product", 2));
        verify(items, never()).save(any());
    }

    @Test
    void checkoutRechecksStock() {
        var users = mock(UserAccountRepository.class);
        var products = mock(ProductRepository.class);
        var items = mock(CartItemRepository.class);
        var orders = mock(OrderRepository.class);
        var cartService = mock(CartService.class);
        var user = new UserAccount();
        var cart = new Cart();
        var product = new Product();
        product.setStock(1);
        var item = new CartItem();
        item.setProduct(product);
        item.setQuantity(2);
        when(users.findByLogin("customer")).thenReturn(Optional.of(user));
        when(cartService.getCartByUser("customer")).thenReturn(cart);
        when(items.findByCart(cart)).thenReturn(List.of(item));
        when(orders.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new OrderServiceImpl(orders, mock(OrderItemRepository.class),
                cartService, items, users, products);
        assertThrows(IllegalArgumentException.class, () -> service.placeOrder("customer"));
        verify(products, never()).save(any());
        verify(cartService, never()).clearCart(any());
    }
}
