package org.example.diplom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Главный класс Spring Boot приложения для управления объявлениями.
 * <p>
 * Приложение предоставляет REST API для:
 * <ul>
 *   <li>Регистрации и аутентификации пользователей</li>
 *   <li>Управления объявлениями (CRUD операции)</li>
 *   <li>Управления комментариями к объявлениям</li>
 *   <li>Загрузки и хранения изображений</li>
 * </ul>
 *
 * @author Diplom Application
 * @version 1.0
 */
@SpringBootApplication
@ComponentScan(basePackages = {"org.example.diplom", "config", "controller", "service", "dto", "exception", "mapper"})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = "entity")
public class DiplomApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiplomApplication.class, args);
    }
}
