package com.example.manager;

import java.io.*;
import java.time.LocalDateTime;
import java.util.Arrays;

//RESPONSIBLE FOR SAVING AND LOADING LIST AT ANYTIME WITH NO PARAMETERS
public class TimeBasedList implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private boolean isGlobal;

    private LocalDateTime[] dueDateTimes;
    private AssignedList[] assigneds;
    private int length;

    // Global Instance: new TimeBasedList()
    public TimeBasedList() {
        loadFromFile();
        if (dueDateTimes == null) {
            dueDateTimes = new LocalDateTime[0];
            assigneds = new AssignedList[0];
            length = 0;
        }
        isGlobal = true;
    }

    // Local Instance: new TimeBasedList(new TimeBasedList())
    public TimeBasedList(TimeBasedList list) {
        this.dueDateTimes = list.dueDateTimes;
        this.assigneds = list.assigneds;
        this.length = list.length;
        this.isGlobal = false;
    }

    private void addAssigned(Assigned assigned, LocalDateTime dueDateTime) {
        int index = indexOfTimeIfExists(dueDateTime);

        if (index != -1) {
            // If it exists, add assigned to the corresponding AssignedList
            assigneds[index].addAssigned(assigned);
        } else {
            // Find the correct insertion index to keep dueDateTimes sorted
            int insertIndex = 0;
            while (insertIndex < length && dueDateTimes[insertIndex].isBefore(dueDateTime)) {
                insertIndex++;
            }

            // Expand arrays
            LocalDateTime[] newDueDateTimes = new LocalDateTime[length + 1];
            AssignedList[] newAssigneds = new AssignedList[length + 1];

            // Copy elements before insertIndex
            System.arraycopy(dueDateTimes, 0, newDueDateTimes, 0, insertIndex);
            System.arraycopy(assigneds, 0, newAssigneds, 0, insertIndex);

            // Insert new values
            newDueDateTimes[insertIndex] = dueDateTime;
            newAssigneds[insertIndex] = new AssignedList(assigned);

            // Copy elements after insertIndex
            System.arraycopy(dueDateTimes, insertIndex, newDueDateTimes, insertIndex + 1, length - insertIndex);
            System.arraycopy(assigneds, insertIndex, newAssigneds, insertIndex + 1, length - insertIndex);

            // Update references
            dueDateTimes = newDueDateTimes;
            assigneds = newAssigneds;
            length++;
        }

        // Save after modification
        saveIfNecessary();
    }

    public void removeAssigned(Assigned assigned, LocalDateTime dueDateTime) {
        int index = indexOfTimeIfExists(dueDateTime);

        if (index == -1) {
            return; // DueDateTime does not exist, nothing to remove
        }

        // Remove the Assigned object from the AssignedList at the found index
        assigneds[index].removeAssigned(assigned);

        // If the AssignedList is now empty, remove the entire entry
        if (assigneds[index].getLength() == 0) {
            LocalDateTime[] newDueDateTimes = new LocalDateTime[length - 1];
            AssignedList[] newAssigneds = new AssignedList[length - 1];

            // Copy elements before the removed index
            System.arraycopy(dueDateTimes, 0, newDueDateTimes, 0, index);
            System.arraycopy(assigneds, 0, newAssigneds, 0, index);

            // Copy elements after the removed index
            System.arraycopy(dueDateTimes, index + 1, newDueDateTimes, index, length - index - 1);
            System.arraycopy(assigneds, index + 1, newAssigneds, index, length - index - 1);

            // Update references
            dueDateTimes = newDueDateTimes;
            assigneds = newAssigneds;
            length--;
        }

        // Save the updated list if necessary
        saveIfNecessary();
    }

    public void overwrite(TimeBasedList newList, LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Invalid time range: 'from' must be before 'to'");
        }

        // Step 1: Remove existing entries within the given range
        int writeIndex = 0;
        for (int i = 0; i < length; i++) {
            if (dueDateTimes[i].isBefore(from) || dueDateTimes[i].isAfter(to)) {
                dueDateTimes[writeIndex] = dueDateTimes[i];
                assigneds[writeIndex] = assigneds[i];
                writeIndex++;
            }
        }

        // Resize arrays to remove old data
        length = writeIndex;
        dueDateTimes = Arrays.copyOf(dueDateTimes, length);
        assigneds = Arrays.copyOf(assigneds, length);

        // Step 2: Add entries from newList that fall within the range
        for (int i = 0; i < newList.getLength(); i++) {
            LocalDateTime newTime = newList.getDueDateTimes()[i];
            if (!newTime.isBefore(from) && !newTime.isAfter(to)) {
                for (Assigned assigned : newList.getAssigneds()[i].getAssigneds()) {
                    addAssigned(assigned, newTime); // Use existing addAssigned() method
                }
            }
        }

        // Save changes
        saveIfNecessary();
    }

    public void trim(LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            System.out.println("From: " + from + "    To: " + to);
            throw new IllegalArgumentException("Invalid time range: 'from' must be before 'to'");
        }

        int newLength = 0;

        // Count the number of elements within the range
        for (int i = 0; i < length; i++) {
            if (!dueDateTimes[i].isBefore(from) && !dueDateTimes[i].isAfter(to)) {
                newLength++;
            }
        }

        // If no elements are in the range, clear the lists
        if (newLength == 0) {
            dueDateTimes = new LocalDateTime[0];
            assigneds = new AssignedList[0];
            length = 0;
            saveIfNecessary();
            return;
        }

        // Create new trimmed arrays
        LocalDateTime[] newDueDateTimes = new LocalDateTime[newLength];
        AssignedList[] newAssigneds = new AssignedList[newLength];

        int newIndex = 0;
        for (int i = 0; i < length; i++) {
            if (!dueDateTimes[i].isBefore(from) && !dueDateTimes[i].isAfter(to)) {
                newDueDateTimes[newIndex] = dueDateTimes[i];
                newAssigneds[newIndex] = assigneds[i];
                newIndex++;
            }
        }

        // Update references
        dueDateTimes = newDueDateTimes;
        assigneds = newAssigneds;
        length = newLength;

        // Save the trimmed list
        saveIfNecessary();
    }

    public LocalDateTime[] getDueDateTimes() {
        return dueDateTimes;
    }

    public AssignedList[] getAssigneds() {
        return assigneds;
    }

    public int getLength() {
        return length;
    }

    public void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("timebasedlist.ser"))) {
            out.writeObject(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFromFile() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("timebasedlist.ser"))) {
            TimeBasedList loadedList = (TimeBasedList) in.readObject();
            this.dueDateTimes = loadedList.dueDateTimes;
            this.assigneds = loadedList.assigneds;
            this.length = loadedList.length;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No saved file found or failed to load. Initializing new TimeBasedList.");
            dueDateTimes = new LocalDateTime[0];
            assigneds = new AssignedList[0];
            length = 0;
        }
    }

    private void saveIfNecessary() {
        if (isGlobal) { saveToFile(); }
    }

    private int indexOfTimeIfExists(LocalDateTime dueDateTime) {
        for (int i = 0; i < length; i++) {
            if (dueDateTimes[i].equals(dueDateTime)) {
                return i;
            }
        }
        return -1;
    }
}