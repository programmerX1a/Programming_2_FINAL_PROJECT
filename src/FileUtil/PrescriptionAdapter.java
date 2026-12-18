package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Map;
import modules.*;

public class PrescriptionAdapter implements ReaderAdapter<Prescription> {
    private static final String ITEMS_FILE = "prescription_items.txt";
    private final ArrayList<Appointment> appointments;
    private final ArrayList<Medicine> medicines;

    public PrescriptionAdapter(ArrayList<Appointment> appointments, ArrayList<Medicine> medicines) {
        this.appointments = appointments;
        this.medicines = medicines;
    }

    @Override
    public ArrayList<Prescription> getEntities(String path) {
        try {
            ArrayList<Prescription> prescriptions = new ArrayList<>();

            for (Map<String, String> row : Reader.read(path)) {
                int id = Integer.parseInt(row.get("id"));
                int appointmentId = Integer.parseInt(row.get("appointment_id"));

                Appointment appointment = null;
                for (Appointment a : appointments) if (a.getID() == appointmentId) appointment = a;
                if (appointment == null)
                    throw new IllegalStateException(path + ": prescription " + id + " has unknown appointment " + appointmentId);

                prescriptions.add(new Prescription(id, appointment,
                        PrescriptionStatus.valueOf(row.get("status"))));
            }

            for (Map<String, String> row : Reader.read(ITEMS_FILE)) {
                int prescriptionId = Integer.parseInt(row.get("prescription_id"));
                int medicineId     = Integer.parseInt(row.get("medicine_id"));

                Prescription prescription = null;
                for (Prescription p : prescriptions) if (p.getID() == prescriptionId) prescription = p;
                Medicine medicine = null;
                for (Medicine m : medicines) if (m.getID() == medicineId) medicine = m;

                if (prescription == null || medicine == null)
                    throw new IllegalStateException(ITEMS_FILE + ": unknown prescription " + prescriptionId
                            + " or medicine " + medicineId);

                prescription.addItem(new PrescriptionItem(medicine,
                        Integer.parseInt(row.get("quantity")),
                        Integer.parseInt(row.get("dispensed")),
                        row.get("instructions")));
            }
            return prescriptions;

        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Prescription file not found: " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Prescription files contain invalid data: " + ex.getMessage(), ex);
        }
    }
}