package modules;

public class CancelledState extends AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.CANCELLED; }
}