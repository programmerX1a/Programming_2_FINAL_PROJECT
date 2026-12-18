package modules;

public class CompletedState extends AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.COMPLETED; }
}