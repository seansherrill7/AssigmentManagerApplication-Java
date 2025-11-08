package com.example.manager;

import java.io.Serial;
import java.io.Serializable;

public class Assignment implements Assigned, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private Subject subject;
    private int estimatedMins;
    private int points;
    private Priority priority;


    public Assignment(String name, Subject subject, int estimatedMins, int points) {
        this.name = name;
        this.subject = subject;
        this.estimatedMins = estimatedMins;
        this.points = points;
        setPriority();
    }

    @Override
    public String toString() {
        return "Assignment{name='" + name + "', subject=" + subject + ", estimatedMins=" + estimatedMins + ", points=" + points + ", priority=" + priority + "}";
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Subject getSubject() {
        return subject;
    }

    @Override
    public int getEstimatedMins() {
        return estimatedMins;
    }

    @Override
    public Priority getPriority() {
        return priority;
    }

    @Override
    public int getPoints() {
        return points;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    @Override
    public void setEstimatedMins(int mins) {
        estimatedMins = mins;
    }

    @Override
    public void setPriority() {
        if (points < Priority.MEDIUM.getMinPoints() && estimatedMins < Priority.MEDIUM.getMinMins()) {
            priority = Priority.LOW;
        } else if (points < Priority.HIGH.getMinPoints() && estimatedMins < Priority.HIGH.getMinMins()) {
            priority = Priority.MEDIUM;
        } else {
            priority = Priority.HIGH;
        }
    }

    @Override
    public void setPoints(int points) {
        this.points = points;
    }
}
