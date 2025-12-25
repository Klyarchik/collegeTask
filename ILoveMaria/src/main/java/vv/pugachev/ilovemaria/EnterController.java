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

public class EnterController {
    @FXML private TextField enterLoginField;
    @FXML private PasswordField enterPasswordField;
    @FXML private Label errorLabel;

    @FXML
    void initialize() {
        errorLabel.setVisible(false);
        DatabaseService.initDatabase(); // Инициализируем БД при запуске

        // Добавляем обработчик Enter на поля ввода
        enterLoginField.setOnAction(this::handleLogin);
        enterPasswordField.setOnAction(this::handleLogin);
    }

    @FXML
    void handleLogin(ActionEvent event) {
        // Сбрасываем предыдущие ошибки
        errorLabel.setVisible(false);

        String login = enterLoginField.getText().trim();
        String password = enterPasswordField.getText().trim();

        // Валидация полей
        if (login.isEmpty()) {
            showError("Введите логин");
            enterLoginField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            showError("Введите пароль");
            enterPasswordField.requestFocus();
            return;
        }

        // Пробуем войти
        if (AuthService.login(login, password)) {
            openMainWindow(event);
        } else {
            showError("Неверный логин или пароль. Попробуйте снова.");
            enterPasswordField.clear();
            enterPasswordField.requestFocus();
        }
    }

    @FXML
    void goToReg(ActionEvent event) throws IOException {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("reg-view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setTitle("Регистрация");
        stage.setScene(scene);
        stage.show();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-size: 12px;");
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