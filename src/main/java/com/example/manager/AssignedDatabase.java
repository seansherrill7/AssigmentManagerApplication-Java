//package com.example.manager;
//
//import java.io.Serial;
//import java.io.Serializable;
//import java.time.DayOfWeek;
//import java.time.Duration;
//import java.time.LocalDateTime;
//
//public class AssignedDatabase implements Serializable {
//
//    @Serial
//    private static final long serialVersionUID = 1L;
//
//    private Assigned[] assigneds;
//    private int totLength;
//
//    public AssignedDatabase(Assigned a) {
//        totLength = 1;
//        assigneds = new Assigned[totLength];
//        assigneds[0] = a;
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder("AssignedDatabase{length=" + totLength + ", assigneds=[");
//        for (Assigned assigned : assigneds) {
//            sb.append(assigned.toString()).append(", ");
//        }
//        sb.append("]}");
//        return sb.toString();
//    }
//
//    public int getTotLength() {
//        return totLength;
//    }
//
//    public void addAssigned(Assigned a) {
//        if (totLength == 0) {
//            assigneds = new Assigned[1];
//            assigneds[0] = a;
//        } else {
//            Assigned[] arr = new Assigned[totLength + 1];
//            arr[0] = a;
//            System.arraycopy(assigneds, 0, arr, 1, totLength);
//            assigneds = arr;
//            assigneds = getSortedByTime();
//        }
//        totLength++;
//    }
//
//    public void removeAssigned(Assigned a) {
//        if (totLength == 1) {
//            assigneds = new Assigned[0];
//            totLength--;
//        } else if (totLength > 1) {
//            Assigned[] arr = new Assigned[totLength - 1];
//            System.arraycopy(assigneds, 1, arr, 0, totLength);
//            totLength--;
//        }
//    }
//
//    public void setAssigned(Assigned newAss, Assigned destAss) {
//        for (int i = 0; i < totLength; i++) {
//            if (assigneds[i] == destAss) {
//                assigneds[i] = newAss;
//                i = totLength;
//            }
//        }
//    }
//
//    public Assigned getNextInTime() {
//        LocalDateTime now = LocalDateTime.now();
//        Duration shortestDuration = null;
//        Assigned closestNextAssigned = null;
//
//        for (Assigned assigned : assigneds) {
//            if (assigned.getDueDateTime().isAfter(now)) {
//                Duration duration = Duration.between(now, assigned.getDueDateTime());
//
//                if (shortestDuration == null || duration.compareTo(shortestDuration) < 0) {
//                    shortestDuration = duration;
//                    closestNextAssigned = assigned;
//                }
//            }
//        }
//
//        return closestNextAssigned;
//    }
//
//    public Assigned getNextInTime(Assigned from) {
//        Duration shortestDuration = null;
//        Assigned closestNextAssigned = null;
//
//        for (Assigned assigned : assigneds) {
//            if (assigned.getDueDateTime().isAfter(from.getDueDateTime())) {
//                Duration duration = Duration.between(from.getDueDateTime(), assigned.getDueDateTime());
//
//                if (shortestDuration == null || duration.compareTo(shortestDuration) < 0) {
//                    shortestDuration = duration;
//                    closestNextAssigned = assigned;
//                }
//            }
//        }
//
//        return closestNextAssigned;
//    }
//
//    public Assigned[] getSortedByTime() {
//        Assigned[] arr = new Assigned[totLength];
//        arr[0] = getEarliestAssigned();
//        for (int i = 1; i < totLength - 1; i++) {
//            arr[i] = getNextInTime(arr[i - 1]);
//        }
//        return arr;
//    }
//
//    public Assigned getEarliestAssigned() {
//        if (assigneds == null || totLength == 0) {
//            return null; // Return null if the array is empty or null
//        }
//
//        Assigned earliestAssigned = assigneds[0];
//
//        for (Assigned assigned : assigneds) {
//            if (assigned.getDueDateTime().isBefore(earliestAssigned.getDueDateTime())) {
//                earliestAssigned = assigned;
//            }
//        }
//
//        return earliestAssigned;
//    }
//
//    public Assigned getAssigned(int i) {
//        return assigneds[i];
//    }
//
//    public Assigned[] buildFocusWeek(int weeksToAdd) {
//        LocalDateTime timeInWeek = LocalDateTime.now().plusWeeks(weeksToAdd);
//        LocalDateTime sunMin = timeInWeek.with(DayOfWeek.SUNDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
//        LocalDateTime satMax = timeInWeek.with(DayOfWeek.SATURDAY).withHour(23).withMinute(59).withSecond(59).withNano(999999999);
//
//        Assigned[] sortedByTime = getSortedByTime();
//
//        int iFirstAssignedInWeek = 0;
//        int focusWeekLength = 0;
//
//        for (int i = totLength - 1; i >= 0; i--) {
//            LocalDateTime assignedTime = sortedByTime[i].getDueDateTime();
//            if ((assignedTime.isAfter(sunMin) && assignedTime.isBefore(satMax)) || (assignedTime.equals(sunMin) && assignedTime.isBefore(timeInWeek))) {
//                focusWeekLength++;
//                iFirstAssignedInWeek = i;
//            }
//        }
//
//        Assigned[] focusWeek = new Assigned[focusWeekLength];
//        for (int i = 0; i < focusWeekLength; i++) {
//            focusWeek[i] = sortedByTime[iFirstAssignedInWeek + i];
//        }
//
//        return focusWeek;
//    }
//}
