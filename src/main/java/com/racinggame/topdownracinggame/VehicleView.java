package com.racinggame.topdownracinggame;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;

public class VehicleView {

    private final Vehicle vehicle;
    private final Group node;

    public VehicleView(Vehicle vehicle, Color color) {

        this.vehicle = vehicle;

        double[] points = vehicle.getBodyShape();

        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (int i = 0; i < points.length; i += 2) {
            minX = Math.min(minX, points[i]);
            maxX = Math.max(maxX, points[i]);

            minY = Math.min(minY, points[i + 1]);
            maxY = Math.max(maxY, points[i + 1]);
        }

        double width = maxX - minX;
        double height = maxY - minY;

        node = new Group();

        // Draw wheels behind the car body.
        if (height >= width) {
            drawVerticalWheels(minX, minY, width, height);
        } else {
            drawHorizontalWheels(minX, minY, width, height);
        }

        // Main car body.
        Polygon body = new Polygon(points);
        body.setFill(color);
        body.setStroke(color.darker().darker());
        body.setStrokeWidth(1.8);

        node.getChildren().add(body);

        // Add windows and lights.
        if (height >= width) {
            drawVerticalDetails(minX, minY, width, height, color);
        } else {
            drawHorizontalDetails(minX, minY, width, height, color);
        }

        update();
    }

    private void drawVerticalWheels(
            double x, double y, double w, double h) {

        double wheelW = w * 0.19;
        double wheelH = h * 0.23;

        addWheel(x - wheelW * 0.65, y + h * 0.17, wheelW, wheelH);
        addWheel(x + w - wheelW * 0.35, y + h * 0.17, wheelW, wheelH);

        addWheel(x - wheelW * 0.65, y + h * 0.62, wheelW, wheelH);
        addWheel(x + w - wheelW * 0.35, y + h * 0.62, wheelW, wheelH);
    }

    private void drawHorizontalWheels(
            double x, double y, double w, double h) {

        double wheelW = w * 0.23;
        double wheelH = h * 0.19;

        addWheel(x + w * 0.17, y - wheelH * 0.65, wheelW, wheelH);
        addWheel(x + w * 0.17, y + h - wheelH * 0.35, wheelW, wheelH);

        addWheel(x + w * 0.62, y - wheelH * 0.65, wheelW, wheelH);
        addWheel(x + w * 0.62, y + h - wheelH * 0.35, wheelW, wheelH);
    }

    private void addWheel(double x, double y, double w, double h) {

        Rectangle wheel = new Rectangle(x, y, w, h);

        wheel.setArcWidth(5);
        wheel.setArcHeight(5);
        wheel.setFill(Color.rgb(25, 25, 25));
        wheel.setStroke(Color.BLACK);
        wheel.setStrokeWidth(1);

        node.getChildren().add(wheel);
    }

    private void drawVerticalDetails(
            double x, double y, double w, double h, Color color) {

        // Front windshield.
        Polygon windshield = new Polygon(
                x + w * 0.20, y + h * 0.16,
                x + w * 0.80, y + h * 0.16,
                x + w * 0.86, y + h * 0.36,
                x + w * 0.14, y + h * 0.36
        );

        // Rear window.
        Polygon rearWindow = new Polygon(
                x + w * 0.14, y + h * 0.68,
                x + w * 0.86, y + h * 0.68,
                x + w * 0.80, y + h * 0.84,
                x + w * 0.20, y + h * 0.84
        );

        styleWindow(windshield);
        styleWindow(rearWindow);

        node.getChildren().addAll(windshield, rearWindow);

        // Center decorative stripe.
        Line stripe = new Line(
                x + w * 0.50, y + h * 0.40,
                x + w * 0.50, y + h * 0.64
        );

        stripe.setStroke(color.brighter());
        stripe.setStrokeWidth(Math.max(1, w * 0.06));

        node.getChildren().add(stripe);

        // Front headlights.
        addLight(x + w * 0.12, y + h * 0.04,
                w * 0.20, h * 0.055, Color.LIGHTGOLDENRODYELLOW);

        addLight(x + w * 0.68, y + h * 0.04,
                w * 0.20, h * 0.055, Color.LIGHTGOLDENRODYELLOW);

        // Rear lights.
        addLight(x + w * 0.12, y + h * 0.91,
                w * 0.20, h * 0.045, Color.RED);

        addLight(x + w * 0.68, y + h * 0.91,
                w * 0.20, h * 0.045, Color.RED);
    }

    private void drawHorizontalDetails(
            double x, double y, double w, double h, Color color) {

        Polygon windshield = new Polygon(
                x + w * 0.16, y + h * 0.20,
                x + w * 0.36, y + h * 0.14,
                x + w * 0.36, y + h * 0.86,
                x + w * 0.16, y + h * 0.80
        );

        Polygon rearWindow = new Polygon(
                x + w * 0.68, y + h * 0.14,
                x + w * 0.84, y + h * 0.20,
                x + w * 0.84, y + h * 0.80,
                x + w * 0.68, y + h * 0.86
        );

        styleWindow(windshield);
        styleWindow(rearWindow);

        node.getChildren().addAll(windshield, rearWindow);

        Line stripe = new Line(
                x + w * 0.40, y + h * 0.50,
                x + w * 0.65, y + h * 0.50
        );

        stripe.setStroke(color.brighter());
        stripe.setStrokeWidth(Math.max(1, h * 0.06));

        node.getChildren().add(stripe);

        addLight(x + w * 0.04, y + h * 0.12,
                w * 0.055, h * 0.20, Color.LIGHTGOLDENRODYELLOW);

        addLight(x + w * 0.04, y + h * 0.68,
                w * 0.055, h * 0.20, Color.LIGHTGOLDENRODYELLOW);

        addLight(x + w * 0.91, y + h * 0.12,
                w * 0.045, h * 0.20, Color.RED);

        addLight(x + w * 0.91, y + h * 0.68,
                w * 0.045, h * 0.20, Color.RED);
    }

    private void styleWindow(Polygon window) {
        window.setFill(Color.rgb(35, 55, 75));
        window.setStroke(Color.rgb(15, 25, 35));
        window.setStrokeWidth(1.2);
    }

    private void addLight(
            double x, double y, double w, double h, Color color) {

        Ellipse light = new Ellipse(
                x + w / 2,
                y + h / 2,
                w / 2,
                h / 2
        );

        light.setFill(color);
        light.setStroke(color.darker());
        light.setStrokeWidth(0.7);

        node.getChildren().add(light);
    }

    public void update() {
        node.setTranslateX(vehicle.getX());
        node.setTranslateY(vehicle.getY());
        node.setRotate(vehicle.getAngle());
    }

    public Group getNode() {
        return node;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}