package modules;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private final int ID;
    private final Patient patient;
    private final Doctor doctor;
    private LocalDate date;
    private LocalTime time;
    private AppointmentState state;          

    public Appointment(int ID, Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        if (patient == null || doctor == null || date == null || time == null)
            throw new IllegalArgumentException("Patient, doctor, date and time are required");
        this.ID = ID;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.state = new BookedState();      
    }

    public void checkIn()  { state.checkIn(this); }
    public void start()    { state.start(this); }
    public void complete() { state.complete(this); }
    public void cancel()   { state.cancel(this); }
    public void noShow()   { state.noShow(this); }

    void setState(AppointmentState s) { this.state = s; }   
    public AppointmentStatus getStatus() { return state.getStatus(); }

    public boolean isActive() {              
        AppointmentStatus s = getStatus();
        return s != AppointmentStatus.CANCELLED && s != AppointmentStatus.NO_SHOW;
    }

    public void reschedule(LocalDate newDate, LocalTime newTime) {
        if (getStatus() != AppointmentStatus.BOOKED)
            throw new IllegalStateException("Only booked appointments can be rescheduled");
        this.date = newDate;
        this.time = newTime;
    }
    public void restoreStatus(AppointmentStatus status) {
    this.state = AppointmentState.fromStatus(status);
}

    public int getID()          { return ID; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor()   { return doctor; }
    public LocalDate getDate()  { return date; }
    public LocalTime getTime()  { return time; }
}