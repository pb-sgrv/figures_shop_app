package application.services;

import application.domain.City;
import application.domain.UserAccount;
import application.domain.Role;
import application.dto.UserAccountDTO;
import application.exceptionHandler.MyResponse;
import application.mappers.UserMapper;
import application.repositories.CityRepository;
import application.repositories.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {

    private final CityRepository cityRepository;
    private final UserAccountRepository userAccountRepository;

    @Override
    public MyResponse regUser(UserAccountDTO userAccountDTO) {
        UserAccount currentUserAccount = UserMapper.map(userAccountDTO);
        if (userAccountDTO.getRole() != Role.ROLE_ADMIN) {
            City currentCity = cityRepository.findByCityName(userAccountDTO.getCityName())
                    .orElseThrow(() -> new RuntimeException("City not found"));
            currentUserAccount.setCity(currentCity);
        }
        currentUserAccount.setRole(Role.valueOf(userAccountDTO.getRole().name()));
        try{
            userAccountRepository.save(currentUserAccount);
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityViolationException("Почта занята!");
        }
        return new MyResponse("Ok!", 200);
    }

    @Override
    public UserAccountDTO getUserByLogin(String login) {
        UserAccount userAccount = userAccountRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Login not found"));
        UserAccountDTO userAccountDTO = new UserAccountDTO();
        userAccountDTO.setLogin(userAccount.getLogin());
        userAccountDTO.setFirstName(userAccount.getFirstName());
        userAccountDTO.setLastName(userAccount.getLastName());
        userAccountDTO.setPatronym(userAccount.getPatronym());
        userAccountDTO.setDateOfBirth(userAccount.getDateOfBirth());
        if (userAccount.getCity() != null) {
            userAccountDTO.setCityName(userAccount.getCity().getCityName());
        }
        return userAccountDTO;
    }
}
