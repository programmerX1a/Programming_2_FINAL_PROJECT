package modules;

import java.time.LocalDateTime;

public class QueueEntry {
    private final int token;
    private final Appointment appointment;
    private final Priority priority;
    private final LocalDateTime checkInTime;
    private boolean called;

    public QueueEntry(int token, Appointment appointment, Priority priority,
                      LocalDateTime checkInTime, boolean called) {
        if (appointment == null || priority == null || checkInTime == null)
            throw new IllegalArgumentException("Appointment, priority and check-in time are required");
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.checkInTime = checkInTime;
        this.called = called;
    }

    public int getToken()                 { return token; }
    public Appointment getAppointment()   { return appointment; }
    public Priority getPriority()         { return priority; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public boolean isCalled()             { return called; }
    public void setCalled(boolean called) { this.called = called; }
}