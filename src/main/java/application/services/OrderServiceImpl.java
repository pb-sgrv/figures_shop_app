package application.services;

import application.domain.*;
import application.dto.OrderDTO;
import application.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final CartItemRepository cartItemRepository;
    private final UserAccountRepository userAccountRepository;
    private final ProductRepository productRepository;

    @Transactional
    public void placeOrder(String login) {
        UserAccount user = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Cart cart = cartService.getCartByUser(login);
        List<CartItem> cartItems = cartItemRepository.findByCart(cart);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Корзина пуста");
        }

        OrderEntity order = new OrderEntity();
        order.setUserAccount(user);
        order.setCreatedAt(LocalDateTime.now());

        int totalPrice = 0;
        order = orderRepository.save(order);

        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (item.getQuantity() <= 0 || item.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException("Invalid quantity or insufficient stock");
            }
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(item.getProduct());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPriceAtPurchase(item.getProduct().getPrice());
            totalPrice += item.getQuantity() * item.getProduct().getPrice();
            orderItemRepository.save(orderItem);
        }

        order.setTotalPrice(totalPrice);
        orderRepository.save(order);
        cartService.clearCart(cart);
    }

    public List<OrderDTO> getOrdersByUser(String login) {
        UserAccount user = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        List<OrderEntity> orders = orderRepository.findByUserAccount(user);
        return orders.stream().map(OrderDTO::new).toList();
    }
}

