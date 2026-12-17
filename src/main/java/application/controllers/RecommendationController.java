package application.controllers;

import application.domain.Product;
import application.dto.ProductPreviewDTO;
import application.dto.UserViewsDTO;
import application.repositories.ProductRepository;
import application.services.ViewHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

@RestController
@RequestMapping("/recommendation")
@RequiredArgsConstructor
public class RecommendationController {

    private final ViewHistoryService viewHistoryService;
    private final ProductRepository productRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${spring.assets.path}")
    private String assetsPath;

    @Value("${recommendation.service-url}")
    private String recommendationServiceUrl;

    private String getMimeType(Path path, byte[] bytes) {
        if (bytes.length >= 12 && "ftypavif".equals(new String(bytes, 4, 8, java.nio.charset.StandardCharsets.US_ASCII))) {
            return "image/avif";
        }
        String fileName = path.getFileName().toString().toLowerCase();
        if (fileName.endsWith(".jpeg") || fileName.endsWith(".jpg")) {
            return "image/jpeg";
        } else if (fileName.endsWith(".webp")) {
            return "image/webp";
        } else if (fileName.endsWith(".png")) {
            return "image/png";
        }
        return "application/octet-stream";
    }

    private List<ProductPreviewDTO> getRecommendPreview(List<String> names) {
        List<ProductPreviewDTO> previews = new ArrayList<>();
        String resourcePath = assetsPath.startsWith("file:") ? assetsPath.substring("file:".length()) : assetsPath;
        Path baseImagePath = Paths.get(resourcePath, "forAll", "img", "img_for_figures");
        for (String name : names) {
            String folderName = name.replace(" ", "_");
            Path folderPath = baseImagePath.resolve(folderName);

            String imageBase64 = null;

            try (Stream<Path> paths = Files.list(folderPath)) {
                Path firstImage = paths
                        .filter(Files::isRegularFile)
                        .min(Comparator.comparing(Path::getFileName))
                        .orElse(null);

                if (firstImage != null) {
                    byte[] content = Files.readAllBytes(firstImage);
                    String mimeType = getMimeType(firstImage, content);
                    imageBase64 = "data:" + mimeType + ";base64," + Base64Utils.encodeToString(content);
                }
            } catch (IOException e) {
                e.printStackTrace(); // можно логировать, если используешь Logger
            }
            previews.add(new ProductPreviewDTO(name, imageBase64));
        }
        return previews;
    }

    @PostMapping("/send-user-vector")
    public ResponseEntity<?> sendUserVectorToPython(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            UserViewsDTO userViewsDTO = viewHistoryService.getCurrentUserVector(userDetails);
            int[] productViews = userViewsDTO.getProductViews();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("input_vector", productViews);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 3. Отправляем в Python
            ResponseEntity<Map> response = restTemplate.postForEntity(recommendationServiceUrl, requestEntity, Map.class);

            Map<String, Object> body = response.getBody();
            if (body == null || body.get("cluster_vector") == null) {
                return ResponseEntity.ok(Collections.emptyList());
            }

            // 4. Преобразуем вектор в список товаров (не включая уже просмотренные)
            List<Product> allProducts = productRepository.findAllByOrderByProdIdAsc();
            List<Product> recommendedProducts = new ArrayList<>();

            List<Integer> clusterVector = (List<Integer>) body.get("cluster_vector");
            for (int i = 0; i < clusterVector.size() && i < allProducts.size(); i++) {
                if (clusterVector.get(i) == 1 && productViews[i] == 0) {
                    recommendedProducts.add(allProducts.get(i));
                }
            }

            List<String> listOfNames = recommendedProducts.stream()
                    .map(Product::getProdName).toList();
            System.out.println(listOfNames);
            return ResponseEntity.ok(getRecommendPreview(listOfNames));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error communicating with Python service: " + e.getMessage());
        }
    }

    @PostMapping("/export-user-vectors")
    public ResponseEntity<Map<String, Integer>> exportUserVectors() {
        int exportedUsers = viewHistoryService.getAllUserViewsVectors().size();
        return ResponseEntity.ok(Map.of("exportedUsers", exportedUsers));
    }
}

