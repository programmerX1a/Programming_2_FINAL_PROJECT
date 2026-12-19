package GUI;

import exception.UnauthorizedAccessException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import modules.*;

public class AppointmentServiceProxy implements AppointmentService {
    private final AppointmentService real;
    private final Session session;

    public AppointmentServiceProxy(AppointmentService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require(Permissions p) {
        session.can(p);
         
    }

    @Override public ArrayList<Appointment> getAll()                              { return real.getAll(); }
    @Override public ArrayList<LocalTime> getFreeSlots(Doctor d, LocalDate date)  { return real.getFreeSlots(d, date); }

    @Override
    public Appointment book(Patient p, Doctor d, LocalDate date, LocalTime time) {
        require(Permissions.MANAGE_APPOINTMENTS);
        return real.book(p, d, date, time);
    }

    @Override
    public void cancel(Appointment a) {
        require(Permissions.MANAGE_APPOINTMENTS);
        real.cancel(a);
        session.log("cancelled appointment #" + a.getID());
    }
    @Override public void checkIn(Appointment a)  { require(Permissions.MANAGE_APPOINTMENTS); real.checkIn(a); session.log("booked appointment #" + a.getID() + " for " + a.getPatient().getName()); }
    @Override public void start(Appointment a)    { require(Permissions.MANAGE_APPOINTMENTS); real.start(a); session.log(" appointment #" + a.getID()+" in progress");}
    @Override public void noShow(Appointment a)   { require(Permissions.MANAGE_APPOINTMENTS); real.noShow(a); session.log("cancelled appointment #" + a.getID()+" client didnt show up");}
    @Override public void complete(Appointment a) { require(Permissions.MANAGE_APPOINTMENTS); real.complete(a); session.log("completed appointment #" + a.getID());}
}