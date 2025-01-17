package com.ja.kilometer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer{

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) { // 이미지
        if(System.getProperty("os.name").charAt(0) == 'W') {
            registry.addResourceHandler("/images/**").addResourceLocations("file:///C://kilometerImage/");
        } else if (System.getProperty("os.name").charAt(0) == 'M') {
            registry.addResourceHandler("/images/**")
                    .addResourceLocations("file:///Users/test/kilometerImage/");
            System.out.println("OS:Mac");
        } else if (System.getProperty("os.name").charAt(0) == 'L') {
            registry.addResourceHandler("/images/**").addResourceLocations("file:///kilometerImage/");
        }
    }

    @Bean
    public WebClient.Builder getWebClientBuilder() {
        return WebClient.builder();
    }
}
