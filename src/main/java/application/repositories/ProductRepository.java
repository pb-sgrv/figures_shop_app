package application.repositories;

import application.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findAllByOrderByProdIdAsc();
    Optional<Product> findByProdName(String prodName);
    List<Product> findByCategories_CatName(String catName);
}
