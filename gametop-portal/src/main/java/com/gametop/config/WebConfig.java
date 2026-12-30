package com.gametop.config;

import com.gametop.service.CatalogImageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final CatalogImageService catalogImages;

    public WebConfig(AuthInterceptor authInterceptor, CatalogImageService catalogImages) {
        this.authInterceptor = authInterceptor;
        this.catalogImages = catalogImages;
    }

    /** Gambar katalog yang diunggah Admin disajikan dari folder uploads/catalog. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(CatalogImageService.URL_PREFIX + "**")
                .addResourceLocations(catalogImages.resourceLocation());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/img/**", "/uploads/catalog/**", "/favicon.ico", "/error");
    }
}
