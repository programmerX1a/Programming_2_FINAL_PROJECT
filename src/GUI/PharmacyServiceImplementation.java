package GUI;

import FileUtil.MedicineAdapter;
import FileUtil.MedicineWriteAdapter;
import FileUtil.PrescriptionAdapter;
import FileUtil.PrescriptionWriteAdapter;
import java.util.ArrayList;
import modules.*;

public class PharmacyServiceImplementation implements PharmacyService {
    private static final String MEDICINES_FILE = "medicines.txt";
    private static final String PRESCRIPTIONS_FILE = "prescriptions.txt";

    private final ArrayList<Medicine> medicines;
    private final ArrayList<Prescription> prescriptions;

    public PharmacyServiceImplementation(ArrayList<Appointment> appointments) {
        medicines = new MedicineAdapter().getEntities(MEDICINES_FILE);
        prescriptions = new PrescriptionAdapter(appointments, medicines).getEntities(PRESCRIPTIONS_FILE);
    }

    // ───── storage ─────

    @Override
    public ArrayList<Medicine> getMedicines() { return medicines; }

    @Override
    public Medicine addMedicine(Integer id, String name, double unitPrice, int quantity) {
        for (Medicine m : medicines)
            if (m.getName().equalsIgnoreCase(name.trim()))
                throw new IllegalArgumentException(name.trim() + " already exists. Update its quantity instead");

        int newId;
        if (id == null) {                                    // no ID typed → next free number
            int maxId = 0;
            for (Medicine m : medicines) maxId = Math.max(maxId, m.getID());
            newId = maxId + 1;
        } else {                                             // ID typed → must be positive and unused
            if (id <= 0) throw new IllegalArgumentException("ID must be a positive number");
            for (Medicine m : medicines)
                if (m.getID() == id) throw new IllegalArgumentException("A medicine with ID " + id + " already exists");
            newId = id;
        }

        Medicine m = new Medicine(newId, name, unitPrice, quantity);   // validates name, price, quantity
        medicines.add(m);
        saveMedicines();
        return m;
    }

    @Override
    public void updateMedicine(Medicine m, Integer id, String name, double unitPrice, int quantity) {
        if (m == null) throw new IllegalArgumentException("Select a medicine first");

        int newId = (id == null) ? m.getID() : id;           // empty → keep the current ID

        for (Medicine other : medicines) {
            if (other == m) continue;                         // skip the one being edited
            if (other.getID() == newId)
                throw new IllegalArgumentException("A medicine with ID " + newId + " already exists");
            if (other.getName().equalsIgnoreCase(name.trim()))
                throw new IllegalArgumentException("Another medicine is already called " + name.trim());
        }

        m.update(newId, name, unitPrice, quantity);           // same object, new values
        saveMedicines();
        savePrescriptions();                                  // items now point to the new ID in the file
    }

    @Override
    public void removeMedicine(Medicine m) {
        if (m == null) throw new IllegalArgumentException("Select a medicine first");
        for (Prescription p : prescriptions)
            if (p.canDispense())
                for (PrescriptionItem item : p.getItems())
                    if (item.getMedicine() == m && item.remaining() > 0)
                        throw new IllegalArgumentException("Can't remove " + m.getName()
                                + ": prescription " + p.getID() + " still needs it");
        medicines.remove(m);
        saveMedicines();
    }

    @Override
    public ArrayList<Medicine> searchMedicines(String text) {
        ArrayList<Medicine> result = new ArrayList<>();
        for (Medicine m : medicines)
            if (m.getName().toLowerCase().contains(text.trim().toLowerCase())) result.add(m);
        return result;
    }

    // ───── prescriptions ─────

    @Override
    public ArrayList<Prescription> getPrescriptions() { return prescriptions; }

    @Override
    public String dispense(Prescription p) {
        if (p == null) throw new IllegalArgumentException("Select a prescription first");
        if (!p.canDispense()) throw new IllegalArgumentException("Prescription is already " + p.getStatus());

        StringBuilder summary = new StringBuilder();
        int totalGiven = 0;

        for (PrescriptionItem item : p.getItems()) {
            int give = Math.min(item.remaining(), item.getMedicine().getQuantity());   // never more than stock
            if (give > 0) {
                item.getMedicine().removeStock(give);
                item.addDispensed(give);
                totalGiven += give;
            }
            if (item.remaining() > 0)
                summary.append(item.getMedicine().getName()).append(": ").append(item.remaining()).append(" short. ");
        }

        if (totalGiven == 0)
            throw new IllegalArgumentException("Nothing dispensed: none of the medicines are in stock");

        boolean complete = p.getItems().stream().allMatch(i -> i.remaining() == 0);
        p.setStatus(complete ? PrescriptionStatus.DISPENSED : PrescriptionStatus.PARTIALLY_DISPENSED);

        saveMedicines();
        savePrescriptions();
        return complete ? "Prescription " + p.getID() + " fully dispensed"
                        : "Partially dispensed. " + summary;
    }

    @Override
    public void reject(Prescription p) {
        if (p == null) throw new IllegalArgumentException("Select a prescription first");
        if (!p.canDispense()) throw new IllegalArgumentException("Prescription is already " + p.getStatus());
        p.setStatus(PrescriptionStatus.REJECTED);
        savePrescriptions();
    }

    private void saveMedicines()     { new MedicineWriteAdapter().writeEntities(medicines, MEDICINES_FILE); }
    private void savePrescriptions() { new PrescriptionWriteAdapter().writeEntities(prescriptions, PRESCRIPTIONS_FILE); }
}