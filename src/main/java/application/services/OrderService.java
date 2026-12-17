package application.services;

import application.dto.OrderDTO;

import java.util.List;

public interface OrderService {

    void placeOrder(String login);

    List<OrderDTO> getOrdersByUser(String login);
}
