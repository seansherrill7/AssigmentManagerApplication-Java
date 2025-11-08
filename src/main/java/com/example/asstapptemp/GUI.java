package com.example.asstapptemp;

import com.example.manager.Priority;
import com.example.manager.Subject;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GUI {

    public final static double BORDER = 15.00;
    public final static double Y_CONTROLLER_HEIGHT = 50.00;
    public final static double CONTROL_BUTTONS_RADIUS = Y_CONTROLLER_HEIGHT / 2.00;
    public final static double WEEK_LINE_WIDTH = 3.00;
    public final static double MOVE_TO_OFF_SCREEN_BY = 25.0;
    public final static double WEEK_LINE_TRAIL_OFF = MOVE_TO_OFF_SCREEN_BY + BORDER;
    public final static double ANIMATION_LENGTH_SECONDS = 0.5;
    public final static String[] Y_LABEL_NAMES = {"12am", "2am | 10pm", "4am | 8pm", "6am | 6pm", "8am | 4pm", "10am | 2pm", "12pm"};
    public final static String[] X_LABEL_NAMES = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    public final static Font LABEL_FONT = new Font("Franklin Gothic Demi", 16);
    public final static Color TEXT_COLOR = Color.GRAY;


    //Ok this is gonna get fucking annoying

    private static Pane pane1, pane2;
    private static Scene mainScene, addAssignmentScene;
    private static LineButton prevWeek, addAssigned, nextWeek;
    private static AssignedButton[] subjectSelections;
    private static Label[] xLabels = new Label[7];
    private static Label[] yLabels = new Label[7];

    private static double w, h;
    private static double[] arcX, arcY;
    private static double arcRad;
    private static double weekSpaceX, weekSpaceY;
    private static double wsMinX, wsMaxX, wsMinY, wsMaxY;
    private static double xLabelMaxWidth;
    private static double westLabelSpaceWidth, northLabelSpaceHeight; //for "12am" -> "6am | 6pm" -> "12pm"  &  for "Sun" -> "Sat"
    private static Path pathLine;
    private static WeekLine weekLine;


    public GUI(double w, double h, Stage stage) {
        boot(w, h, stage);
    }

//    WHERE I LEFT OFF: Make the basics and concept of the animation class

    private void boot(double w, double h, Stage stage) {

//        I)	Calculate GUI info from code set starting width, height, font, and text
        styleFormatter();

//        II)	Set X & Set Y
        setW(w);
        setH(h);

//        III)	Stage/Pane
        pane1 = new Pane();

//        IV)	Text Labels
        buildXYLabels();

//        V)	Build Path
        weekLine = new WeekLine(arcX, arcY, 0);
        buildPathLine();

//        VI)	Main Scene
        mainScene = new Scene(pane1, w, h);
        stage.setScene(mainScene);
        stage.setTitle("WeekSpace");

//        VII)	Add Assignment Scene
//        buildAddAssignedScene();

//        VIII)	Build All Dots and Buttons
        buildLineButtons();

//        IX)	Disable then Set Dot Controls   //I'm thinking build another class for this clusterfuck

//        X)	Disable then Set Resize Listeners
        buildResizeListeners(); //Yyyyeah make this a Controls class

//        XI)	Enable Dot Controls and Resize Listeners

//        XII)	Show GUI
        stage.show();

//        XIII)	Play Boot Animation
        playBootAnimation();
    }

    private void setW(double newW) {
        w = newW;
        weekSpaceX = w - (GUI.BORDER * 3) - westLabelSpaceWidth;
        arcRad = weekSpaceX / 7.00 / 4.00;
        wsMinX = (GUI.BORDER * 2) + westLabelSpaceWidth;
        wsMaxX = w - GUI.BORDER;

        double[] arcs = new double[14];
        for (int i = 0; i < arcs.length; i++) {
            double val = wsMinX + ((weekSpaceX / 14) * i) + arcRad;
            arcs[i] = val;
        }
        arcX = arcs;
    }

    private void setH(double newH) {
        h = newH;
        weekSpaceY = h - (GUI.BORDER * 4) - northLabelSpaceHeight - GUI.Y_CONTROLLER_HEIGHT;
        wsMinY = (GUI.BORDER * 2) + northLabelSpaceHeight;
        wsMaxY = h - GUI.Y_CONTROLLER_HEIGHT - (GUI.BORDER * 2);

        double[] arcs = new double[2];
        arcs[0] = wsMinY + arcRad;
        arcs[1] = w - (w - wsMaxY + arcRad);
        arcY = arcs;
    }

    private void buildXYLabels() {
        for (int i = 0; i < 7; i++) {
            Label xlbl = new Label(X_LABEL_NAMES[i]);
            xlbl.setFont(LABEL_FONT);
            xlbl.setTextFill(TEXT_COLOR);
            xlbl.setMinHeight(northLabelSpaceHeight);
            xlbl.setMaxHeight(northLabelSpaceHeight);
            xlbl.setMinWidth(xLabelMaxWidth);
            xlbl.setMaxWidth(xLabelMaxWidth);
            xlbl.setAlignment(Pos.CENTER);
            xlbl.setLayoutY(BORDER);
            xlbl.setLayoutX(arcX[(i * 2 + 1)] - arcRad - (xLabelMaxWidth / 2.00));
            xLabels[i] = xlbl;
            pane1.getChildren().add(xLabels[i]);

            Label ylbl = new Label(Y_LABEL_NAMES[i]);
            ylbl.setFont(LABEL_FONT);
            ylbl.setTextFill(TEXT_COLOR);
            ylbl.setMinHeight(northLabelSpaceHeight);
            ylbl.setMaxHeight(northLabelSpaceHeight);
            ylbl.setMinWidth(westLabelSpaceWidth);
            ylbl.setMaxWidth(westLabelSpaceWidth);
            ylbl.setAlignment(Pos.CENTER);
            ylbl.setLayoutX(BORDER);
            ylbl.setLayoutY(wsMinY + (weekSpaceY / 6.1) * (double)i - (northLabelSpaceHeight / 2.00));
            yLabels[i] = ylbl;
            pane1.getChildren().add(yLabels[i]);
        }
    }   //KEEP SO FAR

    private void moveXLabels() {
        for (int i = 0; i < 7; i++) {
            xLabels[i].setLayoutX(arcX[(i * 2 + 1)] - arcRad - (xLabelMaxWidth / 2.00));
        }
    }   //KEEP SO FAR

    private void moveYLabels() {
        for (int i = 0; i < 7; i++) {
            yLabels[i].setLayoutY(wsMinY + (weekSpaceY / 6.1) * (double)i - (northLabelSpaceHeight / 2.00));
        }
    }   //KEEP SO FAR
    
    private void buildResizeListeners() {
        mainScene.widthProperty().addListener((obs, oldVal, newVal) -> {
            System.out.println("Window width changed: " + newVal);
            setW((double) newVal);
            moveXLabels();
            buildPath();
        });

        mainScene.heightProperty().addListener((obs, oldVal, newVal) -> {
            System.out.println("Window height changed: " + newVal);
            setH((double) newVal);
            moveYLabels();
            buildPath();
        });
    }   //KEEP SO FAR

    private void styleFormatter() {
        //setWestLabelSpaceWidth
        double largestX = -1.0;
        double largestY = -1.0;
        Text text;
        for (int i = 0; i < 7; i++) {
            text = new Text(GUI.Y_LABEL_NAMES[i]);
            text.setFont(GUI.LABEL_FONT);
            double textWidthX = text.getBoundsInLocal().getWidth();
            if (textWidthX > largestX) {
                largestX = textWidthX;
            }
            westLabelSpaceWidth = largestX;

            text = new Text(GUI.X_LABEL_NAMES[i]);
            text.setFont(GUI.LABEL_FONT);
            double textWidthY = text.getBoundsInLocal().getWidth();
            if (textWidthY > largestY) {
                largestY = textWidthY;
            }
            xLabelMaxWidth = largestY;
        }
        //setNorthLabelSpaceHeight
        text = new Text(GUI.X_LABEL_NAMES[0]);
        text.setFont(GUI.LABEL_FONT);
        northLabelSpaceHeight = text.getBoundsInLocal().getHeight();
    }

    private void buildPathLine() {
        pathLine = new Path();
        pathLine.setStroke(Color.LIGHTGRAY);
        pathLine.setStrokeWidth(GUI.WEEK_LINE_WIDTH);
        pathLine.setFill(null);
        buildPath();
        pane1.getChildren().add(pathLine);
    }

    public void buildPath() {
        pathLine.getElements().clear();
        pathLine.getElements().add(new MoveTo(w + GUI.MOVE_TO_OFF_SCREEN_BY, wsMaxY));
        pathLine.getElements().add(new LineTo(wsMaxX, wsMaxY));

        for (int p = 13; p >= 0; p--) {
            ArcTo arcTo = new ArcTo();
            arcTo.setRadiusX(arcRad);
            arcTo.setRadiusY(arcRad);
            arcTo.setX(arcX[p]);

            if (p % 2 != 0) { // Odd indices: clockwise arc, start from arcY[1]
                arcTo.setY(arcY[1]);
                arcTo.setSweepFlag(true); // CLOCKWISE
                pathLine.getElements().add(arcTo);
                pathLine.getElements().add(new LineTo(arcX[p], arcY[0]));
            } else { // Even indices: counterclockwise arc, start from arcY[0]
                arcTo.setY(arcY[0]);
                arcTo.setSweepFlag(false); // COUNTERCLOCKWISE
                pathLine.getElements().add(arcTo);
                pathLine.getElements().add(new LineTo(arcX[p], arcY[1]));
            }
        }

        // Final arc to wsMinX, wsMaxY
        ArcTo finalArc = new ArcTo();
        finalArc.setRadiusX(arcRad);
        finalArc.setRadiusY(arcRad);
        finalArc.setX(wsMinX);
        finalArc.setY(wsMaxY);
        finalArc.setLargeArcFlag(false);
        finalArc.setSweepFlag(true); // CLOCKWISE
        pathLine.getElements().add(finalArc);
    }
    
    private void buildLineButtons() {
        prevWeek = new LineButton("<", LineButton.RADIUS_DEFAULT);
        prevWeek.setLayoutX(BORDER);
        prevWeek.setLayoutY(h + 5.00);    //position before boot animations
        addAssigned = new LineButton("+", LineButton.RADIUS_DEFAULT);
        addAssigned.setLayoutX((w / 2.00) - CONTROL_BUTTONS_RADIUS);
        addAssigned.setLayoutY(h + 5.00);    //position before boot animations
        nextWeek = new LineButton(">", LineButton.RADIUS_DEFAULT);
        nextWeek.setLayoutX(w - BORDER - Y_CONTROLLER_HEIGHT);
        nextWeek.setLayoutY(h + 5.00);    //position before boot animations
        pane1.getChildren().addAll(prevWeek, addAssigned, nextWeek);
    }

    private void buildAddAssignedScene() {
        pane2 = new Pane();
        addAssignmentScene = new Scene(pane2, w, h);

        // x(# of subjects) Assigned Buttons
        int subjectCount = Subject.values().length;
        subjectSelections = new AssignedButton[subjectCount];
        for (int i = 0; i < subjectCount; i++) {
            AssignedButton newSubject = new AssignedButton(Subject.values()[i], Priority.LOW);
            newSubject.setLayoutX(addAssigned.getLayoutX());
            newSubject.setLayoutY(addAssigned.getLayoutY());
        }

    }

    private void playBootAnimation() {
        TranslateTransition prevBoot = new TranslateTransition(Duration.seconds(ANIMATION_LENGTH_SECONDS), prevWeek);
        prevBoot.setByY(-(5.00 + BORDER + Y_CONTROLLER_HEIGHT));
        prevBoot.play();
        TranslateTransition addBoot = new TranslateTransition(Duration.seconds(ANIMATION_LENGTH_SECONDS), addAssigned);
        addBoot.setByY(-(5.00 + BORDER + Y_CONTROLLER_HEIGHT));
        addBoot.play();
        TranslateTransition nextBoot = new TranslateTransition(Duration.seconds(ANIMATION_LENGTH_SECONDS), nextWeek);
        nextBoot.setByY(-(5.00 + BORDER + Y_CONTROLLER_HEIGHT));
        nextBoot.play();
    }
}