package GUI;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.scene.control.*;
import modules.Doctor;
import modules.Patient;

public class AppointmentFormMediator implements AppointmentMediator {
    private final ComboBox<Patient> patientBox;
    private final ComboBox<Doctor> doctorBox;
    private final DatePicker datePicker;
    private final ListView<LocalTime> slotList;
    private final Button bookBtn;
    private final AppointmentService appointmentService;

    public AppointmentFormMediator(ComboBox<Patient> patientBox, ComboBox<Doctor> doctorBox,
                                   DatePicker datePicker, ListView<LocalTime> slotList,
                                   Button bookBtn, AppointmentService appointmentService) {
         this.patientBox = patientBox;
        this.doctorBox = doctorBox;
        this.datePicker = datePicker;
        this.slotList = slotList;
        this.bookBtn = bookBtn;
        this.appointmentService = appointmentService;

        // initial state: only the patient box is usable
        doctorBox.setDisable(true);
        datePicker.setDisable(true);
        slotList.setDisable(true);
        bookBtn.setDisable(true);
        slotList.setPlaceholder(new Label("Choose patient, doctor and date"));
    }
    @Override
    public void patientChanged() {
        boolean hasPatient = patientBox.getValue() != null;
        doctorBox.setDisable(!hasPatient);
        if (!hasPatient) doctorBox.setValue(null);     // also triggers doctorChanged()
        updateBookButton();
    }

    @Override
    public void doctorChanged() {
        boolean hasDoctor = doctorBox.getValue() != null;
        datePicker.setDisable(!hasDoctor);
        datePicker.setValue(null);                      // a new doctor means choosing the date again
        refreshSlots();
    }

    @Override
    public void dateChanged() {
        refreshSlots();
    }

    @Override
    public void slotChanged() {
        updateBookButton();
    }

    @Override
    public void refreshSlots() {
        slotList.getItems().clear();
        Doctor doctor = doctorBox.getValue();
        LocalDate date = datePicker.getValue();

        if (doctor != null && date != null) {
            slotList.getItems().setAll(appointmentService.getFreeSlots(doctor, date));
            slotList.setDisable(false);
            slotList.setPlaceholder(new Label("No free times on this day"));
        } else {
            slotList.setDisable(true);
            slotList.setPlaceholder(new Label("Choose patient, doctor and date"));
        }
        updateBookButton();
    }

    private void updateBookButton() {
        boolean ready = patientBox.getValue() != null
                && doctorBox.getValue() != null
                && datePicker.getValue() != null
                && slotList.getSelectionModel().getSelectedItem() != null;
        bookBtn.setDisable(!ready);
    }

    
}