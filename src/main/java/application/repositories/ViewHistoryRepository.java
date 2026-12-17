package application.repositories;

import application.domain.Product;
import application.domain.UserAccount;
import application.domain.ViewHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface ViewHistoryRepository extends JpaRepository<ViewHistory, Long> {
    Optional<ViewHistory> findByUserAndProduct(UserAccount user, Product product);
    List<ViewHistory> findByUser(UserAccount user);
}

