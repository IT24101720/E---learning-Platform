package com.example.elearningplatform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // For Windows: Use C:/uploads/
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/uploads/");

        // For Linux/Mac: Uncomment below and comment above
        // .addResourceLocations("file:/home/yourusername/uploads/");
    }
}