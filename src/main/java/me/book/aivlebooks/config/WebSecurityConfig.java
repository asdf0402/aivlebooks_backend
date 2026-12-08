package me.book.aivlebooks.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

import static org.springframework.boot.security.autoconfigure.web.servlet.PathRequest.toH2Console;

@Configuration
@RequiredArgsConstructor
public class WebSecurityConfig {

    //spring security 비활성화
    @Bean
    public WebSecurityCustomizer configure() {
        return (web) -> web.ignoring()
                .requestMatchers(toH2Console())
                .requestMatchers("/static/**");
    }

    //커스텀 보안 설정
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.
                authorizeHttpRequests(auth -> auth  //인증, 인가 설정
                        .requestMatchers("/signup", "/login", "/error").permitAll()           // 누구나
                        .requestMatchers(HttpMethod.GET, "/books/**").permitAll()   // 책 조회는 누구나
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated()                                // 나머지는 로그인 필수
                )
                .formLogin(form -> form
                        .successHandler((req, res, auth) -> {
                                res.setStatus(HttpServletResponse.SC_OK);
                                res.setContentType("application/json;charset=UTF-8");
                                res.getWriter().write("{\"username\":\"" + auth.getName() + "\"}");
                        })
                        .failureHandler((req, res, e) -> res.setStatus(401))    //e는 실패 이유를 담은 예외, 예) BadCredentialsException
                )
                .logout(logout -> logout
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler())
                        .invalidateHttpSession(true)    //서버에 있는 세션을 삭제
                )
                .exceptionHandling(e -> e   //로그인 안 한 사람이 막혔을 때 응답, 예) 로그인 없이 좋아요 API 호출
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))    //"인증이 필요하다"고 알려 주는 진입점. 401 응답
                )
                .csrf(AbstractHttpConfigurer::disable)   // 없으면 POST/PATCH/DELETE 전부 403
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of("http://localhost:5173"));
                    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);
                    config.setMaxAge(3600L);
                    return config;
                }))        // 없으면 프론트 요청이 CORS 에러
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
