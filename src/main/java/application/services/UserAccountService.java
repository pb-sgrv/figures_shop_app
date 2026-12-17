package application.services;

import application.dto.UserAccountDTO;
import application.exceptionHandler.MyResponse;

public interface UserAccountService {
    MyResponse regUser(UserAccountDTO userAccountDTO);
    UserAccountDTO getUserByLogin(String login);
}

