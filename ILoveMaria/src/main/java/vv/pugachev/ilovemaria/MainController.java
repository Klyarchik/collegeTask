package vv.pugachev.ilovemaria;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class MainController {
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TextField searchField;

    @FXML private TableView<Project> projectsTable;
    @FXML private TableColumn<Project, Integer> idColumn;
    @FXML private TableColumn<Project, String> titleColumn;
    @FXML private TableColumn<Project, String> descriptionColumn;
    @FXML private TableColumn<Project, String> statusColumn;
    @FXML private TableColumn<Project, String> startDateColumn;
    @FXML private TableColumn<Project, String> budgetColumn;

    private ObservableList<Project> projects = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        UserSession session = UserSession.getInstance();
        if (session.isAuthenticated()) {
            welcomeLabel.setText("Добро пожаловать, " + session.getFullName() + "!");
            roleLabel.setText("Роль: " + (session.isAdmin() ? "Администратор" : "Сотрудник"));

            // Настраиваем видимость кнопок по роли
            boolean isAdmin = session.isAdmin();
            addButton.setVisible(isAdmin);
            editButton.setVisible(isAdmin);
            deleteButton.setVisible(isAdmin);
        }

        // Настраиваем таблицу
        setupTableColumns();
        loadProjects();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Форматируем дату
        startDateColumn.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getStartDate();
            return new javafx.beans.property.SimpleStringProperty(
                    date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            );
        });

        // Форматируем бюджет с валютой
        budgetColumn.setCellValueFactory(cellData -> {
            Double budget = cellData.getValue().getBudget();
            return new javafx.beans.property.SimpleStringProperty(
                    String.format("%,.2f ₽", budget != null ? budget : 0.0)
            );
        });

        projectsTable.setItems(projects);
    }

    private void loadProjects() {
        projects.clear();
        String sql = "SELECT * FROM projects ORDER BY id";

        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                projects.add(new Project(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : LocalDate.now(),
                        rs.getDouble("budget")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить проекты: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddProject() {
        Dialog<Project> dialog = new Dialog<>();
        dialog.setTitle("Добавить новый проект");
        dialog.setHeaderText("Введите данные проекта:");

        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField titleField = new TextField();
        titleField.setPromptText("Название проекта");
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Описание проекта");
        descriptionField.setPrefRowCount(3);

        ComboBox<String> statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll("В процессе", "Завершен", "Планируется", "Приостановлен");
        statusComboBox.setValue("В процессе");

        TextField budgetField = new TextField("0");
        budgetField.setPromptText("Бюджет");

        dialog.getDialogPane().setContent(new javafx.scene.layout.VBox(10,
                new Label("Название:"), titleField,
                new Label("Описание:"), descriptionField,
                new Label("Статус:"), statusComboBox,
                new Label("Бюджет:"), budgetField
        ));

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    return new Project(
                            titleField.getText().trim(),
                            descriptionField.getText().trim(),
                            statusComboBox.getValue(),
                            Double.parseDouble(budgetField.getText())
                    );
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        Optional<Project> result = dialog.showAndWait();
        result.ifPresent(project -> {
            if (!project.getTitle().isEmpty()) {
                String sql = "INSERT INTO projects (title, description, status, budget) VALUES (?, ?, ?, ?)";
                try (Connection conn = DatabaseService.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, project.getTitle());
                    pstmt.setString(2, project.getDescription());
                    pstmt.setString(3, project.getStatus());
                    pstmt.setDouble(4, project.getBudget());
                    pstmt.executeUpdate();
                    loadProjects();
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Ошибка", "Не удалось добавить проект: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleEditProject() {
        Project selected = projectsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Dialog<Project> dialog = new Dialog<>();
            dialog.setTitle("Редактировать проект");
            dialog.setHeaderText("Измените данные проекта:");

            ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

            TextField titleField = new TextField(selected.getTitle());
            TextArea descriptionField = new TextArea(selected.getDescription());
            descriptionField.setPrefRowCount(3);

            ComboBox<String> statusComboBox = new ComboBox<>();
            statusComboBox.getItems().addAll("В процессе", "Завершен", "Планируется", "Приостановлен");
            statusComboBox.setValue(selected.getStatus());

            TextField budgetField = new TextField(String.valueOf(selected.getBudget()));

            dialog.getDialogPane().setContent(new javafx.scene.layout.VBox(10,
                    new Label("Название:"), titleField,
                    new Label("Описание:"), descriptionField,
                    new Label("Статус:"), statusComboBox,
                    new Label("Бюджет:"), budgetField
            ));

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    try {
                        Project updated = new Project(
                                selected.getId(),
                                titleField.getText().trim(),
                                descriptionField.getText().trim(),
                                statusComboBox.getValue(),
                                selected.getStartDate(),
                                Double.parseDouble(budgetField.getText())
                        );
                        return updated;
                    } catch (NumberFormatException e) {
                        return null;
                    }
                }
                return null;
            });

            Optional<Project> result = dialog.showAndWait();
            result.ifPresent(updatedProject -> {
                String sql = "UPDATE projects SET title = ?, description = ?, status = ?, budget = ? WHERE id = ?";
                try (Connection conn = DatabaseService.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, updatedProject.getTitle());
                    pstmt.setString(2, updatedProject.getDescription());
                    pstmt.setString(3, updatedProject.getStatus());
                    pstmt.setDouble(4, updatedProject.getBudget());
                    pstmt.setInt(5, updatedProject.getId());
                    pstmt.executeUpdate();
                    loadProjects();
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Ошибка", "Не удалось обновить проект: " + e.getMessage());
                }
            });
        } else {
            showAlert("Внимание", "Выберите проект для редактирования");
        }
    }

    @FXML
    private void handleDeleteProject() {
        Project selected = projectsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение удаления");
            alert.setHeaderText("Удалить проект?");
            alert.setContentText("Вы действительно хотите удалить проект: \"" + selected.getTitle() + "\"?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                String sql = "DELETE FROM projects WHERE id = ?";
                try (Connection conn = DatabaseService.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, selected.getId());
                    pstmt.executeUpdate();
                    loadProjects();
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Ошибка", "Не удалось удалить проект: " + e.getMessage());
                }
            }
        } else {
            showAlert("Внимание", "Выберите проект для удаления");
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadProjects();
            return;
        }

        projects.clear();
        String sql = "SELECT * FROM projects WHERE LOWER(title) LIKE ? OR LOWER(description) LIKE ? ORDER BY id";

        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                projects.add(new Project(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : LocalDate.now(),
                        rs.getDouble("budget")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Ошибка при поиске: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        AuthService.logout();
        try {
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("enter-view.fxml"));
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load(), 600, 400);
            stage.setTitle("Учет проектов - Вход");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}