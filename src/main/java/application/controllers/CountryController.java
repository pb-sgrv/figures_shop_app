package application.controllers;

import application.dto.CountryDTO;
import application.services.CountryService;
import application.services.CountryServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/countries")
@RequiredArgsConstructor
public class CountryController {

    private final CountryService countryService;

    // Добавление страны
    @PostMapping("/addCountry")
    public void addCountry(@RequestBody CountryDTO countryDTO) {
        countryService.addCountry(countryDTO.getCountryName());
    }
}
