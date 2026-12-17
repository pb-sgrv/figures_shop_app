package application.services;

import application.domain.Country;
import application.domain.Manufacturer;
import application.exceptionHandler.MyResponse;
import application.repositories.CountryRepository;
import application.repositories.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ManufacturerServiceImpl implements ManufacturerService {
    public final ManufacturerRepository manufacturerRepository;
    public final CountryRepository countryRepository;
    @Override
    public MyResponse addManufacturer(String manName, String countryName) {
        Optional<Manufacturer> manufacturerOptional = manufacturerRepository.findByManName(manName);
        if(manufacturerOptional.isPresent()) {
            throw new RuntimeException("Manufacturer already exists");
        }
        Country country = countryRepository
                .findByCountryName(countryName)
                .orElseThrow(() -> new RuntimeException("Country not found"));
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setManName(manName);
        manufacturer.setCountry(country);
        manufacturerRepository.save(manufacturer);
        return new MyResponse("Ok!", 200);
    }
}
