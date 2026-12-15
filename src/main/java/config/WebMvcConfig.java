
package config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Конфигурация Spring MVC для настройки статических ресурсов.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.storage.path:./uploads}")
    private String storagePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path absolutePath = Paths.get(storagePath).toAbsolutePath().normalize();
        String locationUri = "file:" + absolutePath.toString().replace("\\", "/") + "/";
        
        registry.addResourceHandler("/images/**")
                .addResourceLocations(locationUri);
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(locationUri);
        registry.addResourceHandler("/**")
                .addResourceLocations(locationUri);
    }
}
