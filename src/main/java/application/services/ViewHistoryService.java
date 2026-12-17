package application.services;

import application.domain.Product;
import application.dto.UserViewsDTO;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface ViewHistoryService {
    void saveView(UserDetails userDetails, String prodName);
    List<UserViewsDTO> getAllUserViewsVectors();
    UserViewsDTO getCurrentUserVector(UserDetails userDetails);
    List<Product> getRecommendedNewProducts(UserDetails userDetails, int[] clusterVector);
}
