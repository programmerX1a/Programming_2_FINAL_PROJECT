package GUI;

public interface ConsultationMediator {
    void patientChanged();
    void doctorChanged();
    void appointmentChanged();
    void itemsChanged();
    void reset();            
}