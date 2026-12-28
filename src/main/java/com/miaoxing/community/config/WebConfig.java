package com.miaoxing.community.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost", "http://127.0.0.1") // 允许本地来源
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(false) // 如果前端不需要传递cookies，设为false
                .maxAge(3600);
    }
}