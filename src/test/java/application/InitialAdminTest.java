package application;

import application.configuration.InitialAdminConfig;
import application.controllers.UserAccountController;
import application.domain.Role;
import application.domain.UserAccount;
import application.repositories.CityRepository;
import application.repositories.UserAccountRepository;
import application.security.SecurityConfig;
import application.security.UserDetailServiceImpl;
import application.services.UserAccountServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserAccountController.class, properties = {
        "INITIAL_ADMIN_LOGIN=test-admin", "INITIAL_ADMIN_PASSWORD=test-only-password"
})
@Import({InitialAdminConfig.class, SecurityConfig.class, UserDetailServiceImpl.class, UserAccountServiceImpl.class})
class InitialAdminTest {
    @MockBean UserAccountRepository users;
    @MockBean CityRepository cities;
    @Autowired MockMvc mvc;

    @Test
    void firstAdminCanSignInWithoutCity() throws Exception {
        var account = ArgumentCaptor.forClass(UserAccount.class);
        verify(users).save(account.capture());
        assertEquals(Role.ROLE_ADMIN, account.getValue().getRole());
        when(users.findByLogin("test-admin")).thenReturn(Optional.of(account.getValue()));
        mvc.perform(formLogin().user("test-admin").password("test-only-password"))
                .andExpect(redirectedUrl("/admin/adminHomePage.html"));
        mvc.perform(get("/users/getUserName").with(user("test-admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.login").value("test-admin"));
        mvc.perform(post("/users/regAdmin").with(user("customer")))
                .andExpect(status().isForbidden());
    }
}
