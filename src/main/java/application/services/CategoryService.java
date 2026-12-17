package application.services;

import application.exceptionHandler.MyResponse;

public interface CategoryService {
    MyResponse addCategory(String catName);
    String getAllCategoriesJSON();
}
