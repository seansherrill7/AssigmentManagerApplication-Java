//package com.example.asstapptemp;
//
//import java.time.DayOfWeek;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import javafx.scene.paint.Color;
//import javafx.scene.paint.Paint;
//import javafx.scene.shape.ArcTo;
//import javafx.scene.shape.LineTo;
//import javafx.scene.shape.MoveTo;
//import javafx.scene.shape.Path;
//import javafx.scene.shape.PathElement;
//
//import com.example.manager.*;
//
//public class PathBuilder {
//    Path weekLine;
//    Path[] exitPaths;
//    Assigned[] focusWeek;
//    LocalDateTime startOfWeek;
//    double[] arcX;
//    double[] arcY;
//    int xIndex;
//    int yIndex;
//    double arcRad;
//    double straightAwayLength;
//    double straightAwayLengthRatio;
//    double bendLength;
//    double bendLengthRatio;
//    double circleLength;
//    double weekLength;
//    double numerator;
//    public static final double WEEK_DURATION = (double)Duration.ofDays(7L).toSeconds();
//    public static final int CHECKPOINT_SEGMENTS = 43;
//    public static final int NEW_CHECKPOINT_SEGMENTS = 28;
//    int checkPointIndex;
//    int assignedIndex;
//    double checkPointRatio;
//    double assignedRatio;
//    double previousCheckpointRatio;
//    boolean isArc;
//    boolean isFirstArc;
//    boolean isAscending;
//    boolean updateX;
//    int exitQueue;
//    double adjustedX;
//    double adjustedY;
//    double diff;
//
//    public PathBuilder(Assigned[] focusWeek, double[] arcX, double[] arcY) {
//        this.focusWeek = focusWeek;
//        this.exitPaths = new Path[focusWeek.length];
//        this.xIndex = arcX.length;
//        this.yIndex = 1;
//        this.arcRad = (arcX[1] - arcX[0]) / 2.0;
//        this.straightAwayLength = arcY[1] - arcY[0];
//        this.bendLength = this.arcRad * Math.PI;
//        this.circleLength = this.bendLength * 2.0;
//        this.weekLength = 7.0 * (2.0 * this.straightAwayLength + this.circleLength);
//        this.straightAwayLengthRatio = this.straightAwayLength / this.weekLength;
//        this.bendLengthRatio = this.bendLength / this.weekLength;
//        this.numerator = 0.0;
//        this.exitQueue = 0;
//        if (focusWeek != null && focusWeek.length != 0) {
//            this.setWeekLine();
//        } else {
//            this.oldSetWeekLine();
//        }
//
//    }
//
//    private void exitPathBuilder(boolean isNew) {
//        if (isNew) {
//            this.exitPaths[this.assignedIndex] = new Path(new PathElement[]{new MoveTo(this.adjustedX, this.adjustedY)});
//            ++this.exitQueue;
//        } else {
//            Object goTo;
//            if (this.isArc) {
//                ArcTo arcTo = new ArcTo();
//                arcTo.setRadiusX(this.arcRad);
//                arcTo.setRadiusY(this.arcRad);
//                arcTo.setLargeArcFlag(false);
//                arcTo.setSweepFlag(this.isFirstArc == this.isAscending);
//                double tippyTopOrNotWhateverFuckYou = this.isAscending ? 1.0 : -1.0;
//                double xEndpoint = this.isFirstArc ? this.arcX[this.xIndex] - this.arcRad : this.arcX[this.xIndex];
//                double yEndpoint = this.isFirstArc ? this.arcY[this.yIndex] + this.arcRad * tippyTopOrNotWhateverFuckYou : this.arcY[this.yIndex];
//                double angle = Math.toRadians(90.0 * this.diff);
//                double adjustedX = xEndpoint * Math.cos(angle);
//                double adjustedY = yEndpoint - yEndpoint * Math.sin(angle);
//                arcTo.setX(adjustedX);
//                arcTo.setY(adjustedY);
//                goTo = arcTo;
//            } else {
//                LineTo lineTo = new LineTo(this.arcX[this.xIndex], this.arcY[this.yIndex]);
//                goTo = lineTo;
//            }
//
//            for(int i = this.focusWeek.length - 1; i >= this.assignedIndex; --i) {
//                if (this.assignedIndex + this.exitQueue >= i) {
//                    --this.exitQueue;
//                }
//
//                this.exitPaths[i].getElements().add(goTo);
//            }
//        }
//
//    }
//
//    private void newSetWeekLine() {
//        this.beginWeekLine();
//        this.checkPointRatio = 1.0;
//        this.assignedRatio = 1.0;
//        this.checkPointIndex = 28;
//        this.assignedIndex = this.focusWeek.length - 1;
//        this.xIndex = 13;
//        this.yIndex = 1;
//        this.updateX = false;
//        this.startOfWeek = this.focusWeek[this.assignedIndex].getDueDateTime().with(DayOfWeek.SUNDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
//    }
//
//    private void setWeekLine() {
//        this.checkPointIndex = 43;
//        this.assignedIndex = this.focusWeek.length;
//        this.checkPointRatio = 1.0;
//        this.assignedRatio = 1.0;
//        this.startOfWeek = this.focusWeek[this.assignedIndex - 1].getDueDateTime().with(DayOfWeek.SUNDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
//        this.isArc = true;
//        this.isFirstArc = true;
//        this.isAscending = false;
//        this.beginWeekLine();
//
//        double ratioDifference;
//        for(; this.checkPointIndex + this.assignedIndex > 0; this.addToPath(ratioDifference)) {
//            ratioDifference = -1.0;
//            if (this.checkPointRatio >= this.assignedRatio) {
//                this.updateCheckpoint();
//            } else {
//                ratioDifference = this.previousCheckpointRatio - this.assignedRatio;
//                this.updateAssigned();
//            }
//        }
//
//    }
//
//    private void updateCheckpoint() {
//        double addVal;
//        if (this.isArc) {
//            if (this.isFirstArc) {
//                addVal = this.bendLength;
//                this.isFirstArc = false;
//                this.isAscending = !this.isAscending;
//                if (this.xIndex > 0) {
//                    --this.xIndex;
//                }
//            } else {
//                addVal = this.straightAwayLength;
//                this.isArc = false;
//            }
//        } else {
//            addVal = this.bendLength;
//            this.isArc = true;
//            this.isFirstArc = true;
//            if (this.yIndex == 0) {
//                this.yIndex = 1;
//            } else {
//                this.yIndex = 0;
//            }
//        }
//
//        this.numerator += addVal;
//        this.previousCheckpointRatio = this.checkPointRatio;
//        this.checkPointRatio = (this.weekLength - this.numerator) / this.weekLength;
//        --this.checkPointIndex;
//    }
//
//    private void updateAssigned() {
//        this.assignedRatio = (double)Duration.between(this.startOfWeek, this.focusWeek[--this.assignedIndex].getDueDateTime()).toSeconds() / WEEK_DURATION;
//    }
//
//    private void addToPath(double ratioDiff) {
//        Path tempPath = this.weekLine;
//        if (ratioDiff == -1.0) {
//            this.diff = (this.previousCheckpointRatio - this.checkPointRatio) * this.weekLength;
//        } else {
//            this.diff = ratioDiff * this.weekLength;
//        }
//
//        if (this.isArc) {
//            ArcTo arcTo = new ArcTo();
//            arcTo.setRadiusX(this.arcRad);
//            arcTo.setRadiusY(this.arcRad);
//            arcTo.setLargeArcFlag(false);
//            arcTo.setSweepFlag(this.isFirstArc == this.isAscending);
//            double tippyTopOrNotWhateverFuckYou = this.isAscending ? 1.0 : -1.0;
//            double xEndpoint = this.isFirstArc ? this.arcX[this.xIndex] - this.arcRad : this.arcX[this.xIndex];
//            double yEndpoint = this.isFirstArc ? this.arcY[this.yIndex] + this.arcRad * tippyTopOrNotWhateverFuckYou : this.arcY[this.yIndex];
//            double angle = Math.toRadians(90.0 * this.diff);
//            this.adjustedX = xEndpoint * Math.cos(angle);
//            this.adjustedY = yEndpoint - yEndpoint * Math.sin(angle);
//            arcTo.setX(this.adjustedX);
//            arcTo.setY(this.adjustedY);
//            tempPath.getElements().add(arcTo);
//        } else {
//            LineTo lineTo = new LineTo(this.arcX[this.xIndex], this.arcY[this.yIndex]);
//            tempPath.getElements().add(lineTo);
//        }
//
//        if (ratioDiff == -1.0) {
//            this.weekLine = tempPath;
//            this.exitPathBuilder(false);
//        } else {
//            this.focusWeek[this.assignedIndex].getButton().setEnterPath(tempPath);
//            this.exitPathBuilder(true);
//        }
//
//    }
//
//    private void beginWeekLine() {
//        this.weekLine = new Path();
//        this.weekLine.getElements().add(new MoveTo(this.arcX[13] + this.arcRad + 15.0 + 25.0, this.arcY[1] + this.arcRad));
//        this.weekLine.getElements().add(new LineTo(this.arcX[13] + this.arcRad, this.arcY[1] + this.arcRad));
//        this.weekLine.setStroke(Color.LIGHTGRAY);
//        this.weekLine.setStrokeWidth(3.0);
//        this.weekLine.setFill((Paint)null);
//    }
//
//    private void oldSetWeekLine() {
//        this.beginWeekLine();
//
//        for(int p = 13; p >= 0; --p) {
//            ArcTo arcTo = new ArcTo();
//            arcTo.setRadiusX(this.arcRad);
//            arcTo.setRadiusY(this.arcRad);
//            arcTo.setX(this.arcX[p]);
//            arcTo.setLargeArcFlag(false);
//            double lineToY;
//            if (p % 2 != 0) {
//                lineToY = this.arcY[0];
//                arcTo.setY(this.arcY[1]);
//                arcTo.setSweepFlag(true);
//            } else {
//                lineToY = this.arcY[1];
//                arcTo.setY(this.arcY[0]);
//                arcTo.setSweepFlag(false);
//            }
//
//            this.weekLine.getElements().add(arcTo);
//            this.weekLine.getElements().add(new LineTo(this.arcX[p], lineToY));
//        }
//
//        ArcTo arcTo = new ArcTo();
//        arcTo.setRadiusX(this.arcRad);
//        arcTo.setRadiusY(this.arcRad);
//        arcTo.setX(this.arcX[0] - this.arcRad);
//        arcTo.setY(this.arcY[1] + this.arcRad);
//        arcTo.setLargeArcFlag(false);
//        arcTo.setSweepFlag(true);
//        this.weekLine.getElements().add(arcTo);
//    }
//
//    public Path getWeekLine() {
//        return this.weekLine;
//    }
//
//    public Assigned[] getFocusWeek() {
//        return this.focusWeek;
//    }
//
//    public void buildPath_old() {
//        pathLine.getElements().clear();
//        pathLine.getElements().add(new MoveTo(w + GUI.MOVE_TO_OFF_SCREEN_BY, wsMaxY));
//        pathLine.getElements().add(new LineTo(wsMaxX, wsMaxY));
//        for (int p = 13; p >= 0; p--) {
//            if (p % 2 != 0) { //odd
//                ArcTo arcTo = new ArcTo();
//                arcTo.setRadiusX(arcRad);
//                arcTo.setRadiusY(arcRad);
//                arcTo.setX(arcX[p]);
//                arcTo.setY(arcY[1]);
//                arcTo.setLargeArcFlag(false);
//                arcTo.setSweepFlag(true);   //DRAWS ARC CLOCKWISE
//                pathLine.getElements().add(arcTo);
//                pathLine.getElements().add(new LineTo(arcX[p], arcY[0]));
//            } else { //even
//                ArcTo arcTo = new ArcTo();
//                arcTo.setRadiusX(arcRad);
//                arcTo.setRadiusY(arcRad);
//                arcTo.setX(arcX[p]);
//                arcTo.setY(arcY[0]);
//                arcTo.setLargeArcFlag(false);
//                arcTo.setSweepFlag(false);   //DRAWS ARC COUNTER-CLOCKWISE
//                pathLine.getElements().add(arcTo);
//                pathLine.getElements().add(new LineTo(arcX[p], arcY[1]));  // Safely accessing arcX[p - 1]
//            }
//        }
//        ArcTo arcTo = new ArcTo();
//        arcTo.setRadiusX(arcRad);
//        arcTo.setRadiusY(arcRad);
//        arcTo.setX(wsMinX);
//        arcTo.setY(wsMaxY);
//        arcTo.setLargeArcFlag(false);
//        arcTo.setSweepFlag(true);
//        pathLine.getElements().add(arcTo);
//    }
//}