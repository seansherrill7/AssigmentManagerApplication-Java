package com.example.manager;

import javafx.scene.paint.Color;

public enum Subject {

    //TO GET THE INDEX VALUE OF A SUBJECT (for example PGM_PBM): int index = Subject.PGM_PBM.ordinal();

    PGM_PBM("Program for Info Problems II", "IS", "305", Color.LIGHTPINK),
    DTA_STG("Intro to Data Storytelling", "IS", "357", Color.PALEGREEN),
    BCN_SOC("Blockchain and Society", "IS", "390", Color.LIGHTSKYBLUE),
    PVC_TCH("Privacy and Info Technology", "IS", "364", Color.MISTYROSE),
    USB_ITF("Design of Usable Interfaces",  "IS", "316", Color.PEACHPUFF);

    private final String className;
    private final String classField;
    private final String fieldID;
    private final Color color;

    //Private Constructor
    Subject(String className, String classField, String fieldID, Color color) {
        this.className = className;
        this.classField = classField;
        this.fieldID = fieldID;
        this.color = color;
    }

    //Getters
    public String getClassName() { return className; }
    public String getClassField() { return classField; }
    public String getFieldID() { return fieldID; }
    public Color getColor() { return color; }

}
