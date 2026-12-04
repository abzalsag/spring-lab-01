package kz.iitu.springlab.perf;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Profile("perf")
@Configuration(proxyBeanMethods = false)
class PerfSecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain benchmarkSecurity(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/slow")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/slow").permitAll()
                        .anyRequest().denyAll())
                .build();
    }
}
