package GUI;

import java.util.ArrayList;
import modules.Medicine;
import modules.Prescription;

public interface PharmacyService {
    // storage
    ArrayList<Medicine> getMedicines();
    Medicine addMedicine(Integer id, String name, double unitPrice, int quantity);   // id == null → auto
    void updateMedicine(Medicine m, Integer id, String name, double unitPrice, int quantity);   // id == null → keep
    void removeMedicine(Medicine m);
    ArrayList<Medicine> searchMedicines(String text);

    // prescriptions
    ArrayList<Prescription> getPrescriptions();
    String dispense(Prescription p);     // returns a summary of what was given
    void reject(Prescription p);
}