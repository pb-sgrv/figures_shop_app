package application.services;

public interface CityService {
    String getAllCitiesJSON();
    void addCity(String cityName, String countryName);
}
