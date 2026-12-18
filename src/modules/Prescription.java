package modules;

import java.util.ArrayList;

public class Prescription {
    private final int ID;
    private final Appointment appointment;
    private final ArrayList<PrescriptionItem> items = new ArrayList<>();
    private PrescriptionStatus status;

    public Prescription(int ID, Appointment appointment, PrescriptionStatus status) {
        if (appointment == null) throw new IllegalArgumentException("Prescription needs an appointment");
        this.ID = ID;
        this.appointment = appointment;
        this.status = status == null ? PrescriptionStatus.PENDING : status;
    }

    public void addItem(PrescriptionItem item) { items.add(item); }

    public boolean canDispense() {
        return status == PrescriptionStatus.PENDING || status == PrescriptionStatus.PARTIALLY_DISPENSED;
    }

    public int getID()                         { return ID; }
    public Appointment getAppointment()        { return appointment; }
    public ArrayList<PrescriptionItem> getItems() { return items; }
    public PrescriptionStatus getStatus()      { return status; }
    public void setStatus(PrescriptionStatus s) { this.status = s; }
}