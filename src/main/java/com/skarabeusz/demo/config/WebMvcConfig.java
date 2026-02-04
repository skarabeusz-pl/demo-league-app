package com.skarabeusz.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve team logos from data/team-logos directory
        registry.addResourceHandler("/team-logos/**")
                .addResourceLocations("file:data/team-logos/");
    }
}
