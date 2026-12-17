package application.configuration;

import application.domain.Role;
import application.domain.UserAccount;
import application.repositories.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
@RequiredArgsConstructor
public class InitialAdminConfig {

    private static final Logger log = LoggerFactory.getLogger(InitialAdminConfig.class);

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner createInitialAdmin(
            @Value("${INITIAL_ADMIN_LOGIN:}") String login,
            @Value("${INITIAL_ADMIN_PASSWORD:}") String password
    ) {
        return args -> {
            if (!StringUtils.hasText(login) || !StringUtils.hasText(password)) {
                return;
            }
            if (userAccountRepository.existsByRole(Role.ROLE_ADMIN)) {
                return;
            }
            if (userAccountRepository.findByLogin(login).isPresent()) {
                log.warn("Initial administrator was not created because login '{}' is already in use", login);
                return;
            }

            UserAccount admin = new UserAccount();
            admin.setLogin(login);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setFirstName("Administrator");
            admin.setRole(Role.ROLE_ADMIN);
            userAccountRepository.save(admin);
            log.info("Initial administrator account was created");
        };
    }
}
