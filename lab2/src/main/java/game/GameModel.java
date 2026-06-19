package game;

import javafx.beans.property.*;
import javafx.scene.paint.Color;

public class GameModel {

    public static final double BALL_RADIUS = 30.0;   // радиус шарика (константа)

    private final DoubleProperty ballX = new SimpleDoubleProperty();
    private final DoubleProperty ballY = new SimpleDoubleProperty();
    private final DoubleProperty ballDX = new SimpleDoubleProperty();
    private final DoubleProperty ballDY = new SimpleDoubleProperty();
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private final ObjectProperty<Color> ballColor = new SimpleObjectProperty<>(Color.RED);

    public GameModel() {
        // Начальная скорость задаётся случайно в конструкторе (будет переопределена в контроллере после получения размеров поля)
        ballDX.set(2.0);
        ballDY.set(2.0);
    }

    // Геттеры и свойства
    public double getBallX() { return ballX.get(); }
    public DoubleProperty ballXProperty() { return ballX; }
    public void setBallX(double x) { ballX.set(x); }

    public double getBallY() { return ballY.get(); }
    public DoubleProperty ballYProperty() { return ballY; }
    public void setBallY(double y) { ballY.set(y); }

    public double getBallDX() { return ballDX.get(); }
    public DoubleProperty ballDXProperty() { return ballDX; }
    public void setBallDX(double dx) { ballDX.set(dx); }

    public double getBallDY() { return ballDY.get(); }
    public DoubleProperty ballDYProperty() { return ballDY; }
    public void setBallDY(double dy) { ballDY.set(dy); }

    public int getScore() { return score.get(); }
    public IntegerProperty scoreProperty() { return score; }
    public void setScore(int value) { score.set(value); }

    public boolean isGameActive() { return gameActive.get(); }
    public BooleanProperty gameActiveProperty() { return gameActive; }
    public void setGameActive(boolean active) { gameActive.set(active); }

    public Color getBallColor() { return ballColor.get(); }
    public ObjectProperty<Color> ballColorProperty() { return ballColor; }
    public void setBallColor(Color color) { ballColor.set(color); }

    // Добавить силу к скорости (используется для убегания от мыши)
    public void addForce(double fx, double fy) {
        ballDX.set(ballDX.get() + fx);
        ballDY.set(ballDY.get() + fy);
        // Небольшое ограничение скорости, чтобы шарик не разгонялся бесконечно
        double maxSpeed = 6.0;
        double speed = Math.hypot(ballDX.get(), ballDY.get());
        if (speed > maxSpeed) {
            ballDX.set(ballDX.get() * maxSpeed / speed);
            ballDY.set(ballDY.get() * maxSpeed / speed);
        }
    }

    // Обновить позицию с учётом скорости и отскоков от стен
    public void move(double fieldWidth, double fieldHeight) {
        // Проверка корректности размеров
        if (fieldWidth <= 2 * BALL_RADIUS || fieldHeight <= 2 * BALL_RADIUS) return;

        double newX = ballX.get() + ballDX.get();
        double newY = ballY.get() + ballDY.get();

        // Отскок от левой/правой границы
        if (newX - BALL_RADIUS < 0) {
            newX = BALL_RADIUS;
            ballDX.set(-ballDX.get());
        } else if (newX + BALL_RADIUS > fieldWidth) {
            newX = fieldWidth - BALL_RADIUS;
            ballDX.set(-ballDX.get());
        }

        // Отскок от верхней/нижней границы
        if (newY - BALL_RADIUS < 0) {
            newY = BALL_RADIUS;
            ballDY.set(-ballDY.get());
        } else if (newY + BALL_RADIUS > fieldHeight) {
            newY = fieldHeight - BALL_RADIUS;
            ballDY.set(-ballDY.get());
        }

        ballX.set(newX);
        ballY.set(newY);
    }

    // Установить случайную позицию в пределах поля
    public void setRandomPosition(double fieldWidth, double fieldHeight) {
        double min = BALL_RADIUS;
        double maxX = fieldWidth - BALL_RADIUS;
        double maxY = fieldHeight - BALL_RADIUS;
        if (maxX > min) ballX.set(min + Math.random() * (maxX - min));
        if (maxY > min) ballY.set(min + Math.random() * (maxY - min));
    }
}