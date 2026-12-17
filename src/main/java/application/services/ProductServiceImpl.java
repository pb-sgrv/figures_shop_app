package application.services;

import application.domain.Category;
import application.domain.Manufacturer;
import application.domain.Product;
import application.dto.ProductPreviewDTO;
import application.exceptionHandler.MyResponse;
import application.repositories.CategoryRepository;
import application.repositories.CountryRepository;
import application.repositories.ManufacturerRepository;
import application.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    public final ProductRepository productRepository;
    public final CategoryRepository categoryRepository;
    public final ManufacturerRepository manufacturerRepository;
    public final CountryRepository countryRepository;

    @Value("${spring.assets.path}")
    private org.springframework.core.io.Resource assetsRoot;

    private Path productImagesPath() {
        try {
            return assetsRoot.getFile().toPath().resolve("forAll/img/img_for_figures");
        } catch (IOException e) {
            throw new IllegalStateException("Assets must be a local directory", e);
        }
    }
    @Override
    @Transactional
    public MyResponse addProduct(String name, String manufacturerName
            , List<String> categoryNames, int price, String description, int stock) {

        String basePath = productImagesPath().toString();
        String newFolderName = name.replace(" ", "_");

        Path fullPath = Paths.get(basePath, newFolderName);

        try {
            Files.createDirectory(fullPath);
            System.out.println("Папка создана: " + fullPath.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Ошибка при создании папки: " + e.getMessage());
        }

        Manufacturer manufacturer = manufacturerRepository
                .findByManName(manufacturerName).orElseGet(() -> {
                    Manufacturer newManufacturer = new Manufacturer();
                    newManufacturer.setManName(manufacturerName);
                    newManufacturer.setCountry(countryRepository.findByCountryName("США")
                            .orElseThrow(NoSuchElementException::new));
                    manufacturerRepository.save(newManufacturer);
                    return newManufacturer;
                });
        List<Category> categories = new ArrayList<>();
        for (String categoryName : categoryNames) {
            Category category = categoryRepository
                    .findByCatName(categoryName)
                    .orElseGet(() -> {
                        Category newCategory = new Category();
                        newCategory.setCatName(categoryName);
                        categoryRepository.save(newCategory);
                        return newCategory;
                    });
            categories.add(category);
        }

        Product product = new Product();
        product.setProdName(name);
        product.setPrice(price);
        product.setDescription(description);
        product.setStock(stock);
        product.setManufacturer(manufacturer);
        manufacturer.getProducts().add(product);
        for (Category category : categories) {
            product.getCategories().add(category);
            category.getProducts().add(product);
        }
        try {
            productRepository.save(product);
        } catch(RuntimeException e) {
            throw new RuntimeException("Something went wrong");
        }
        return new MyResponse("Ok!", 200);
    }

    @Override
    public List<ProductPreviewDTO> getProds(String catName) {
        List<String> names;
        if (catName.equals("none")) {
            names = productRepository.findAll().stream().map(Product::getProdName).toList();
        } else {
            Category category = categoryRepository
                    .findByCatName(catName)
                    .orElseThrow(EntityNotFoundException::new);
            names = category.getProducts().stream().map(Product::getProdName).toList();
        }
        List<ProductPreviewDTO> previews = new ArrayList<>();
        Path baseImagePath = productImagesPath();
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

    @Override
    public Product getProdByName(String prodName) {
        return productRepository.findByProdName(prodName).orElseThrow(()->new RuntimeException("Product not found"));
    }

    @Override
    public List<String> getImages(String folderName) {
        List<String> photosBase64 = new ArrayList<>();
        Path picturesPath = productImagesPath();
        try (Stream<Path> paths = Files.list(picturesPath.resolve(folderName))) {
            paths.filter(Files::isRegularFile).sorted(Comparator.comparing(Path::getFileName)).forEach(path -> {
                try {
                    byte[] fileContent = Files.readAllBytes(path);
                    String base64Encoded = Base64Utils.encodeToString(fileContent);
                    String mimeType = getMimeType(path, fileContent);
                    photosBase64.add("data:" + mimeType + ";base64," + base64Encoded);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return photosBase64;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    @Override
    public MyResponse editProduct(String oldName, String name, int price, String description, int stock) {
        String basePath = productImagesPath().toString();

        Product product = productRepository.findByProdName(oldName)
                .orElseThrow(EntityNotFoundException::new);

        if (!oldName.equals(name)) {
            String oldFolderName = oldName.replace(" ", "_");
            String newFolderName = name.replace(" ", "_");
            Path fullOldPath = Paths.get(basePath, oldFolderName);
            Path fullNewPath = Paths.get(basePath, newFolderName);
            try {
                Files.move(fullOldPath, fullNewPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                System.out.println("Ошибка при передачи данных: " + e.getMessage());
            }
            product.setProdName(name);
        }
        product.setPrice(price);
        product.setDescription(description);
        product.setStock(stock);
        try {
            productRepository.save(product);
        } catch(RuntimeException e) {
            throw new RuntimeException("Something went wrong");
        }
        return new MyResponse("Ok!", 200);
    }
}
