package application.controllers;

import application.dto.OrderDTO;
import application.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    // Оформление заказа
    @PostMapping("/place")
    public ResponseEntity<String> placeOrder(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String login = userDetails.getUsername();
            orderService.placeOrder(login);
            return ResponseEntity.ok("Заказ успешно оформлен");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Получение списка всех заказов пользователя
    @GetMapping("/getOrders")
    public ResponseEntity<List<OrderDTO>> getOrders(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String login = userDetails.getUsername();
            List<OrderDTO> orders = orderService.getOrdersByUser(login);
            return ResponseEntity.ok(orders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
