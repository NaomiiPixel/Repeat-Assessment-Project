import java.util.ArrayList;

public class ScheduleManager {
    private ArrayList<Lecture> lectures;

    public ScheduleManager() {
        lectures = new ArrayList<>();
    }

    public String addLecture(String day, String time, String room, String module) {
        for (Lecture l : lectures) {
            // room clash
            if (l.getDay().equalsIgnoreCase(day) &&
                    l.getTime().equalsIgnoreCase(time) &&
                    l.getRoom().equalsIgnoreCase(room)) {
                return "ERROR: Room clash. Room " + room + " is already occupied at " + day + " " + time;
            }

            // student/course clash
            if (l.getDay().equalsIgnoreCase(day) &&
                    l.getTime().equalsIgnoreCase(time)) {
                return "ERROR: Course clash. Another lecture is already scheduled at " + day + " " + time;
            }
        }

        lectures.add(new Lecture(day, time, room, module));
        return "SUCCESS: Lecture added -> " + module + " on " + day + " at " + time + " in room " + room;
    }

    public String removeLecture(String day, String time, String room, String module) {
        for (Lecture l : lectures) {
            if (l.getDay().equalsIgnoreCase(day) &&
                    l.getTime().equalsIgnoreCase(time) &&
                    l.getRoom().equalsIgnoreCase(room) &&
                    l.getModule().equalsIgnoreCase(module)) {
                lectures.remove(l);
                return "SUCCESS: Lecture removed -> " + module + " on " + day + " at " + time + " in room " + room;
            }
        }
        return "ERROR: Lecture not found.";
    }

    public String displaySchedule() {
        if (lectures.isEmpty()) {
            return "Schedule is empty.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("WEEKLY SCHEDULE:\n");
        for (Lecture l : lectures) {
            sb.append(l.toString()).append("\n");
        }
        return sb.toString();
    }

    public String processRequest(String message) throws IncorrectActionException {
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

            default:
                throw new IncorrectActionException("Unsupported action: " + action);
        }
    }
}