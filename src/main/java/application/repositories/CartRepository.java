package application.repositories;

import application.domain.Cart;
import application.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    Optional<Cart> findByUserAccount(UserAccount userAccount);
}
