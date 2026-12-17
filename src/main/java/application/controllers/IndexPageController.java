package application.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
public class IndexPageController {

    // Перенаправление на главную страницу
    @GetMapping("/")
    void handleFoo(HttpServletResponse response) throws IOException {
        response.sendRedirect("/client/home.html");
    }
}
