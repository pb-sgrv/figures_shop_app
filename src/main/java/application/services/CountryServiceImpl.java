package application.services;

import application.domain.Country;
import application.repositories.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;

    @Override
    public void addCountry(String countryName) {
        countryRepository.save(new Country(countryName));
    }
}
