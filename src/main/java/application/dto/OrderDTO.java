package application.dto;

import application.domain.OrderEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class OrderDTO {

    private int orderId;

    private LocalDateTime createdAt;

    private int totalPrice;

    public OrderDTO(OrderEntity orderEntity) {
        this.orderId = orderEntity.getOrderId();
        this.createdAt = orderEntity.getCreatedAt();
        this.totalPrice = orderEntity.getTotalPrice();
    }
}
