package FileUtil;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Map;
import modules.*;

public class AppointmentAdapter implements ReaderAdapter<Appointment> {
    private final ArrayList<Patient> patients;
    private final ArrayList<Doctor> doctors;

    public AppointmentAdapter(ArrayList<Patient> patients, ArrayList<Doctor> doctors) {
        this.patients = patients;
        this.doctors = doctors;
    }

    @Override
    public ArrayList<Appointment> getEntities(String path) {
        try {
            ArrayList<Appointment> appointments = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                int id        = Integer.parseInt(row.get("id"));
                int patientId = Integer.parseInt(row.get("patient_id"));
                int doctorId  = Integer.parseInt(row.get("doctor_id"));

                Patient patient = null;
                for (Patient p : patients) if (p.getID() == patientId) patient = p;
                Doctor doctor = null;
                for (Doctor d : doctors) if (d.getID() == doctorId) doctor = d;

                if (patient == null || doctor == null)
                    throw new IllegalStateException(path + ": appointment " + id + " refers to a missing patient or doctor");

                Appointment a = new Appointment(id, patient, doctor,
                        LocalDate.parse(row.get("date")), LocalTime.parse(row.get("time")));
                a.restoreStatus(AppointmentStatus.valueOf(row.get("status")));
                appointments.add(a);
            }
            return appointments;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Appointments file not found: " + path, ex);
        } catch (IllegalArgumentException ex) {      // bad number, date, time or status
            throw new IllegalStateException(path + " contains invalid data: " + ex.getMessage(), ex);
        }
    }
}