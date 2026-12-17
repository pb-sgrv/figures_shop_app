package application.services;

import application.domain.City;
import application.domain.Country;
import application.repositories.CityRepository;
import application.repositories.CountryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    public final CityRepository cityRepository;
    public final CountryRepository countryRepository;

    @Override
    public String getAllCitiesJSON() {
        List<String> listOfCities = cityRepository.findAll().stream().map(City::getCityName).toList();
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonArray;
        try {
            jsonArray = objectMapper.writeValueAsString(listOfCities);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return jsonArray;
    }

    @Override
    public void addCity(String cityName, String countryName) {
        City newCity = new City(cityName);
        Country countryToLink = countryRepository.findByCountryName(countryName)
                .orElseThrow(()->new RuntimeException("Country not found"));
        newCity.setCountry(countryToLink);
        cityRepository.save(newCity);

    }
}
