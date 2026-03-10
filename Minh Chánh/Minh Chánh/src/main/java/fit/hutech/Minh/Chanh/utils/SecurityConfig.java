package fit.hutech.Minh.Chanh.utils;

import fit.hutech.Minh.Chanh.services.OAuthService;
import fit.hutech.Minh.Chanh.services.UserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final OAuthService oAuthService;
    private final UserService userService;
    private final ClientRegistrationRepository clientRegistrationRepository;

    // ================= USER DETAILS =================
    @Bean
    public UserDetailsService userDetailsService() {
        return userService;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
                                                           PasswordEncoder passwordEncoder) {
        var auth = new DaoAuthenticationProvider(userDetailsService);
        auth.setPasswordEncoder(passwordEncoder);
        return auth;
    }

    // ================= OIDC LOGOUT HANDLER =================
    @Bean
    public OidcClientInitiatedLogoutSuccessHandler oidcLogoutSuccessHandler() {
        OidcClientInitiatedLogoutSuccessHandler handler =
                new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);

        handler.setPostLogoutRedirectUri("http://localhost:8080/login?logout");
        return handler;
    }

    // ================= SECURITY FILTER =================
    @Bean
    public SecurityFilterChain securityFilterChain(@NotNull HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/", "/oauth/**",
                                "/register", "/login", "/error")
                        .permitAll()
                        .requestMatchers("/books/edit/**", "/books/add",
                                "/books/delete", "/categories/**")
                        .hasAuthority("ADMIN")
                        .requestMatchers("/books", "/cart/**", "/api/**")
                        .hasAnyAuthority("ADMIN", "USER")
                        .anyRequest().authenticated())

                // ===== LOGOUT (Thoát luôn Google) =====
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(oidcLogoutSuccessHandler())
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll())

                // ===== FORM LOGIN =====
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                        .permitAll())

                // ===== GOOGLE LOGIN =====
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .failureUrl("/login?error")
                        .userInfoEndpoint(user -> user.userService(oAuthService))
                        .successHandler((request, response, authentication) -> {

                            var oidcUser = (DefaultOidcUser) authentication.getPrincipal();
                            String email = oidcUser.getEmail();
                            String name = oidcUser.getName();
                            String provider = ((OAuth2AuthenticationToken) authentication)
                                    .getAuthorizedClientRegistrationId();

                            // Lưu user vào DB
                            userService.saveOauthUser(email, name, provider);

                            // Cấp quyền USER
                            List<GrantedAuthority> authorities =
                                    new ArrayList<>(authentication.getAuthorities());
                            authorities.add(new SimpleGrantedAuthority("USER"));

                            var newAuth = new OAuth2AuthenticationToken(
                                    oidcUser, authorities, provider);

                            SecurityContextHolder.getContext().setAuthentication(newAuth);

                            response.sendRedirect("/");
                        }))

                // ===== SESSION =====
                .sessionManagement(session -> session
                        .maximumSessions(1)
                        .expiredUrl("/login"))

                .build();
    }
}
