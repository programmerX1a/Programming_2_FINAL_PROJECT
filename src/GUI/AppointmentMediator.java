package GUI;

public interface AppointmentMediator {
    void patientChanged();
    void doctorChanged();
    void dateChanged();
    void slotChanged();
    void refreshSlots();
}