package application.services;

import application.exceptionHandler.MyResponse;

public interface ManufacturerService {
    MyResponse addManufacturer(String manName, String countryName);
}
