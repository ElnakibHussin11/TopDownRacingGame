package com.racinggame.topdownracinggame;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;

public class TrackObjectView {

    private final Group node = new Group();

    public TrackObjectView(TrackObject obj) {

        if (obj instanceof ObstacleObject) {
            drawObstacle(obj);
        } else if (obj instanceof BoostObject) {
            drawBoost(obj);
        } else if (obj instanceof OilSpillObject) {
            drawOilSpill(obj);
        }
    }

    public Group getNode() {
        return node;
    }

    private void drawObstacle(TrackObject obj) {

        double x = obj.getX();
        double y = obj.getY();
        double w = obj.getWidth();
        double h = obj.getHeight();

        double cx = x + w / 2;
        double cy = y + h / 2;

        Ellipse shadow = new Ellipse(cx + 3, cy + 4, w / 2, h / 2);
        shadow.setFill(Color.rgb(0, 0, 0, 0.25));

        Ellipse outer = new Ellipse(cx, cy, w / 2, h / 2);
        outer.setFill(Color.web("#252a30"));
        outer.setStroke(Color.BLACK);
        outer.setStrokeWidth(3);

        Ellipse middle = new Ellipse(cx, cy, w * 0.34, h * 0.34);
        middle.setFill(Color.web("#515963"));
        middle.setStroke(Color.web("#171a1e"));
        middle.setStrokeWidth(2);

        Ellipse center = new Ellipse(cx, cy, w * 0.13, h * 0.13);
        center.setFill(Color.web("#aeb5bb"));
        center.setStroke(Color.web("#24282c"));
        center.setStrokeWidth(2);

        node.getChildren().addAll(shadow, outer, middle, center);

        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(i * 90);

            Circle mark = new Circle(
                    cx + Math.cos(angle) * w * 0.36,
                    cy + Math.sin(angle) * h * 0.36,
                    Math.max(2, w * 0.045)
            );

            mark.setFill(Color.web("#e0a52f"));
            node.getChildren().add(mark);
        }
    }

    private void drawBoost(TrackObject obj) {

        double x = obj.getX();
        double y = obj.getY();
        double w = obj.getWidth();
        double h = obj.getHeight();

        Rectangle shadow = new Rectangle(x + 3, y + 4, w, h);
        shadow.setArcWidth(10);
        shadow.setArcHeight(10);
        shadow.setFill(Color.rgb(0, 0, 0, 0.3));

        Rectangle border = new Rectangle(x, y, w, h);
        border.setArcWidth(10);
        border.setArcHeight(10);
        border.setFill(Color.web("#087b43"));
        border.setStroke(Color.web("#064d2b"));
        border.setStrokeWidth(2);

        Rectangle pad = new Rectangle(
                x + w * 0.08, y + h * 0.08,
                w * 0.84, h * 0.84
        );
        pad.setArcWidth(7);
        pad.setArcHeight(7);
        pad.setFill(Color.web("#20d875"));

        node.getChildren().addAll(shadow, border, pad);

        for (int i = 0; i < 3; i++) {
            double startX = x + w * (0.20 + i * 0.27);

            Polygon arrow = new Polygon(
                    startX, y + h * 0.28,
                    startX + w * 0.16, y + h * 0.50,
                    startX, y + h * 0.72,
                    startX + w * 0.055, y + h * 0.50
            );

            arrow.setFill(Color.WHITE);
            arrow.setStroke(Color.web("#087b43"));
            arrow.setStrokeWidth(0.8);

            node.getChildren().add(arrow);
        }

        Line top = new Line(
                x + w * 0.12, y + h * 0.10,
                x + w * 0.88, y + h * 0.10
        );

        top.setStroke(Color.rgb(255, 255, 255, 0.6));
        top.setStrokeWidth(1.5);

        node.getChildren().add(top);
    }

    private void drawOilSpill(TrackObject obj) {

        double x = obj.getX();
        double y = obj.getY();
        double w = obj.getWidth();
        double h = obj.getHeight();

        double cx = x + w / 2;
        double cy = y + h / 2;

        Ellipse shadow = new Ellipse(cx + 3, cy + 4, w / 2, h / 2);
        shadow.setFill(Color.rgb(0, 0, 0, 0.25));

        Ellipse puddle = new Ellipse(cx, cy, w * 0.48, h * 0.44);
        puddle.setFill(Color.web("#11151c"));
        puddle.setStroke(Color.web("#050608"));
        puddle.setStrokeWidth(2);

        Ellipse inner = new Ellipse(
                cx - w * 0.06, cy + h * 0.04,
                w * 0.30, h * 0.25
        );
        inner.setFill(Color.web("#242c3a"));

        Ellipse shine1 = new Ellipse(
                cx - w * 0.15, cy - h * 0.13,
                w * 0.13, h * 0.055
        );
        shine1.setFill(Color.rgb(150, 190, 220, 0.65));

        Ellipse shine2 = new Ellipse(
                cx + w * 0.15, cy + h * 0.12,
                w * 0.09, h * 0.04
        );
        shine2.setFill(Color.rgb(100, 140, 180, 0.5));

        node.getChildren().addAll(
                shadow, puddle, inner, shine1, shine2
        );
    }
}