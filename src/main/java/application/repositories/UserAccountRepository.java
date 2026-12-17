package application.repositories;

import application.domain.Role;
import application.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Integer> {
    Optional<UserAccount> findByLogin(String userLogin);
    boolean existsByRole(Role role);
}
