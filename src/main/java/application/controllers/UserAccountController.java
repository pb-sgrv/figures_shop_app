package application.controllers;

import application.domain.Role;
import application.dto.UserAccountDTO;
import application.exceptionHandler.MyResponse;
import application.services.UserAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserAccountController {

    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;

    // Регистрация пользователя
    @PostMapping("/regUser")
    public MyResponse regClient(@RequestBody UserAccountDTO userAccountDTO) {
        userAccountDTO.setRole(Role.ROLE_USER);
        userAccountDTO.setPassword(passwordEncoder.encode(userAccountDTO.getPassword()));
        return userAccountService.regUser(userAccountDTO);
    }

    @PostMapping("/regAdmin")
    public MyResponse regAdmin(@RequestBody UserAccountDTO userAccountDTO) {
        userAccountDTO.setRole(Role.ROLE_ADMIN);
        userAccountDTO.setPassword(passwordEncoder.encode(userAccountDTO.getPassword()));
        return userAccountService.regUser(userAccountDTO);
    }

    //Получение данных текущего пользователя
    @GetMapping("/getUserName")
    public UserAccountDTO getUser(@AuthenticationPrincipal UserDetails userDetails) {
        return userAccountService.getUserByLogin(userDetails.getUsername());
    }
}
