package application.dto;

import application.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAccountDTO {

    private String firstName;
    private String lastName;
    private String patronym;
    private String login;
    private String password;
    private LocalDate dateOfBirth;
    private String cityName;
    private Role role;

}
