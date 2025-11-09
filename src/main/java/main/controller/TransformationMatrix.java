package main.controller;

import javafx.geometry.Point2D;

public class TransformationMatrix {
    private double[][] matrix;

    public TransformationMatrix() {
        matrix = new double[3][3];
        setIdentity();
    }

    public void setIdentity() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                matrix[i][j] = (i == j) ? 1.0 : 0.0;
            }
        }
    }

    public void multiply(TransformationMatrix other) {
        double[][] result = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result[i][j] = 0;
                for (int k = 0; k < 3; k++) {
                    result[i][j] += other.matrix[i][k] * this.matrix[k][j];
                }
            }
        }
        this.matrix = result;
    }

    public Point2D transform(double x, double y) {
        double newX = matrix[0][0] * x + matrix[0][1] * y + matrix[0][2];
        double newY = matrix[1][0] * x + matrix[1][1] * y + matrix[1][2];
        return new Point2D(newX, newY);
    }

    public void translate(double tx, double ty) {
        TransformationMatrix translation = new TransformationMatrix();
        translation.matrix[0][2] = tx;
        translation.matrix[1][2] = ty;
        multiply(translation);
    }

    public void scale(double sx, double sy) {
        TransformationMatrix scaling = new TransformationMatrix();
        scaling.matrix[0][0] = sx;
        scaling.matrix[1][1] = sy;
        multiply(scaling);
    }

    public void rotate(double angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        TransformationMatrix rotation = new TransformationMatrix();
        rotation.matrix[0][0] = cos;
        rotation.matrix[0][1] = -sin;
        rotation.matrix[1][0] = sin;
        rotation.matrix[1][1] = cos;
        multiply(rotation);
    }

    public void rotateAroundPoint(double angleDegrees, double centerX, double centerY) {
        translate(-centerX, -centerY);
        rotate(angleDegrees);
        translate(centerX, centerY);
    }
}