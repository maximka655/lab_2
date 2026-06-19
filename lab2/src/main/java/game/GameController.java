package game;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.beans.binding.Bindings;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameController {

    @FXML
    private Pane gamePane;
    @FXML
    private Circle ball;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label statusLabel;

    private GameModel model;
    private ScheduledExecutorService scheduler;
    private double mouseX = -1;
    private double mouseY = -1;

    private static final double AVOID_FORCE = 0.5;       // сила убегания
    private static final double AVOID_DISTANCE = 150.0; // дистанция активации убегания
    private static final Random RANDOM = new Random();

    public void initialize() {
        model = new GameModel();

        // Привязка координат шарика к модели
        ball.centerXProperty().bind(model.ballXProperty());
        ball.centerYProperty().bind(model.ballYProperty());

        // Привязка цвета шарика
        ball.fillProperty().bind(model.ballColorProperty());

        // Привязка текста счета
        scoreLabel.textProperty().bind(Bindings.concat("Счет: ", model.scoreProperty()));

        // Привязка статуса паузы
        statusLabel.textProperty().bind(Bindings.when(model.gameActiveProperty())
                .then("Игра")
                .otherwise("ПАУЗА"));

        // Установка начального положения шарика в центр после того, как pane отрисован
        Platform.runLater(() -> {
            model.setBallX(gamePane.getWidth() / 2);
            model.setBallY(gamePane.getHeight() / 2);
            // Случайная начальная скорость
            model.setBallDX(randomSpeed());
            model.setBallDY(randomSpeed());
        });

        // Запуск таймера физики
        startTimer();
    }

    private double randomSpeed() {
        return (RANDOM.nextDouble() * 4 - 2); // от -2 до 2
    }

    private void startTimer() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(() -> {
                if (model.isGameActive()) {
                    double w = gamePane.getWidth();
                    double h = gamePane.getHeight();
                    if (w <= 0 || h <= 0) return;

                    // 1. Убегание от курсора
                    if (mouseX >= 0 && mouseY >= 0) {
                        double dx = model.getBallX() - mouseX;
                        double dy = model.getBallY() - mouseY;
                        double dist = Math.hypot(dx, dy);
                        if (dist < AVOID_DISTANCE && dist > 0.1) {
                            double force = (AVOID_DISTANCE - dist) / AVOID_DISTANCE * AVOID_FORCE;
                            double normX = dx / dist;
                            double normY = dy / dist;
                            model.addForce(normX * force, normY * force);
                        }
                    }

                    // 2. Движение с отскоками
                    model.move(w, h);
                }
            });
        }, 0, 50, TimeUnit.MILLISECONDS); // интервал 50 мс
    }

    // Обработка клика по шарику
    @FXML
    private void handleBallClick(MouseEvent event) {
        if (event.getTarget() == ball) {
            model.setScore(model.getScore() + 1);
            model.setBallColor(randomColor());
            model.setRandomPosition(gamePane.getWidth(), gamePane.getHeight());
            event.consume();
        }
    }

    // Обработка кликов по панели (для двойного клика)
    @FXML
    private void handlePaneClick(MouseEvent event) {
        if (event.getClickCount() == 2) {
            model.setGameActive(!model.isGameActive());
            event.consume();
        }
    }

    // Отслеживание положения мыши для убегания
    @FXML
    private void handleMouseMoved(MouseEvent event) {
        mouseX = event.getX();
        mouseY = event.getY();
    }

    // Генерация случайного цвета
    private Color randomColor() {
        return Color.rgb(RANDOM.nextInt(256), RANDOM.nextInt(256), RANDOM.nextInt(256));
    }

    // Остановка таймера при закрытии приложения
    public void shutdown() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}