package com.ja.kilometer.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ja.kilometer.interceptor.SessionInterceptor;

@Configuration
public class AppConfig implements WebMvcConfigurer{

    @Autowired
    private SessionInterceptor sessionInterceptor;
    

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) { // 이미지
        if(System.getProperty("os.name").charAt(0) == 'W') {
            registry.addResourceHandler("/images/**").addResourceLocations("file:///C://kilometerImage/");
        } else if (System.getProperty("os.name").charAt(0) == 'M') {
            registry.addResourceHandler("/images/**")
                    .addResourceLocations("file:///Users/test/kilometerImage/");
            System.out.println("OS:Mac");
        } else if (System.getProperty("os.name").charAt(0) == 'L') {
            registry.addResourceHandler("/images/**").addResourceLocations("file:////home/ubuntu/kilometer/kilometerImage/");
        }
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public WebClient.Builder getWebClientBuilder() {
        return WebClient.builder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(sessionInterceptor)//new interceptore해도됨
        .addPathPatterns("/moms/**")//보드의 모든것 에서 
        .excludePathPatterns("/moms/loginPage")//이제 뺄거야
        .excludePathPatterns("/moms/naverlogincallback")//이제 뺄거야
        .excludePathPatterns("/moms/loginProcess")//이제 뺄거야
        .excludePathPatterns("/moms/simpleRegistration")//이제 뺄거야
        .excludePathPatterns("/moms/nicknameInputPage")//이제 뺄거야
        .excludePathPatterns("/moms/registerProcess")//이제 뺄거야
        .excludePathPatterns("/moms/registerComplete")//이제 뺄거야
        ; 
    }

    




}
