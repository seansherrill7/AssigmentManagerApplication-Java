package com.example.asstapptemp;

import javafx.animation.RotateTransition;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;

public class LineButton extends Pane {

    public Circle circle;
    public Line line1;
    public Line line2;

    private double radius;
    private double subRadius;
    private int chIndex;
    private Color darkerColor;

    public static final double RADIUS_DEFAULT = GUI.CONTROL_BUTTONS_RADIUS;
    public static final Color DEFAULT_DOT_BUTTON_COLOR = Color.RED;

    private final char[] charOptions = {'+', 'x', '<', '>'};
    private final double SUB_RADIUS_RATIO = 3.00 / 5.00;
    private final double LINE_WIDTH = 4.0;

    public LineButton(String s, double r) {
        this.circle = new Circle();
        this.line1 = new Line();  // Initialize line1
        this.line2 = new Line();  // Initialize line2
        setChIndex(s);
        setRadius(r);
        setFill(DEFAULT_DOT_BUTTON_COLOR);
        getChildren().addAll(circle, line1, line2);
    }

    public void setRadius(double r) {
        radius = r;
        subRadius = r * SUB_RADIUS_RATIO;
        circle.setRadius(radius);
        circle.setCenterX(r);
        circle.setCenterY(r);
        setText(chIndex);
    }

    private void setRadius() {
        radius = RADIUS_DEFAULT;
        subRadius = RADIUS_DEFAULT * SUB_RADIUS_RATIO;
        circle.setRadius(radius);
        circle.setCenterX(RADIUS_DEFAULT);
        circle.setCenterY(RADIUS_DEFAULT);
    }

    public void setText(int s) {
        int ogIndex = chIndex;
        setChIndex(String.valueOf(charOptions[s]));

        // Apply rotation if necessary
        if (((ogIndex == 0) && (chIndex == 1)) || ((ogIndex == 1) && (chIndex == 0))) {
            RotateTransition rotateLine1 = new RotateTransition(Duration.seconds(2), line1);
            RotateTransition rotateLine2 = new RotateTransition(Duration.seconds(2), line2);
            rotateLine1.setByAngle(45);
            rotateLine1.setCycleCount(1);
            rotateLine2.setByAngle(45);
            rotateLine2.setCycleCount(1);
            rotateLine1.play();
            rotateLine2.play();
        } else {
            double translationX;
            double x1, y1, x2, y2;
            switch (chIndex) {
                case 0:
                    line1.setStartX(radius);
                    line1.setStartY(radius - subRadius);
                    line1.setEndX(radius);
                    line1.setEndY(radius + subRadius);

                    line2.setStartX(radius - subRadius);
                    line2.setStartY(radius);
                    line2.setEndX(radius + subRadius);
                    line2.setEndY(radius);
                    break;
                case 1:
                    line1.setStartX(radius - subRadius);
                    line1.setStartY(radius - subRadius);
                    line1.setEndX(radius + subRadius);
                    line1.setEndY(radius + subRadius);

                    line2.setStartX(radius + subRadius);
                    line2.setStartY(radius - subRadius);
                    line2.setEndX(radius - subRadius);
                    line2.setEndY(radius + subRadius);
                    break;
                case 2:
                    translationX = radius - (radius + subRadius * Math.cos(Math.toRadians(45)));
                    x1 = radius + subRadius * Math.cos(Math.toRadians(45)) + translationX + (subRadius / 4.00);
                    y1 = radius - subRadius * Math.sin(Math.toRadians(45));
                    x2 = radius + translationX + (subRadius / 4.00);
                    y2 = radius;
                    line1.setStartX(x1);
                    line1.setStartY(y1);
                    line1.setEndX(x2);
                    line1.setEndY(y2);

                    x1 = radius + subRadius * Math.cos(Math.toRadians(45)) + translationX + (subRadius / 4.00);
                    y1 = radius + subRadius * Math.sin(Math.toRadians(45));
                    line2.setStartX(x1);
                    line2.setStartY(y1);
                    line2.setEndX(x2);
                    line2.setEndY(y2);
                    break;
                case 3:
                    translationX = radius - (radius - subRadius * Math.cos(Math.toRadians(45)));
                    x1 = radius - subRadius * Math.cos(Math.toRadians(45)) + translationX - (subRadius / 4.00);
                    y1 = radius - subRadius * Math.sin(Math.toRadians(45));
                    x2 = radius + translationX - (subRadius / 4.00);
                    y2 = radius;
                    line1.setStartX(x1);
                    line1.setStartY(y1);
                    line1.setEndX(x2);
                    line1.setEndY(y2);

                    x1 = radius - subRadius * Math.cos(Math.toRadians(45)) + translationX - (subRadius / 4.00);
                    y1 = radius + subRadius * Math.sin(Math.toRadians(45));
                    line2.setStartX(x1);
                    line2.setStartY(y1);
                    line2.setEndX(x2);
                    line2.setEndY(y2);
                    break;
            }
        }
    }

    public void setFill(Color c) {
        line1.setStrokeWidth(LINE_WIDTH);
        line2.setStrokeWidth(LINE_WIDTH);
        circle.setFill(c);
        double hue = c.getHue();
        double saturation = c.getSaturation();
        double brightness = c.getBrightness() * 0.65;
        darkerColor = Color.hsb(hue, saturation, brightness);
        line1.setStroke(darkerColor);  // Correct method for color
        line2.setStroke(darkerColor);  // Correct method for color
    }

    private void setChIndex(String s) {
        for (int i = 0; i < charOptions.length; i++) {
            if (String.valueOf(charOptions[i]).equals(s)) {
                chIndex = i;
                break;
            }
        }
    }
}

