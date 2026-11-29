/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.racinggame.topdownracinggame;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;

public class TrackView {
    private final Pane layer = new Pane();

    public TrackView(Track track) {
        drawTrack();
        drawStartFinishLine(track.getFinishLine());
        drawObjects(track);
        
       
//        drawCheckpointsDebug(track.getCheckpoints());
    }

    public Pane getNode() { return layer; }

    private void drawTrack() {
        Rectangle grass = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        grass.setFill(Color.web("#2e8b57"));
        
        Rectangle road = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        road.setFill(Color.web("#555555"));

        double centerX = (Track.INNER_LEFT + Track.INNER_RIGHT) / 2.0;
        double centerY = (Track.INNER_TOP + Track.INNER_BOTTOM) / 2.0;
        double radius = (Track.INNER_RIGHT - Track.INNER_LEFT) / 2.0;

        Circle innerIsland = new Circle(centerX, centerY, radius);
        innerIsland.setFill(Color.web("#2e8b57"));
        innerIsland.setStroke(Color.WHITE);
        innerIsland.setStrokeWidth(4);

        Rectangle outerBorder = new Rectangle(0, 0, Track.WIDTH, Track.HEIGHT);
        outerBorder.setFill(Color.TRANSPARENT);
        outerBorder.setStroke(Color.web("#d9534f"));
        outerBorder.setStrokeWidth(6);

        layer.getChildren().addAll(grass, road, innerIsland, outerBorder);
        
        drawDashedCenterLines();
    }

    private void drawDashedCenterLines() {
        double midX = (Track.INNER_LEFT + Track.INNER_RIGHT) / 2;
        double midY = (Track.INNER_TOP + Track.INNER_BOTTOM) / 2;
        
        for (double x = 20; x < Track.WIDTH; x += 60) {
            if (x > Track.INNER_LEFT - 50 && x < Track.INNER_RIGHT + 50) continue;
            Line line = new Line(x, midY, x + 30, midY);
            line.setStroke(Color.WHITE); line.setStrokeWidth(2); line.setStrokeLineCap(StrokeLineCap.BUTT);
            layer.getChildren().add(line);
        }
        
        for (double y = 20; y < Track.HEIGHT; y += 60) {
            if (y > Track.INNER_TOP - 50 && y < Track.INNER_BOTTOM + 50) continue;
            Line line = new Line(midX, y, midX, y + 30);
            line.setStroke(Color.WHITE); line.setStrokeWidth(2); line.setStrokeLineCap(StrokeLineCap.BUTT);
            layer.getChildren().add(line);
        }
    }

    private void drawStartFinishLine(Checkpoint finish) {
        double sq = 15;
        for (int i = 0; i < finish.getWidth() / sq; i++) {
            for (int j = 0; j < finish.getHeight() / sq; j++) {
                Rectangle s = new Rectangle(finish.getX() + i * sq, finish.getY() + j * sq, sq, sq);
                s.setFill(((i + j) % 2 == 0) ? Color.WHITE : Color.BLACK);
                layer.getChildren().add(s);
            }
        }
    }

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
                Rectangle r = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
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

    private void drawCheckpointsDebug(java.util.List<Checkpoint> cps) {
        int index = 1;
        for (Checkpoint cp : cps) {
            Rectangle r = new Rectangle(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            r.setFill(Color.rgb(255, 0, 0, 0.4));
            r.setStroke(Color.RED);
            r.setStrokeWidth(2);
            
            Text text = new Text(cp.getX() + 5, cp.getY() + 20, String.valueOf(index));
            text.setFill(Color.WHITE);
            text.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
            
            layer.getChildren().addAll(r, text);
            index++;
        }
    }
}