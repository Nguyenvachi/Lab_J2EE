package fit.hutech.spring.Nhom3_NguyenChiThanh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import fit.hutech.spring.Nhom3_NguyenChiThanh.services.CustomOAuth2UserService;
import fit.hutech.spring.Nhom3_NguyenChiThanh.services.UserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userService);
        auth.setPasswordEncoder(passwordEncoder);
        return auth;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider,
            CustomOAuth2UserService customOAuth2UserService,
            UserService userService) throws Exception {

        http
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/css/**", "/js/**", "/images/**", "/webjars/**",
                        "/", "/login", "/register", "/error", "/oauth2/**", "/403")
                .permitAll()
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .requestMatchers("/chat").permitAll()
                .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**").hasAnyAuthority("ADMIN")
                .requestMatchers("/books", "/cart/**").hasAnyAuthority("ADMIN", "USER")
                .anyRequest().authenticated())
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll())
                .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/books", true)
                .permitAll())
                .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .defaultSuccessUrl("/books", true))
                .rememberMe(remember -> remember
                .key("hutech")
                .rememberMeCookieName("hutech")
                .tokenValiditySeconds(24 * 60 * 60)
                .userDetailsService(userService))
                // Lab-friendly: tránh 403 do thiếu CSRF token trên form tự làm
                .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
                .disable())
                .exceptionHandling(exception -> exception.accessDeniedPage("/403"));

        return http.build();
    }
}
