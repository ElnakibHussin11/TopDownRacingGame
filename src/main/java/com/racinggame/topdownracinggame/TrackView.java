package com.racinggame.topdownracinggame;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.Path;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.FillRule;

public class TrackView {

    private final Pane layer = new Pane();

    public TrackView(Track track) {
        drawTrack();
        drawStartFinishLine(track.getFinishLine());
        drawObjects(track);
    }

    public Pane getNode() {
        return layer;
    }

    private void drawTrack() {

        double centerX = Track.WIDTH / 2.0;
        double centerY = Track.HEIGHT / 2.0;

        // Grass background
        Rectangle grass = new Rectangle(
                0, 0, Track.WIDTH, Track.HEIGHT
        );

        grass.setFill(Color.web("#287a35"));
        layer.getChildren().add(grass);

        // Outer asphalt
        Rectangle roadMiddle = new Rectangle(
                300, 0, 800, 600
        );

        Circle leftTurn = new Circle(300, centerY, 300);
        Circle rightTurn = new Circle(1100, centerY, 300);

        roadMiddle.setFill(Color.web("#35393e"));
        leftTurn.setFill(Color.web("#35393e"));
        rightTurn.setFill(Color.web("#35393e"));

        layer.getChildren().addAll(
                roadMiddle,
                leftTurn,
                rightTurn
        );

        // =====================================
        // LARGE HORIZONTAL GREEN ISLAND
        // =====================================

        double islandStartX = 300;
        double islandEndX = 1100;

        // Green island
        Path island = createStadiumShape(
                islandStartX, islandEndX, centerY, 69
        );

        island.setFill(Color.web("#287a35"));
        island.setStroke(Color.TRANSPARENT);

        layer.getChildren().add(island);

        // White island border
        Path whiteBorder = createStadiumShape(
                islandStartX, islandEndX, centerY, 75
        );

        whiteBorder.setFill(Color.TRANSPARENT);
        whiteBorder.setStroke(Color.WHITE);
        whiteBorder.setStrokeWidth(5);

        layer.getChildren().add(whiteBorder);

        // Red island curb
        Path redCurb = createStadiumShape(
                islandStartX, islandEndX, centerY, 83
        );

        redCurb.setFill(Color.TRANSPARENT);
        redCurb.setStroke(Color.web("#d93632"));
        redCurb.setStrokeWidth(7);
        redCurb.getStrokeDashArray().addAll(20.0, 12.0);

        layer.getChildren().add(redCurb);

        // =====================================
        // OUTER CURBS AND ROAD MARKINGS
        // =====================================

        drawOvalLine(
                300, 1100, centerY, 292,
                Color.WHITE, 12, true
        );

        drawOvalLine(
                300, 1100, centerY, 292,
                Color.web("#d93632"), 6, true
        );

        drawOvalLine(
                300, 1100, centerY, 297,
                Color.WHITE, 3, false
        );

        drawOvalLine(
                300, 1100, centerY, 225,
                Color.WHITE, 3, true
        );

        // Dashed center lines
        drawDashedStraightLines();

        // Grass decorations
        drawGrassDetails();
    }

    // Create a horizontal stadium shape
    private Path createStadiumShape(
            double startX,
            double endX,
            double centerY,
            double radius
    ) {

        Path path = new Path();

        path.setFillRule(FillRule.NON_ZERO);

        path.getElements().add(
                new MoveTo(startX, centerY - radius)
        );

        path.getElements().add(
                new LineTo(endX, centerY - radius)
        );

        ArcTo rightArc = new ArcTo();

        rightArc.setX(endX);
        rightArc.setY(centerY + radius);
        rightArc.setRadiusX(radius);
        rightArc.setRadiusY(radius);
        rightArc.setLargeArcFlag(false);
        rightArc.setSweepFlag(true);

        path.getElements().add(rightArc);

        path.getElements().add(
                new LineTo(startX, centerY + radius)
        );

        ArcTo leftArc = new ArcTo();

        leftArc.setX(startX);
        leftArc.setY(centerY - radius);
        leftArc.setRadiusX(radius);
        leftArc.setRadiusY(radius);
        leftArc.setLargeArcFlag(false);
        leftArc.setSweepFlag(true);

        path.getElements().add(leftArc);

        path.getElements().add(new ClosePath());

        return path;
    }

    private void drawOvalLine(
            double startX,
            double endX,
            double centerY,
            double radius,
            Color color,
            double width,
            boolean dashed
    ) {

        Path path = createStadiumShape(
                startX, endX, centerY, radius
        );

        path.setFill(Color.TRANSPARENT);
        path.setStroke(color);
        path.setStrokeWidth(width);

        if (dashed) {
            path.getStrokeDashArray().addAll(25.0, 18.0);
        }

        layer.getChildren().add(path);
    }

    private void drawDashedStraightLines() {

        for (double x = 380; x < 1050; x += 65) {

            Line topLine = new Line(
                    x, 150, x + 30, 150
            );

            topLine.setStroke(Color.WHITE);
            topLine.setStrokeWidth(2);
            topLine.setStrokeLineCap(StrokeLineCap.BUTT);

            Line bottomLine = new Line(
                    x, 450, x + 30, 450
            );

            bottomLine.setStroke(Color.WHITE);
            bottomLine.setStrokeWidth(2);
            bottomLine.setStrokeLineCap(StrokeLineCap.BUTT);

            layer.getChildren().addAll(topLine, bottomLine);
        }
    }

    private void drawGrassDetails() {

        for (int i = 0; i < 45; i++) {

            double x = 30 + (i * 31) % 1340;
            double y = 20 + (i * 47) % 560;

            double distance = ovalDistanceForDecoration(x, y);

            if (distance > 305) {

                Circle dot = new Circle(x, y, 2);
                dot.setFill(Color.web("#398b43"));

                layer.getChildren().add(dot);
            }
        }
    }

    private double ovalDistanceForDecoration(
            double x,
            double y
    ) {

        double nearestX = Math.max(
                300, Math.min(x, 1100)
        );

        double dx = x - nearestX;
        double dy = y - 300;

        return Math.sqrt(dx * dx + dy * dy);
    }

    private void drawStartFinishLine(Checkpoint finish) {

        double sq = 15;

        for (int i = 0; i < finish.getWidth() / sq; i++) {

            for (int j = 0; j < finish.getHeight() / sq; j++) {

                Rectangle square = new Rectangle(
                        finish.getX() + i * sq,
                        finish.getY() + j * sq,
                        sq,
                        sq
                );

                square.setFill(
                        ((i + j) % 2 == 0)
                                ? Color.WHITE
                                : Color.BLACK
                );

                layer.getChildren().add(square);
            }
        }
    }

    private void drawObjects(Track track) {

        for (TrackObject obj : track.getTrackObjects()) {

            TrackObjectView objectView =
                    new TrackObjectView(obj);

            layer.getChildren().add(objectView.getNode());
        }
    }
}