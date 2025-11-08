package com.example.asstapptemp;

import com.example.manager.TimeBasedList;
import java.time.DayOfWeek;
import java.time.LocalDateTime;

public class WeekLine {


    private double arcRad;
    private double[] arcX, arcY;
    private double arc90, arc180, vLen;
    private double totalLength, target;
    private TimeBasedList focusWeek;

    public WeekLine(double[] arcX, double[] arcY, int weeksToAdd) {
        this.arcX = arcX;
        this.arcY = arcY;
        this.arcRad = arcX[1] - arcX[0];
        this.arc90 = (Math.PI / 2.0) * arcRad;
        this.arc180 = Math.PI * arcRad;
        this.vLen = arcY[0] - arcY[1];
        this.totalLength = 2 * arc90 + 13 * arc180 + 14 * vLen;
        setFocusWeek(weeksToAdd);
    }

    public void setFocusWeek(int weeksToAdd) {
        LocalDateTime timeInWeek = LocalDateTime.now().plusWeeks(weeksToAdd);
        LocalDateTime sunMin = timeInWeek.with(DayOfWeek.SUNDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime satMax = sunMin.plusDays(6).withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        focusWeek = new TimeBasedList(new TimeBasedList());
        focusWeek.trim(sunMin, satMax);
    }

    public double getPathX(double ratio) {
        if (ratio < 0.0 || ratio > 1.0) throw new IllegalArgumentException();

        double ratioPos = ratio * totalLength;
        double sliceWidth = (totalLength / 14.0);
        int arcXIndex = ((int) ratioPos / (int) sliceWidth);
        boolean isAscending = (arcXIndex % 2 == 1) ? true : false;
        double progressOnSlice = ratioPos % (sliceWidth);
        
        if (isOnVLen(ratio)) {
            double progressOnVLen = isAscending ? (-1.0 * progressOnSlice) - arc90 : progressOnSlice + arc90;
            return arcX[arcXIndex] + progressOnSlice;
        } else {
            double coordBeforeArc, arcPercent, coord;
            if (isAscending) {
                if (progressOnSlice <= arc90) { // Q4: Bottom Right Ascending
                    coordBeforeArc = arcRad * 2.0;
                    arcPercent = progressOnSlice / arc90;
                    coord = coordBeforeArc - (Math.sin((Math.PI / 2.0) * arcPercent) * arcRad);
                } else {                    // Q1: Top Left Ascending
                    coordBeforeArc = arcRad;
                    arcPercent = (progressOnSlice - vLen - arc90) / arc90;
                    coord = coordBeforeArc + (Math.cos((Math.PI / 2.0) * arcPercent) * arcRad) - arcRad;
                }
            } else {
                if (progressOnSlice <= arc90) { // Q2: Top Right Descending
                    coordBeforeArc = arcRad * 2.0;
                    arcPercent = progressOnSlice / arc90;
                    coord = coordBeforeArc - (Math.sin((Math.PI / 2.0) * arcPercent) * arcRad);
                } else {                     // Q3: Bottom Left Descending
                    coordBeforeArc = arcRad;
                    arcPercent = (progressOnSlice - vLen - arc90) / arc90;
                    coord = coordBeforeArc + (Math.cos((Math.PI / 2.0) * arcPercent) * arcRad) - arcRad;
                }
            }
            return coord;
        }
    }
    
    public double getPathY(double ratio) {
        if (ratio < 0.0 || ratio > 1.0) throw new IllegalArgumentException();

        double ratioPos = ratio * totalLength;
        double sliceWidth = (totalLength / 14.0);
        int arcXIndex = ((int) ratioPos / (int) sliceWidth);
        boolean isAscending = (arcXIndex % 2 == 1) ? true : false;
        int arcYIndex = isAscending ? 1 : 0;
        double progressOnSlice = ratioPos % (sliceWidth);

        if (isOnVLen(ratio)) {
            double progressOnVLen = isAscending ? (-1.0 * progressOnSlice) - arc90 : progressOnSlice + arc90;
            return arcY[arcYIndex] + progressOnSlice;
        } else {
            double coordBeforeArc, arcPercent, coord;
            if (isAscending) {
                if (progressOnSlice <= arc90) { // Q4: Bottom Right Ascending
                    coordBeforeArc = arcRad * 2 + vLen;
                    arcPercent = progressOnSlice / arc90;
                    coord = coordBeforeArc - ((1 - Math.cos((Math.PI / 2.0) * arcPercent)) * arcRad);
                } else {                    // Q1: Top Left Ascending
                    coordBeforeArc = arcRad;
                    arcPercent = (progressOnSlice - vLen - arc90) / arc90;
                    coord = coordBeforeArc - (Math.sin((Math.PI / 2.0) * arcPercent) * arcRad);
                }
            } else {
                if (progressOnSlice <= arc90) { // Q2: Top Right Descending
                    coordBeforeArc = 0;
                    arcPercent = progressOnSlice / arc90;
                    coord = coordBeforeArc + ((1 - Math.cos((Math.PI / 2.0) * arcPercent)) * arcRad);
                } else {                     // Q3: Bottom Left Descending
                    coordBeforeArc = arcRad + vLen;
                    arcPercent = (progressOnSlice - vLen - arc90) / arc90;
                    coord = coordBeforeArc + (Math.sin((Math.PI / 2.0) * arcPercent) * arcRad);
                }
            }
            return coord;
        }
    }

    public double getTailedPathX(double ratio) {
        double newTotalLength = totalLength + GUI.WEEK_LINE_TRAIL_OFF;
        double trailOffRatio = GUI.WEEK_LINE_TRAIL_OFF / newTotalLength;

        if (ratio <= trailOffRatio) {
            return arcX[13] + arcRad + GUI.WEEK_LINE_TRAIL_OFF - (ratio * newTotalLength);
        } else {
            double untailedRatio = ratio - trailOffRatio;
            return getPathX(untailedRatio);
        }
    }

    public double getTailedPathY(double ratio) {
        double newTotalLength = totalLength + GUI.WEEK_LINE_TRAIL_OFF;
        double trailOffRatio = GUI.WEEK_LINE_TRAIL_OFF / newTotalLength;

        if (ratio <= trailOffRatio) {
            return arcY[1] + arcRad;
        } else {
            double untailedRatio = ratio - trailOffRatio;
            return getPathY(untailedRatio);
        }
    }

    public static double getRatio(LocalDateTime dueDateTime) {
        // Find the start of the week (Sunday 00:00:00.000)
        LocalDateTime weekStart = dueDateTime.with(DayOfWeek.SUNDAY)
                .withHour(0).withMinute(0).withSecond(0).withNano(0);

        // Find the end of the week (Saturday 23:59:59.999)
        LocalDateTime weekEnd = dueDateTime.with(DayOfWeek.SATURDAY)
                .withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        // Convert to epoch milliseconds for precision
        long startMillis = weekStart.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long endMillis = weekEnd.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long dueMillis = dueDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

        // Compute the ratio as the progress between start and end of the week
        return (double) (dueMillis - startMillis) / (endMillis - startMillis);
    }

    private boolean isOnVLen(double ratio) {
        double ratioLength = ratio * totalLength;
        double sum = arc90;
        while (sum < totalLength) {
            if (ratioLength > sum && ratioLength < sum + vLen) {
                return true;
            }
            sum += arc180;
        }
        return false;
    }
}
