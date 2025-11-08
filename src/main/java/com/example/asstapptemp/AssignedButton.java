package com.example.asstapptemp;

import com.example.manager.Priority;
import javafx.animation.PathTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.control.Label;
import javafx.scene.shape.Path;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import com.example.manager.Subject;

public class AssignedButton extends Pane {

    private Circle circle;
    private Label topLabel;
    private Label bottomLabel;
    private Path enterPath, exitPath;

    private double radius;

    public static final double RADIUS_DEFAULT = 10.0;
    public final static Font LABEL_FONT = new Font("Franklin Gothic Demi", 16);

    public AssignedButton(Subject subject, Priority priority) {
        circle = new Circle();

        setRadius(RADIUS_DEFAULT * priority.getRadiusMultiplier());
        topLabel = new Label(subject.getClassName());
        bottomLabel = new Label(subject.getFieldID());
        buildLabel();
        setFill(subject.getColor());

        getChildren().addAll(circle, topLabel, bottomLabel);
    }


    public double getRadius() {
        return radius;
    }

    public Path getEnterPath() {
        return enterPath;
    }

    public Path getExitPath() {
        return exitPath;
    }

    public void setEnterPath(Path p) {
        enterPath = p;
    }

    public void setExitPath(Path p) {
        exitPath = p;
    }

    private void setRadius(double r) {
        radius = r;
        circle.setCenterX(r);
        circle.setCenterY(r);
        circle.setRadius(r);
    }

    private void setFill(Color c) {
        circle.setFill(c);
        Color givenColor = c;
        double hue = givenColor.getHue();
        double saturation = givenColor.getSaturation();
        double brightness = givenColor.getBrightness() * 0.8;
        Color darkerColor = Color.hsb(hue, saturation, brightness);
        topLabel.setTextFill(darkerColor);
        bottomLabel.setTextFill(darkerColor);
    }

    private void buildLabel() {
        topLabel.setFont(LABEL_FONT);
        topLabel.setWrapText(true);
        topLabel.setLayoutX(radius - topLabel.getWidth() / 2.00);
        topLabel.setLayoutY(radius - topLabel.getHeight());

        bottomLabel.setFont(LABEL_FONT);
        bottomLabel.setWrapText(true);
        bottomLabel.setLayoutX(radius - bottomLabel.getWidth() / 2.00);
        bottomLabel.setLayoutY(radius);
    }
}
