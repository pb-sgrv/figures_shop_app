package application.security;

import application.exceptionHandler.CustomAuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsService userDetailsService;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors().disable()
                .csrf().disable()
                .authorizeRequests()
                .antMatchers("/cart/**", "/orders/**").authenticated()
                .antMatchers("/", "/client/***").hasRole("USER")
                .antMatchers("/forAll/**").permitAll()
                .antMatchers(
                        HttpMethod.POST,
                        "/users/regUser",
                        "/cart/add",
                        "/orders/place"
                ).permitAll()
                .antMatchers(
                        HttpMethod.GET,
                        "/cart/items",
                        "/cart/getCartQuantity",
                        "/cities/getCities",
                        "/products/getProdByName/**",
                        "/products/getProds/**",
                        "/products//view/**",
                        "/products/images/**",
                        "/orders/getOrders/**"
                ).permitAll()
                .antMatchers(
                        HttpMethod.DELETE,
                        "/cart/clear",
                        "/cart/removeItem/**"
                ).permitAll()
                .antMatchers("/admin/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.POST, "/recommendation/export-user-vectors").hasRole("ADMIN")
                .antMatchers(HttpMethod.POST, "/users/regAdmin").hasRole("ADMIN")
                .antMatchers(HttpMethod.POST, "/products/addProduct").hasRole("ADMIN")
                .antMatchers(HttpMethod.POST, "/products/editProduct").hasRole("ADMIN")
                .anyRequest().authenticated().and()
                .formLogin().loginPage("/login.html")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler())
                .permitAll().and()
                .logout()
                .logoutUrl("/logout")
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout","GET"))
                .clearAuthentication(true)
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessUrl("/client/login.html");
    }

    @Bean
    public PasswordEncoder encoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }
}
