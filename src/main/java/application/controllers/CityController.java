package application.controllers;

import application.dto.CityDTO;
import application.services.CityService;
import application.services.CityServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cities")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;
    // Добавление города
    @PostMapping("/addCity")
    public void addCity(@RequestBody CityDTO cityDTO) {
        cityService.addCity(cityDTO.getCityName(), cityDTO.getCountryName());
    }

    // Получение всех городов
    @GetMapping("/getCities")
    public String getCities() {
        return cityService.getAllCitiesJSON();
    }

}
