
package config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Конфигурация Spring MVC для настройки статических ресурсов.
 * <p>
 * Маппит URL-путь /images/** на файловую систему в директорию ./uploads/
 *
 * @author Diplom Application
 * @version 1.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * Добавляет ресурсный обработчик для изображений.
     *
     * @param registry registry для настройки ресурсных хендлеров
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:./uploads/");
    }
}
