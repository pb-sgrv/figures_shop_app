package application.mappers;

import application.domain.UserAccount;
import application.dto.UserAccountDTO;


public class UserMapper {
    public static UserAccount map(UserAccountDTO userAccountDTO) {

        return new UserAccount(
                userAccountDTO.getLogin(),
                userAccountDTO.getPassword(),
                userAccountDTO.getFirstName(),
                userAccountDTO.getLastName(),
                userAccountDTO.getPatronym(),
                userAccountDTO.getDateOfBirth()
        );
    }
}
