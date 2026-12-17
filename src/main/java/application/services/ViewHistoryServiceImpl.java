package application.services;

import application.domain.Product;
import application.domain.UserAccount;
import application.domain.ViewHistory;
import application.dto.UserViewsDTO;
import application.repositories.ProductRepository;
import application.repositories.UserAccountRepository;
import application.repositories.ViewHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ViewHistoryServiceImpl implements ViewHistoryService{

    private final ViewHistoryRepository viewHistoryRepository;
    private final UserAccountRepository userAccountRepository;
    private final ProductRepository productRepository;

    @Value("${app.data-directory}")
    private String dataDirectory;

    @Override
    public void saveView(UserDetails userDetails, String prodName) {
        UserAccount user = userAccountRepository.findByLogin(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        Product product = productRepository.findByProdName(prodName)
                .orElseThrow(() -> new EntityNotFoundException("Товар не найден"));


        Optional<ViewHistory> existing = viewHistoryRepository.findByUserAndProduct(user, product);

        if (existing.isEmpty()) {
            ViewHistory viewHistory = new ViewHistory();
            viewHistory.setUser(user);
            viewHistory.setProduct(product);
            viewHistoryRepository.save(viewHistory);
        }
    }

    @Override
    public List<UserViewsDTO> getAllUserViewsVectors() {
        // Получаем все товары и создаем маппинг prodId -> индекс
        List<Product> allProducts = productRepository.findAllByOrderByProdIdAsc();
        Map<Integer, Integer> productIdToIndex = new HashMap<>();
        for (int i = 0; i < allProducts.size(); i++) {
            productIdToIndex.put(allProducts.get(i).getProdId(), i);
        }
        int productCount = allProducts.size();

        // Получаем все истории просмотров
        List<ViewHistory> allViews = viewHistoryRepository.findAll();

        // Группируем по userId
        Map<Integer, List<ViewHistory>> viewsByUser = allViews.stream()
                .collect(Collectors.groupingBy(vh -> vh.getUser().getUserId()));

        List<UserViewsDTO> result = new ArrayList<>();

        for (Map.Entry<Integer, List<ViewHistory>> entry : viewsByUser.entrySet()) {
            int userId = entry.getKey();
            List<ViewHistory> userViews = entry.getValue();

            // Создаем вектор длины productCount, заполненный 0
            int[] productViews = new int[productCount];

            // Помечаем просмотренные товары 1
            for (ViewHistory vh : userViews) {
                Integer productIndex = productIdToIndex.get(vh.getProduct().getProdId());
                if (productIndex != null) {
                    productViews[productIndex] = 1;
                }
            }

            result.add(new UserViewsDTO(userId, productViews));
        }
        saveUserViewsToFile(result);
        return result;
    }

    @Override
    public UserViewsDTO getCurrentUserVector(UserDetails userDetails) {
        List<Product> allProducts = productRepository.findAllByOrderByProdIdAsc();
        Map<Integer, Integer> productIdToIndex = new HashMap<>();
        for (int i = 0; i < allProducts.size(); i++) {
            productIdToIndex.put(allProducts.get(i).getProdId(), i);
        }
        int productCount = allProducts.size();

        // Получаем текущего пользователя
        UserAccount user = userAccountRepository.findByLogin(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        // Получаем его просмотры
        List<ViewHistory> userViews = viewHistoryRepository.findByUser(user);

        int[] productViews = new int[productCount];
        for (ViewHistory vh : userViews) {
            Integer productIndex = productIdToIndex.get(vh.getProduct().getProdId());
            if (productIndex != null) {
                productViews[productIndex] = 1;
            }
        }
        return new UserViewsDTO(user.getUserId(), productViews);
    }


    @Override
    public List<Product> getRecommendedNewProducts(UserDetails userDetails, int[] clusterVector) {
        List<Product> allProducts = productRepository.findAllByOrderByProdIdAsc();
        int productCount = allProducts.size();

        if (clusterVector.length != productCount) {
            throw new IllegalArgumentException("Размер вектора рекомендаций не совпадает с количеством товаров");
        }

        // Получаем вектор просмотров текущего пользователя
        UserViewsDTO currentUserVector = getCurrentUserVector(userDetails);
        int[] userVector = currentUserVector.getProductViews();

        List<Product> recommendedProducts = new ArrayList<>();

        for (int i = 0; i < productCount; i++) {
            // Добавляем товар, если он есть в рекомендациях и пользователь его не смотрел
            if (clusterVector[i] == 1 && userVector[i] == 0) {
                recommendedProducts.add(allProducts.get(i));
            }
        }
        return recommendedProducts;
    }

    private void saveUserViewsToFile(List<UserViewsDTO> userViewsList) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        Path outputPath = Path.of(dataDirectory).resolve("user_views.json").toAbsolutePath();
        try {
            Files.createDirectories(outputPath.getParent());
            mapper.writeValue(outputPath.toFile(), userViewsList);
        } catch (IOException e) {
            throw new IllegalStateException("Could not export user view vectors", e);
        }
    }
}
