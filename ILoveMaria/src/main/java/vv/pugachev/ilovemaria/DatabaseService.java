package vv.pugachev.ilovemaria;

import java.sql.*;

public class DatabaseService {
    private static final String URL = "jdbc:postgresql://localhost:5432/project_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "KlyarSkenz";

    static {
        try {
            // Регистрируем драйвер PostgreSQL
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL Driver загружен успешно");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("Подключение к БД: " + URL);
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initDatabase() {
        System.out.println("Инициализация базы данных...");

        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                login VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(100) NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                role VARCHAR(20) NOT NULL DEFAULT 'user'
            )
            """;

        String projectsTable = """
            CREATE TABLE IF NOT EXISTS projects (
                id SERIAL PRIMARY KEY,
                title VARCHAR(200) NOT NULL,
                description TEXT,
                status VARCHAR(50) DEFAULT 'В процессе',
                start_date DATE DEFAULT CURRENT_DATE,
                budget DECIMAL(10, 2) DEFAULT 0
            )
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Создание таблиц...");
            // Создаем таблицы
            stmt.execute(usersTable);
            stmt.execute(projectsTable);

            // Проверяем есть ли админ
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE login = 'admin'";
            ResultSet rs = stmt.executeQuery(checkAdmin);
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Создание администратора...");
                // Создаем администратора (пароль: admin123)
                String insertAdmin = """
                    INSERT INTO users (login, password, full_name, role) 
                    VALUES ('admin', 'admin123', 'Администратор', 'admin')
                    """;
                stmt.execute(insertAdmin);
            }

            // Проверяем есть ли тестовые проекты
            String checkProjects = "SELECT COUNT(*) FROM projects";
            rs = stmt.executeQuery(checkProjects);
            rs.next();
            if (rs.getInt(1) == 0) {
                System.out.println("Добавление тестовых проектов...");
                // Добавляем тестовые проекты
                String insertProjects = """
                    INSERT INTO projects (title, description, status, budget) VALUES 
                    ('Разработка сайта', 'Создание корпоративного сайта', 'Завершен', 50000),
                    ('Мобильное приложение', 'Разработка приложения для iOS и Android', 'В процессе', 120000),
                    ('Система аналитики', 'Внедрение системы бизнес-аналитики', 'Планируется', 75000)
                    """;
                stmt.execute(insertProjects);
            }

            System.out.println("База данных инициализирована успешно");

        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
            e.printStackTrace();
        }
    }
}