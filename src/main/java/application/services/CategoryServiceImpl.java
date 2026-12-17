package application.services;

import application.domain.Category;
import application.exceptionHandler.MyResponse;
import application.repositories.CategoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    public final CategoryRepository categoryRepository;
    @Override
    public MyResponse addCategory(String catName) {
        Optional<Category> category = categoryRepository.findByCatName(catName);
        if(category.isPresent()) {
            throw new RuntimeException("Category already exists");
        }
        Category newCategory = new Category();
        newCategory.setCatName(catName);
        try{
            categoryRepository.save(newCategory);
        } catch (RuntimeException e){
            throw new RuntimeException("Something went wrong");
        }
        return new MyResponse("Ok!", 200);
    }

    @Override
    public String getAllCategoriesJSON() {
        List<String> listOfCategories = new java.util.ArrayList<>(categoryRepository.findAll().stream().map(Category::getCatName).toList());
        listOfCategories.replaceAll(name -> name.equals("Фигурки 1к6") ? "Фигурки 1/6" : name);
        listOfCategories.replaceAll(name -> name.equals("Фигурки 1к12") ? "Фигурки 1/12" : name);
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonArray;
        try {
            jsonArray = objectMapper.writeValueAsString(listOfCategories);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return jsonArray;
    }
}
