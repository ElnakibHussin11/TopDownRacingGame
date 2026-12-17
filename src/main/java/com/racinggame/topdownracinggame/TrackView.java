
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
import javafx.scene.shape.FillRule;
import javafx.scene.text.Text;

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

    // Main track drawing
    private void drawTrack() {

        // Grass background
        Rectangle grass = new Rectangle(
                0, 0, Track.WIDTH, Track.HEIGHT
        );

        grass.setFill(Color.web("#287a35"));

        // Add subtle grass decoration
        layer.getChildren().add(grass);

        // Outer asphalt: center rectangle and two semicircular ends
        Rectangle roadMiddle = new Rectangle(
                300, 0, 800, 600
        );

        Circle leftTurn = new Circle(
                300, 300, 300
        );

        Circle rightTurn = new Circle(
                1100, 300, 300
        );

        roadMiddle.setFill(Color.web("#35393e"));
        leftTurn.setFill(Color.web("#35393e"));
        rightTurn.setFill(Color.web("#35393e"));

        layer.getChildren().addAll(
                roadMiddle,
                leftTurn,
                rightTurn
        );

        // Inner grass island
        Rectangle islandMiddle = new Rectangle(
                650, 150, 100, 300
        );

        Circle islandLeft = new Circle(
                650, 300, 150
        );

        Circle islandRight = new Circle(
                750, 300, 150
        );

        islandMiddle.setFill(Color.web("#287a35"));
        islandLeft.setFill(Color.web("#287a35"));
        islandRight.setFill(Color.web("#287a35"));

        layer.getChildren().addAll(
                islandMiddle,
                islandLeft,
                islandRight
        );

        // Inner island border
        drawOvalLine(
                650, 750, 300, 150,
                Color.WHITE, 5, false
        );

        // Red-and-white outer curbs
        drawOvalLine(
                300, 1100, 300, 292,
                Color.WHITE, 12, true
        );

        drawOvalLine(
                300, 1100, 300, 292,
                Color.web("#d93632"), 6, true
        );

        // Inner curb
        drawOvalLine(
                650, 750, 300, 157,
                Color.web("#d93632"), 10, true
        );

        // Outer white boundary
        drawOvalLine(
                300, 1100, 300, 297,
                Color.WHITE, 3, false
        );

        // Lane markings
        drawOvalLine(
                300, 1100, 300, 225,
                Color.WHITE, 3, true
        );

        drawOvalLine(
                300, 1100, 300, 75,
                Color.WHITE, 3, false
        );

        // Dashed center lines on the straight sections
        drawDashedStraightLines();

        // Grass decorations
        drawGrassDetails();
    }

    // Draw a horizontal oval / stadium-shaped path
    private void drawOvalLine(
            double startX,
            double endX,
            double centerY,
            double radius,
            Color color,
            double width,
            boolean dashed) {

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
        leftArc.setSweepFlag(true);

        path.getElements().add(leftArc);

        path.setFill(Color.TRANSPARENT);
        path.setStroke(color);
        path.setStrokeWidth(width);

        if (dashed) {
            path.getStrokeDashArray().addAll(25.0, 18.0);
        }

        layer.getChildren().add(path);
    }

    // Dashed lines on top and bottom straight sections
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

            layer.getChildren().addAll(
                    topLine,
                    bottomLine
            );
        }
    }

    // Decorative grass details
    private void drawGrassDetails() {

        for (int i = 0; i < 45; i++) {

            double x = 30 + (i * 31) % 1340;
            double y = 20 + (i * 47) % 560;

            // Avoid drawing decorations on the road
            if (x >= 0 && x <= 1400 &&
                y >= 0 && y <= 600) {

                double distance = ovalDistanceForDecoration(
                        x, y
                );

                if (distance > 305) {

                    Circle dot = new Circle(
                            x, y, 2
                    );

                    dot.setFill(Color.web("#398b43"));

                    layer.getChildren().add(dot);
                }
            }
        }
    }

    private double ovalDistanceForDecoration(
            double x, double y) {

        double nearestX = Math.max(
                300, Math.min(x, 1100)
        );

        double dx = x - nearestX;
        double dy = y - 300;

        return Math.sqrt(dx * dx + dy * dy);
    }

    // Start and finish checkerboard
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

    // Existing game objects: their appearance is unchanged for now.
    // Person 2 will improve their graphics.
    private void drawObjects(Track track) {

        for (TrackObject obj : track.getTrackObjects()) {

            if (obj instanceof ObstacleObject) {

                Circle c = new Circle(
                        obj.getX() + obj.getWidth() / 2,
                        obj.getY() + obj.getHeight() / 2,
                        obj.getWidth() / 2,
                        Color.DARKSLATEGRAY
                );

                c.setStroke(Color.BLACK);
                c.setStrokeWidth(2);

                layer.getChildren().add(c);

            } else if (obj instanceof BoostObject) {

                Rectangle r = new Rectangle(
                        obj.getX(),
                        obj.getY(),
                        obj.getWidth(),
                        obj.getHeight()
                );

                r.setFill(Color.GOLD);

                layer.getChildren().add(r);

            } else if (obj instanceof OilSpillObject) {

                Circle c = new Circle(
                        obj.getX() + obj.getWidth() / 2,
                        obj.getY() + obj.getHeight() / 2,
                        obj.getWidth() / 2,
                        Color.web("#1a1a1a")
                );

                layer.getChildren().add(c);
            }
        }
    }
}
