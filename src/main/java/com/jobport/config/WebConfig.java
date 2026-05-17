package com.jobport.config;

import com.jobport.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // Only intercept these specific protected routes
                .addPathPatterns(
                    "/dashboard/**",
                    "/jobs/post",
                    "/jobs/*/edit",
                    "/jobs/*/delete",
                    "/jobs/*/apply",
                    "/admin/**",
                    "/applications/**"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded resumes as static resources
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
