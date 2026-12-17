package application.repositories;

import application.domain.OrderEntity;
import application.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Integer> {
    List<OrderEntity> findByUserAccount(UserAccount userAccount);
}

