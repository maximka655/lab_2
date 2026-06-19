module game {
    requires javafx.controls;
    requires javafx.fxml;

    // Экспортируем пакет, чтобы javafx.graphics мог создать экземпляр GameApplication
    exports game;

    // Открываем пакет для FXML (доступ к контроллеру через рефлексию)
    opens game to javafx.fxml;
}