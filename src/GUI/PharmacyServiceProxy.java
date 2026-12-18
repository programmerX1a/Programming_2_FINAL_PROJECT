package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import modules.*;

public class PharmacyServiceProxy implements PharmacyService {
    private final PharmacyService real;
    private final Session session;

    public PharmacyServiceProxy(PharmacyService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require(Permissions p) {
        session.can(p);
    }

    @Override public ArrayList<Medicine> getMedicines()                { return real.getMedicines(); }
    @Override public ArrayList<Medicine> searchMedicines(String text)  { return real.searchMedicines(text); }
    @Override public ArrayList<Prescription> getPrescriptions()        { return real.getPrescriptions(); }

    @Override
    public Medicine addMedicine(Integer id, String name, double price, int qty) {
        require(Permissions.MANAGE_INVENTORY);
        return real.addMedicine(id, name, price, qty);
    }

    @Override
    public void updateMedicine(Medicine m, Integer id, String name, double price, int qty) {
        require(Permissions.MANAGE_INVENTORY);
        real.updateMedicine(m, id, name, price, qty);
    }

    @Override
    public void removeMedicine(Medicine m) {
        require(Permissions.MANAGE_INVENTORY);
        real.removeMedicine(m);
    }

    @Override
    public String dispense(Prescription p) {
        require(Permissions.DISPENSE_MEDICATION);
        return real.dispense(p);
    }

    @Override
    public void reject(Prescription p) {
        require(Permissions.REVIEW_PRESCRIPTIONS);
        real.reject(p);
    }
}