package com.example.managementmusicapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn tuyệt đối của thư mục uploads
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath();
        String uploadResourcePath = "file:" + uploadPath.toString() + "/";

        // Map URL /uploads/** với thư mục file vật lý (file:./uploads/)
        // Khi client gọi GET /uploads/images/file.jpg
        // Spring sẽ tìm file trong ./uploads/images/file.jpg
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadResourcePath);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/v1/**") // Chỉ áp dụng cho các API
//                .allowedOrigins("*") // Cho phép TẤT CẢ các nguồn
                .allowedOrigins("http://localhost:63342", "http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS") // Cho phép các phương thức
                .allowedHeaders("*") // Cho phép TẤT CẢ các header
                .allowCredentials(false) // Tạm thời không cần credentials
                .maxAge(3600); // Thời gian "nhớ" cấu hình
    }

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver clr = new CookieLocaleResolver("language");
        clr.setDefaultLocale(new Locale("vi")); // Đặt tiếng Việt làm mặc định
        clr.setCookieMaxAge(3600 * 24 * 30); // 30 ngày
        return clr;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor lci = new LocaleChangeInterceptor();
        lci.setParamName("lang"); // URL sẽ là: ...?lang=vi hoặc ...?lang=en
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
