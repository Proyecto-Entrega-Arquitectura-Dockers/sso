package edu.javeriana.sso.sso.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** La SPA (10.43.98.208) llama al balanceador (10.43.98.199): origen distinto. Se autentica con Bearer, sin cookies. */
@Configuration
public class CorsConfig {
    @Bean
    WebMvcConfigurer cors(@Value("${sso.cors.origenes}") String origenes) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOriginPatterns(origenes.split(","))
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
