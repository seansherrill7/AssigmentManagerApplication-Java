package com.example.manager;

public interface Assigned {
    String toString();
    String getName();
    Subject getSubject();
    int getEstimatedMins();
    Priority getPriority();
    int getPoints();

    void setName(String name);
    void setSubject(Subject subject);
    void setEstimatedMins(int mins);
    void setPriority();
    void setPoints(int points);
}
