package com.example.matcha.config;

import com.example.matcha.constant.Role;
import com.example.matcha.repository.MemberUserRepository;
import com.example.matcha.service.CustomOAuth2UserService;
import jakarta.servlet.annotation.WebListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
@WebListener
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity, CustomOAuth2UserService customOAuth2UserService) throws Exception{

        httpSecurity
                .authorizeHttpRequests(
                        (authorizeHttpRequests) -> authorizeHttpRequests

                                .requestMatchers("/reply/register").authenticated()
                                .requestMatchers("/reply/modify/**").authenticated()
                                .requestMatchers("/reply/remove/**").authenticated()

                                .requestMatchers("/members/list").hasRole("ADMIN")
                                .requestMatchers("/members/read").authenticated()
                                .requestMatchers("/members/modify").authenticated()
                                .requestMatchers("/members/remove").authenticated()

                                .requestMatchers("/reserve/list").hasRole("ADMIN")
                                .requestMatchers("/reserve/request/**").hasAnyRole("ADMIN", "USER", "MANAGER")
                                .requestMatchers("/reserve/listOf").hasAnyRole("ADMIN", "USER", "MANAGER")
                                .requestMatchers("/reserve/read").hasAnyRole("ADMIN", "USER", "MANAGER")
                                .requestMatchers("/reserve/reserveList").hasAnyRole("ADMIN", "OWNER")
                                .requestMatchers("/reserve/answer").hasAnyRole("ADMIN", "OWNER")

                                .requestMatchers("/festival/register").hasAnyRole(Role.MANAGER.name(), Role.ADMIN.name())
                                .requestMatchers("/festival/modify").hasRole(Role.MANAGER.name())
                                .requestMatchers("/festival/remove").hasAnyRole(Role.MANAGER.name(), Role.ADMIN.name())

                                .requestMatchers("/promotion/register").hasAnyRole(Role.OWNER.name(), Role.ADMIN.name())
                                .requestMatchers("/promotion/modify").hasRole(Role.OWNER.name())
                                .requestMatchers("/promotion/remove").hasAnyRole(Role.OWNER.name(), Role.ADMIN.name())

                                .requestMatchers("/board/register").authenticated()
                                .requestMatchers("/board/modify").authenticated()
                                .requestMatchers("/board/remove").authenticated()

                                .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()
                                .requestMatchers("/login/**", "/oauth2/**", "/").permitAll()
                                .requestMatchers("/**").permitAll()
                )

                .csrf((csrf) -> csrf

                        .disable()
                )

                .formLogin(formLogin -> formLogin
                        .loginPage("/login/login")
                        .defaultSuccessUrl("/login/session")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .failureUrl("/login/error")
                )

                .oauth2Login(oauth2Login -> oauth2Login
                        .loginPage("/login/login")
                        .userInfoEndpoint(userInfoEndpoint ->
                                userInfoEndpoint.userService(customOAuth2UserService)
                        )

                        .failureUrl("/login/login")
                        .defaultSuccessUrl("/login/session")
                )

                .logout((logout) -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/login/logout"))
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .exceptionHandling(
                        a -> a
                                .authenticationEntryPoint(new CustomAuthenticationEntryPoint())
                                .accessDeniedHandler(new CustomAccessDeniedHandler())

                )



        ;

        return httpSecurity.build();
    }

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }






}
