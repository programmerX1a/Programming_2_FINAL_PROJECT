package GUI;

import javafx.collections.ObservableList;
import javafx.scene.control.*;
import modules.*;

public class ConsultationFormMediator implements ConsultationMediator {
    private final ComboBox<Patient> patientBox;
    private final ComboBox<Doctor> doctorBox;
    private final ListView<Appointment> appointmentList;
    private final ComboBox<Medicine> medicineBox;
    private final TextField quantityField, instructionsField;
    private final Button addItemBtn, removeItemBtn, completeBtn;
    private final ObservableList<PrescriptionItem> items;
    private final ConsultationService service;

    public ConsultationFormMediator(ComboBox<Patient> patientBox, ComboBox<Doctor> doctorBox,
                                    ListView<Appointment> appointmentList, ComboBox<Medicine> medicineBox,
                                    TextField quantityField, TextField instructionsField,
                                    Button addItemBtn, Button removeItemBtn, Button completeBtn,
                                    ObservableList<PrescriptionItem> items, ConsultationService service) {
        this.patientBox = patientBox;
        this.doctorBox = doctorBox;
        this.appointmentList = appointmentList;
        this.medicineBox = medicineBox;
        this.quantityField = quantityField;
        this.instructionsField = instructionsField;
        this.addItemBtn = addItemBtn;
        this.removeItemBtn = removeItemBtn;
        this.completeBtn = completeBtn;
        this.items = items;
        this.service = service;

        medicineBox.getItems().setAll(service.getMedicines());
        reset();
    }

    @Override
    public void patientChanged() {
        Patient p = patientBox.getValue();
        doctorBox.setValue(null);                                  // triggers doctorChanged()
        doctorBox.getItems().setAll(p == null ? java.util.List.of() : service.getDoctorsInProgress(p));
        doctorBox.setDisable(p == null);
    }

    @Override
    public void doctorChanged() {
        Patient p = patientBox.getValue();
        Doctor d = doctorBox.getValue();
        appointmentList.getItems().setAll(p == null || d == null ? java.util.List.of() : service.getInProgress(p, d));
        appointmentList.setDisable(d == null);
        appointmentList.getSelectionModel().clearSelection();      // triggers appointmentChanged()
        appointmentChanged();
    }

    @Override
    public void appointmentChanged() {
        boolean hasAppointment = appointmentList.getSelectionModel().getSelectedItem() != null;
        items.clear();                                             // a new visit starts an empty prescription
        setPrescriptionDisabled(!hasAppointment);
        completeBtn.setDisable(!hasAppointment);
        itemsChanged();
    }

    @Override
    public void itemsChanged() {
        removeItemBtn.setDisable(items.isEmpty());
        completeBtn.setText(items.isEmpty() ? "Complete (no prescription)" : "Create prescription & complete");
    }

    @Override
    public void reset() {
        patientBox.setValue(null);
        patientBox.getItems().setAll(service.getPatientsInProgress());
        doctorBox.getItems().clear();
        doctorBox.setDisable(true);
        appointmentList.getItems().clear();
        appointmentList.setDisable(true);
        items.clear();
        setPrescriptionDisabled(true);
        completeBtn.setDisable(true);
        itemsChanged();
    }

    private void setPrescriptionDisabled(boolean off) {
        medicineBox.setDisable(off);
        quantityField.setDisable(off);
        instructionsField.setDisable(off);
        addItemBtn.setDisable(off);
        if (off) {
            medicineBox.setValue(null);
            quantityField.clear();
            instructionsField.clear();
        }
    }
}