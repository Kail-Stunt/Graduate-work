package config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

/**
 * Конфигурация для обработки multipart-запросов (загрузка файлов).
 *
 * @author Diplom Application
 * @version 1.0
 */
@Configuration
public class MultipartConfig {

    /**
     * Создаёт MultipartResolver для обработки загрузки файлов.
     *
     * @return StandardServletMultipartResolver
     */
    @Bean
    public MultipartResolver multipartResolver() {
        StandardServletMultipartResolver resolver = new StandardServletMultipartResolver();
        return resolver;
    }
}
