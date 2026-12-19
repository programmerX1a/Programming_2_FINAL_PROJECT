package GUI;

import java.util.ArrayList;
import modules.Medicine;
import modules.Prescription;

public interface PharmacyService {
    // storage
    ArrayList<Medicine> getMedicines();
    Medicine addMedicine(Integer id, String name, double unitPrice, int quantity);   
    void updateMedicine(Medicine m, Integer id, String name, double unitPrice, int quantity);   
    void removeMedicine(Medicine m);
    ArrayList<Medicine> searchMedicines(String text);

    
    ArrayList<Prescription> getPrescriptions();
    String dispense(Prescription p);     
    void reject(Prescription p);
}