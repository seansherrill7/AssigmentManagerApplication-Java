package com.example.manager;

import java.io.Serial;
import java.io.Serializable;

public class AssignedList implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Assigned[] assigneds;
    private int length;

    public AssignedList(Assigned a) {
        length = 1;
        assigneds = new Assigned[length];
        assigneds[0] = a;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("AssignedList{length=" + length + ", assigneds=[");
        for (Assigned assigned : assigneds) {
            sb.append(assigned.toString()).append(", ");
        }
        sb.append("]}");
        return sb.toString();
    }

    public void addAssigned(Assigned a) {
        int insertIndex = 0;

        // Find the correct insertion index based on Subject order
        while (insertIndex < length && assigneds[insertIndex].getSubject().ordinal() < a.getSubject().ordinal()) {
            insertIndex++;
        }

        // Expand the array
        Assigned[] newAssigneds = new Assigned[length + 1];

        // Copy elements before insertIndex
        System.arraycopy(assigneds, 0, newAssigneds, 0, insertIndex);

        // Insert new Assigned
        newAssigneds[insertIndex] = a;

        // Copy remaining elements after insertIndex
        System.arraycopy(assigneds, insertIndex, newAssigneds, insertIndex + 1, length - insertIndex);

        // Update references
        assigneds = newAssigneds;
        length++;
    }

    public void removeAssigned(Assigned a) {
        int removeIndex = -1;

        // Find the index of the element to remove
        for (int i = 0; i < length; i++) {
            if (assigneds[i].equals(a)) {
                removeIndex = i;
                break;
            }
        }

        // If not found, return without changes
        if (removeIndex == -1) {
            return;
        }

        // Create a new array with one less element
        Assigned[] newAssigneds = new Assigned[length - 1];

        // Copy elements before the removeIndex
        System.arraycopy(assigneds, 0, newAssigneds, 0, removeIndex);

        // Copy elements after the removeIndex
        System.arraycopy(assigneds, removeIndex + 1, newAssigneds, removeIndex, length - removeIndex - 1);

        // Update references
        assigneds = newAssigneds;
        length--;
    }

    public int getLength() {
        return length;
    }

    public Assigned[] getAssigneds() {
        return assigneds;
    }
}
