package com.yair_omer.ex4.servicematch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final BanCheckInterceptor banCheckInterceptor;

    public WebConfig(BanCheckInterceptor banCheckInterceptor) {
        this.banCheckInterceptor = banCheckInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(banCheckInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/error/**", "/css/**", "/js/**", "/images/**", "/webjars/**");
    }
}