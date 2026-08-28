/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package org.openjfx._24279587_server;

import java.util.ArrayList;

public class ScheduleManager {
    private ArrayList<Lecture> lectures;

    public ScheduleManager() {
        lectures = new ArrayList<>();
    }

    public synchronized String addLecture(String day, String time, String room, String module) {
        for (Lecture l : lectures) {
            if (l.getDay().equalsIgnoreCase(day)
                    && l.getTime().equalsIgnoreCase(time)
                    && l.getRoom().equalsIgnoreCase(room)) {
                return "ERROR: Room clash. Room " + room + " is already occupied at " + day + " " + time;
            }

            if (l.getDay().equalsIgnoreCase(day)
                    && l.getTime().equalsIgnoreCase(time)) {
                return "ERROR: Course clash. Another lecture is already scheduled at " + day + " " + time;
            }
        }

        lectures.add(new Lecture(day, time, room, module));
        return "SUCCESS: Lecture added -> " + module + " on " + day + " at " + time + " in room " + room;
    }

    public synchronized String removeLecture(String day, String time, String room, String module) {
        for (Lecture l : new ArrayList<>(lectures)) {
            if (l.getDay().equalsIgnoreCase(day)
                    && l.getTime().equalsIgnoreCase(time)
                    && l.getRoom().equalsIgnoreCase(room)
                    && l.getModule().equalsIgnoreCase(module)) {
                lectures.remove(l);
                return "SUCCESS: Lecture removed -> " + module + " on " + day + " at " + time + " in room " + room;
            }
        }
        return "ERROR: Lecture not found.";
    }

    public synchronized String displaySchedule() {
        if (lectures.isEmpty()) {
            return "EMPTY";
        }

        StringBuilder sb = new StringBuilder();

        for (Lecture l : lectures) {
            sb.append(l.getDay()).append(",")
              .append(l.getTime()).append(",")
              .append(l.getRoom()).append(",")
              .append(l.getModule()).append(";");
        }

        return sb.toString();
    }

    public synchronized String processRequest(String message) throws IncorrectActionException {
        String[] parts = message.split("\\|");
        if (parts.length == 0) {
            throw new IncorrectActionException("Invalid request format.");
        }

        String action = parts[0].trim().toUpperCase();

        switch (action) {
            case "ADD":
                if (parts.length != 5) {
                    return "ERROR: ADD format should be ADD|day|time|room|module";
                }
                return addLecture(parts[1], parts[2], parts[3], parts[4]);

            case "REMOVE":
                if (parts.length != 5) {
                    return "ERROR: REMOVE format should be REMOVE|day|time|room|module";
                }
                return removeLecture(parts[1], parts[2], parts[3], parts[4]);

            case "DISPLAY":
                return displaySchedule();

            case "EARLY":
            case "EARLY_LECTURES":
                return makeLecturesEarly();

            default:
                throw new IncorrectActionException("Unsupported action: " + action);
        }
    }

    public synchronized String makeLecturesEarly() {
        if (lectures.isEmpty()) {
            return "ERROR: No lectures to shift.";
        }

        String[] dates = lectures.stream()
                .map(Lecture::getDay)
                .distinct()
                .toArray(String[]::new);

        Thread[] threads = new Thread[dates.length];

        for (int i = 0; i < dates.length; i++) {
            final String date = dates[i];

            threads[i] = new Thread(() -> shiftDayLecturesEarlier(date));
            threads[i].start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                return "ERROR: Early lecture shifting interrupted.";
            }
        }

        return "SUCCESS: Early lectures processed.";
    }

    private void shiftDayLecturesEarlier(String date) {
        String[] earlySlots = {
                "09:00-10:00",
                "10:00-11:00",
                "11:00-12:00",
                "12:00-13:00",
                "13:00-14:00",
                "14:00-15:00"
        };

        int slotIndex = 0;

        for (Lecture l : lectures) {
            if (l.getDay().equalsIgnoreCase(date)) {
                if (slotIndex < earlySlots.length) {
                    l.setTime(earlySlots[slotIndex]);
                    slotIndex++;
                }
            }
        }
    }
}