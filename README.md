# Graduate-work

В данном проекте производится разработка backend части для сайта площадки продаж личных вещей пользователей. Fronend разработан заранее и представляет собой стандартный одностраничный сайт.
По заданию проекта производится разработка бэкенд часть приложения — площадки для перепродажи различных вещей. Фронтенд часть предоставляется Skypro в готовом виде и требует только интеграции с проектом.

Проект реализуется в четыре этапа, согласно задания заказчика (наставника):

**Первый этап**
На основе openapi.yaml-файла описывается "скелет" будущего приложения, формируется его основа, первоначальные настройки. Добавляются необходимые контроллеры и DTO-классы, которые будут возвращать значения по умолчанию (пустые объекты DTO).
https://github.com/Kail-Stunt/Graduate-work/pull/1

**Второй этап**
На данном этапе подключаем базу данных PostgreSQL.
Далее создаём необходимые сущности: пользователь, объявление, комментарий на основе DTO, которые написали на первом этапе.
После создаём репозитории для работы с созданными сущностями.
Завершаем созданием сервисов, которые маппят (устанавливают соответствие) из сущностей в DTO и обратно.https://github.com/Kail-Stunt/Graduate-work/pull/2

**Третий этап**
На данном этапе настраиваем аутентификацию и авторизацию пользователя в БД:
* заменяем InMemoryUserDetailsManager на JdbcUserDetailsManager или на нашу собственную реализацию интерфейса UserDetailsManager.
настраиваем SecurityFilterChain таким образом, чтобы выполнялись требования к модели безопасности.
* добавляем дополнительные проверки ролей в тех методах, где невозможно проверить авторизацию с помощью SecurityFilterChain, — например, редактирование чужого комментария или объявления.
* связываем данные, которые приходят в контроллеры в виде DTO, с БД. То есть пишем сервисы, которые будут работать с БД при помощи репозиториев, а также использовать мапперы для преобразования объектов из DTO в сущности и обратно.https://github.com/Kail-Stunt/Graduate-work/pull/3

**Четвёртый этап**
Организуем работу с картинками, их добавление, удаление.https://github.com/Kail-Stunt/Graduate-work/pull/4

Архитектура проекта

src/main/java/

├── config/          — SecurityConfig, WebMvcConfig, MultipartConfig

├── controller/      — REST контроллеры (Ad, Comment, User, Login, Register, Image)

├── dto/

│   ├── request/     — DTO для входящих запросов

│   └── response/    — DTO для ответов

├── entity/          — JPA-сущности (User, Ad, Comment, UserRole)

├── exception/       — GlobalExceptionHandler (глобальная обработка ошибок)

├── mapper/          — Маппинги Entity → DTO (AdMapper, CommentMapper, UserMapper)

├── repository/      — Spring Data JPA интерфейсы

├── service/         — Бизнес-логика (AdService, CommentService, UserService, ImageService)

└── org/example/diplom/

    └── DiplomApplication.java — @SpringBootApplication
    

Ключевые особенности реализации

Аутентификация: Spring Security + Basic Auth + AuthenticationManager + BCryptPasswordEncoder

Авторизация: @PreAuthorize на уровне сервис-методов

Обработка ошибок: @RestControllerAdvice → возвращает 400, 401, 403, 404

Хранение изображений: файловая система, в БД — только filename

CORS: разрешены все origins, все методы

Сессия: stateless (без токенов, каждый запрос содержит Authorization header)

Тесты: H2 in-memory, ddl-auto: create-drop, TestRestTemplate, уникальные юзернеймы для изоляции


