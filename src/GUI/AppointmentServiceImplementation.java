package GUI;

import FileUtil.AppointmentAdapter;
import FileUtil.AppointmentWriteAdapter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import modules.*;

public class AppointmentServiceImplementation implements AppointmentService {
    private static final String FILE = "appointments.txt";
    private static final int SLOT_MINUTES = 30;

    private final ArrayList<Appointment> appointments;

    public AppointmentServiceImplementation(ArrayList<Patient> patients, ArrayList<Doctor> doctors) {
        appointments = new AppointmentAdapter(patients, doctors).getEntities(FILE);
    }
 

    @Override
    public ArrayList<Appointment> getAll() {
        return appointments;
    }

    @Override
    public ArrayList<LocalTime> getFreeSlots(Doctor doctor, LocalDate date) {
        ArrayList<LocalTime> slots = new ArrayList<>();
        if (doctor == null || date == null || date.isBefore(LocalDate.now())) return slots;

        Days day = Days.valueOf(date.getDayOfWeek().name());

        // 1. every slot inside the doctor's working hours on that weekday
        for (Schedule s : doctor.getSchedule()) {
            if (s.getDay() != day) continue;
            int startMin = s.getHours().getStart() * 60;
            int endMin   = s.getHours().getEnd() * 60;
            for (int m = startMin; m + SLOT_MINUTES <= endMin; m += SLOT_MINUTES)
                slots.add(LocalTime.of(m / 60, m % 60));
        }

        // 2. remove slots already taken by active appointments
        for (Appointment a : appointments)
            if (a.isActive() && a.getDoctor().getID() == doctor.getID() && a.getDate().equals(date))
                slots.remove(a.getTime());

        // 3. today: remove times that have already passed
        if (date.equals(LocalDate.now())) {
            LocalTime now = LocalTime.now();
            slots.removeIf(t -> !t.isAfter(now));
        }

        Collections.sort(slots);
        return slots;
    }

    @Override
    public Appointment book(Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        if (patient == null) throw new IllegalArgumentException("Choose a patient");
        if (!patient.getStatus()) throw new IllegalArgumentException("Patient is deactivated");
        if (doctor == null) throw new IllegalArgumentException("Choose a doctor");
        if (date == null || time == null) throw new IllegalArgumentException("Choose a date and time");
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Cannot book in the past");

        // the slot must be inside working hours AND still free
        if (!getFreeSlots(doctor, date).contains(time))
            throw new IllegalArgumentException("This time is not available for " + doctor.getName());

        int maxId = 0;
        for (Appointment a : appointments) maxId = Math.max(maxId, a.getID());

        Appointment a = new Appointment(maxId + 1, patient, doctor, date, time);   // starts BOOKED
        appointments.add(a);
        save();
        return a;
    }

    @Override
    public void cancel(Appointment appointment) {
        if (appointment == null) throw new IllegalArgumentException("Select an appointment first");
        appointment.cancel();          // State pattern: throws if this status can't be cancelled
        save();
    }
    @Override
    public void checkIn(Appointment a)  { a.checkIn();  save(); }   // State throws if not allowed

    @Override
    public void start(Appointment a)    { a.start();    save(); }

    @Override
    public void noShow(Appointment a)   { a.noShow();   save(); }

    @Override
    public void complete(Appointment a) { a.complete(); save(); }

    private void save() {
        new AppointmentWriteAdapter().writeEntities(appointments, FILE);
    }
}