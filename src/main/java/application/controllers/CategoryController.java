package application.controllers;

import application.dto.CategoryDTO;
import application.exceptionHandler.MyResponse;
import application.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // Добавление категории
    @PostMapping("/addCategory")
    public MyResponse addCategory(@RequestBody CategoryDTO categoryDTO) {
        return categoryService.addCategory(categoryDTO.getCatName());
    }

    // Получение списка категорий
    @GetMapping("/getAllCategories")
    public String getAllCategories() {
        return categoryService.getAllCategoriesJSON();
    }

}
