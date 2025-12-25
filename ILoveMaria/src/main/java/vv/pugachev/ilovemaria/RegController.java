package vv.pugachev.ilovemaria;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class RegController {
    @FXML private TextField regLoginField;
    @FXML private TextField regNameField;
    @FXML private TextField regSurnameField;
    @FXML private PasswordField regPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button regRegButton;

    @FXML
    void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        // Сбрасываем предыдущие ошибки
        errorLabel.setVisible(false);

        String login = regLoginField.getText().trim();
        String password = regPasswordField.getText().trim();
        String firstName = regNameField.getText().trim();
        String lastName = regSurnameField.getText().trim();

        // Валидация полей
        if (login.isEmpty()) {
            showError("Введите логин");
            return;
        }

        if (login.length() < 3) {
            showError("Логин должен быть не менее 3 символов");
            return;
        }

        if (firstName.isEmpty()) {
            showError("Введите имя");
            return;
        }

        if (lastName.isEmpty()) {
            showError("Введите фамилию");
            return;
        }

        if (password.isEmpty()) {
            showError("Введите пароль");
            return;
        }

        if (password.length() < 4) {
            showError("Пароль должен быть не менее 4 символов");
            return;
        }

        // Формируем полное имя
        String fullName = lastName + " " + firstName;

        // Регистрируем
        if (AuthService.register(login, password, fullName)) {
            // Автоматически входим после регистрации
            if (AuthService.login(login, password)) {
                showSuccess("Регистрация успешна! Вы вошли в систему.");
                openMainWindow(event);
            } else {
                showError("Регистрация успешна, но не удалось войти в систему");
            }
        } else {
            showError("Логин уже занят. Выберите другой.");
        }
    }

    @FXML
    private void goToEnter(ActionEvent event) {
        try {
            Node source = (Node) event.getSource();
            Stage stage = (Stage) source.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("enter-view.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            stage.setTitle("Вход в систему");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось открыть окно входа");
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-size: 12px;");
    }

    private void showSuccess(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #00C851; -fx-font-size: 12px;");
    }

    private void openMainWindow(ActionEvent event) {
        try {
            Node source = (Node) event.getSource();
            Stage currentStage = (Stage) source.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("main-view.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1000, 600);
            Stage mainStage = new Stage();
            mainStage.setTitle("Учет проектов компании");
            mainStage.setScene(scene);
            mainStage.show();

            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка загрузки главного окна");
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }
}