package main.controller;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class Controller {

    @FXML private Canvas canvas;
    @FXML private ColorPicker colorPicker;
    @FXML private Button drawButton;
    @FXML private Button clearButton;
    @FXML private Button showCenterButton;
    @FXML private Button resetButton;
    @FXML private VBox mainContainer;

    private GraphicsContext gc;
    private int cellSize = 15;

    private final TransformationMatrix transformMatrix = new TransformationMatrix();

    private final int movingStep = 10;
    private final double scalingStep = 0.1;
    private final int rotationSpeed = 5;

    private double rotationCenterX;
    private double rotationCenterY;
    private boolean showCenterPoint = false;
    private boolean isDrawn = false;

    @FXML
    public void initialize() {
        gc = canvas.getGraphicsContext2D();
        colorPicker.setValue(Color.BLACK);

        rotationCenterX = canvas.getWidth() / 2;
        rotationCenterY = canvas.getHeight() / 2;

        // Початкове положення
        transformMatrix.translate(400, 300);

        canvas.sceneProperty().addListener((observable, oldValue, newScene) -> {
            if (newScene != null) {
                setupCanvasEvents();
            }
        });

        // Спочатку тільки сітка
        clearCanvas();
        drawGrid();
    }

    @FXML
    private void handleDrawButton() {
        isDrawn = true;
        drawFigure();
    }

    @FXML
    private void handleClearButton() {
        isDrawn = false;
        clearCanvas();
        drawGrid();
    }

    @FXML
    private void handleShowCenterPoint() {
        showCenterPoint = !showCenterPoint;
        if (isDrawn) {
            drawFigure();
        }
    }

    @FXML
    private void handleResetTransform() {
        transformMatrix.setIdentity();
        // Центруємо "КАВ 28.09.05" по центру вікна
        transformMatrix.translate(canvas.getWidth() / 2 - 200, canvas.getHeight() / 2 - 50);
        if (isDrawn) {
            drawFigure();
        }
    }

    private void setupCanvasEvents() {
        canvas.getScene().setOnKeyPressed(this::handleKeyPress);
        canvas.setOnMousePressed(this::handleMousePressed);
    }

    private void handleMousePressed(MouseEvent e) {
        rotationCenterX = e.getX();
        rotationCenterY = e.getY();
        if (isDrawn) {
            drawFigure();
        }
    }

    private void handleKeyPress(KeyEvent e) {
        if (!isDrawn) return;

        KeyCode code = e.getCode();
        TransformationMatrix tempTransform = new TransformationMatrix();

        switch (code) {
            case W -> tempTransform.translate(0, -movingStep);
            case S -> tempTransform.translate(0, movingStep);
            case A -> tempTransform.translate(-movingStep, 0);
            case D -> tempTransform.translate(movingStep, 0);
            case Q -> tempTransform.scale(1 - scalingStep, 1 - scalingStep);
            case E -> tempTransform.scale(1 + scalingStep, 1 + scalingStep);
            case R -> tempTransform.rotateAroundPoint(rotationSpeed, rotationCenterX, rotationCenterY);
            case F -> tempTransform.rotateAroundPoint(-rotationSpeed, rotationCenterX, rotationCenterY);
            case Z -> handleResetTransform();
        }

        if (code != KeyCode.Z) {
            transformMatrix.multiply(tempTransform);
            drawFigure();
        }
    }

    private void drawFigure() {
        clearCanvas();
        drawGrid();
        drawCenter();
        gc.setFill(colorPicker.getValue());

        // Центруємо "КАВ 28.09.05" по центру вікна
        int startX = -100;
        int startY = -100;

        // Малюємо "КАВ"
        drawLetterK(startX, startY);
        drawLetterA(startX + cellNum(15), startY);
        drawLetterV(startX + cellNum(30), startY);

        // Малюємо "28.09.05" під буквами
        drawDigit2(startX, startY + cellNum(15));
        drawDigit8(startX + cellNum(8), startY + cellNum(15));
        drawDot(startX + cellNum(16), startY + cellNum(15));
        drawDigit0(startX + cellNum(18), startY + cellNum(15));
        drawDigit9(startX + cellNum(26), startY + cellNum(15));
        drawDot(startX + cellNum(34), startY + cellNum(15));
        drawDigit0(startX + cellNum(36), startY + cellNum(15));
        drawDigit5(startX + cellNum(44), startY + cellNum(15));
    }

    private void drawGrid() {
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(0.5);

        for (int i = 0; i < canvas.getWidth(); i += cellSize) {
            gc.strokeLine(i, 0, i, canvas.getHeight());
        }
        for (int i = 0; i < canvas.getHeight(); i += cellSize) {
            gc.strokeLine(0, i, canvas.getWidth(), i);
        }
    }

    private void drawCenter() {
        if (showCenterPoint) {
            gc.setFill(Color.RED);
            gc.fillOval(rotationCenterX - 4, rotationCenterY - 4, 8, 8);
            gc.setStroke(Color.RED);
            gc.strokeLine(rotationCenterX - 8, rotationCenterY, rotationCenterX + 8, rotationCenterY);
            gc.strokeLine(rotationCenterX, rotationCenterY - 8, rotationCenterX, rotationCenterY + 8);
        }
    }

    private int cellNum(int num) {
        return cellSize * num;
    }

    // --- БУКВИ ---

    private void drawLetterK(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(8), startX + cellNum(0), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(0), startX + cellNum(2), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(0), startX + cellNum(2), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(3), startX + cellNum(4), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(0), startX + cellNum(6), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(0), startX + cellNum(4), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(4), startX + cellNum(6), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(8), startX + cellNum(4), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(8), startX + cellNum(2), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(5), startX + cellNum(2), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(8), startX + cellNum(0), startY + cellNum(8));
    }

    private void drawLetterA(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(8), startX + cellNum(3), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(0), startX + cellNum(5), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(0), startX + cellNum(8), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(8), startY + cellNum(8), startX + cellNum(6), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(8), startX + cellNum(5), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(6), startX + cellNum(3), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(6), startX + cellNum(2), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(8), startX + cellNum(0), startY + cellNum(8));

        drawLineBresenham(startX + cellNum(3), startY + cellNum(4), startX + cellNum(4), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(2), startX + cellNum(5), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(4), startX + cellNum(3), startY + cellNum(4));
    }

    private void drawLetterV(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(8), startX + cellNum(0), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(0), startX + cellNum(5), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(0), startX + cellNum(6), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(1), startX + cellNum(6), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(3), startX + cellNum(5), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(4), startX + cellNum(6), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(5), startX + cellNum(6), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(6), startY + cellNum(7), startX + cellNum(5), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(8), startX + cellNum(0), startY + cellNum(8));

        drawLineBresenham(startX + cellNum(2), startY + cellNum(3), startX + cellNum(2), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(1), startX + cellNum(3), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(1), startX + cellNum(4), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(2), startX + cellNum(3), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(3), startX + cellNum(2), startY + cellNum(3));

        drawLineBresenham(startX + cellNum(2), startY + cellNum(7), startX + cellNum(2), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(5), startX + cellNum(3), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(5), startX + cellNum(4), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(6), startX + cellNum(3), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(7), startX + cellNum(2), startY + cellNum(7));
    }

    // --- ЦИФРИ ---

    private void drawDigit2(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(8), startX + cellNum(0), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(5), startX + cellNum(4), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(3), startX + cellNum(4), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(1), startX + cellNum(1), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(1), startX + cellNum(1), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(2), startX + cellNum(0), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(2), startX + cellNum(0), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(1), startX + cellNum(1), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(0), startX + cellNum(4), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(0), startX + cellNum(5), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(1), startX + cellNum(5), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(4), startX + cellNum(1), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(6), startX + cellNum(1), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(7), startX + cellNum(5), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(7), startX + cellNum(5), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(8), startX + cellNum(0), startY + cellNum(8));
    }

    private void drawDot(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(8), startX + cellNum(0), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(7), startX + cellNum(1), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(7), startX + cellNum(1), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(8), startX + cellNum(0), startY + cellNum(8));
    }

    private void drawDigit8(int startX, int startY) {
        drawLineBresenham(startX + cellNum(1), startY + cellNum(8), startX + cellNum(0), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(7), startX + cellNum(0), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(5), startX + cellNum(1), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(4), startX + cellNum(0), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(3), startX + cellNum(0), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(1), startX + cellNum(1), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(0), startX + cellNum(4), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(0), startX + cellNum(5), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(1), startX + cellNum(5), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(3), startX + cellNum(4), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(4), startX + cellNum(5), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(5), startX + cellNum(5), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(7), startX + cellNum(4), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(8), startX + cellNum(1), startY + cellNum(8));

        drawLineBresenham(startX + cellNum(2), startY + cellNum(3), startX + cellNum(2), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(1), startX + cellNum(3), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(1), startX + cellNum(3), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(3), startX + cellNum(2), startY + cellNum(3));

        drawLineBresenham(startX + cellNum(2), startY + cellNum(7), startX + cellNum(2), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(5), startX + cellNum(3), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(5), startX + cellNum(3), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(7), startX + cellNum(2), startY + cellNum(7));
    }

    private void drawDigit0(int startX, int startY) {
        drawLineBresenham(startX + cellNum(1), startY + cellNum(8), startX + cellNum(0), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(7), startX + cellNum(0), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(5), startX + cellNum(0), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(1), startX + cellNum(1), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(0), startX + cellNum(4), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(0), startX + cellNum(5), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(1), startX + cellNum(5), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(7), startX + cellNum(4), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(8), startX + cellNum(1), startY + cellNum(8));

        drawLineBresenham(startX + cellNum(2), startY + cellNum(7), startX + cellNum(1), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(6), startX + cellNum(1), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(2), startX + cellNum(2), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(2), startY + cellNum(1), startX + cellNum(3), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(1), startX + cellNum(4), startY + cellNum(2));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(2), startX + cellNum(4), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(6), startX + cellNum(3), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(3), startY + cellNum(7), startX + cellNum(2), startY + cellNum(7));
    }

    private void drawDigit9(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(6), startX + cellNum(0), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(7), startX + cellNum(1), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(8), startX + cellNum(4), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(8), startX + cellNum(5), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(7), startX + cellNum(5), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(1), startX + cellNum(4), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(0), startX + cellNum(1), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(0), startX + cellNum(0), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(1), startX + cellNum(0), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(4), startX + cellNum(1), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(5), startX + cellNum(4), startY + cellNum(5));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(5), startX + cellNum(4), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(7), startX + cellNum(1), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(7), startX + cellNum(1), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(6), startX + cellNum(0), startY + cellNum(6));

        drawLineBresenham(startX + cellNum(1), startY + cellNum(4), startX + cellNum(1), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(1), startX + cellNum(4), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(1), startX + cellNum(4), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(4), startX + cellNum(1), startY + cellNum(4));
    }

    private void drawDigit5(int startX, int startY) {
        drawLineBresenham(startX + cellNum(0), startY + cellNum(6), startX + cellNum(0), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(7), startX + cellNum(1), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(8), startX + cellNum(4), startY + cellNum(8));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(8), startX + cellNum(5), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(7), startX + cellNum(5), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(4), startX + cellNum(4), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(3), startX + cellNum(1), startY + cellNum(3));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(3), startX + cellNum(1), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(1), startX + cellNum(5), startY + cellNum(1));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(1), startX + cellNum(5), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(5), startY + cellNum(0), startX + cellNum(0), startY + cellNum(0));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(0), startX + cellNum(0), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(0), startY + cellNum(4), startX + cellNum(4), startY + cellNum(4));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(4), startX + cellNum(4), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(4), startY + cellNum(7), startX + cellNum(1), startY + cellNum(7));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(7), startX + cellNum(1), startY + cellNum(6));
        drawLineBresenham(startX + cellNum(1), startY + cellNum(6), startX + cellNum(0), startY + cellNum(6));
    }

    private void drawLineBresenham(int x1, int y1, int x2, int y2) {
        Point2D p1 = transformMatrix.transform(x1, y1);
        Point2D p2 = transformMatrix.transform(x2, y2);

        int startX = (int) p1.getX();
        int startY = (int) p1.getY();
        int endX = (int) p2.getX();
        int endY = (int) p2.getY();

        int dx = Math.abs(endX - startX);
        int dy = Math.abs(endY - startY);
        int sx = (startX < endX) ? 1 : -1;
        int sy = (startY < endY) ? 1 : -1;

        int x = startX;
        int y = startY;

        if (dx > dy) {
            int err = 2 * dy - dx;
            for (int i = 0; i <= dx; i++) {
                drawPixel(x, y);
                if (err >= 0) {
                    y += sy;
                    err -= 2 * dx;
                }
                err += 2 * dy;
                x += sx;
            }
        } else {
            int err = 2 * dx - dy;
            for (int i = 0; i <= dy; i++) {
                drawPixel(x, y);
                if (err >= 0) {
                    x += sx;
                    err -= 2 * dy;
                }
                err += 2 * dx;
                y += sy;
            }
        }
    }

    private void drawPixel(int x, int y) {
        gc.fillRect(x, y, 2, 2);
    }

    private void clearCanvas() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
}