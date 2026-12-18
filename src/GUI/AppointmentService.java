package GUI;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import modules.Appointment;
import modules.Doctor;
import modules.Patient;

public interface AppointmentService {
    ArrayList<Appointment> getAll();
    ArrayList<LocalTime> getFreeSlots(Doctor doctor, LocalDate date);
    Appointment book(Patient patient, Doctor doctor, LocalDate date, LocalTime time);
    void checkIn(Appointment a);
    void start(Appointment a);
    void noShow(Appointment a);
    void complete(Appointment a);
    void cancel(Appointment appointment);

 
}