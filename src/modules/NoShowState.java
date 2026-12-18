package modules;

public class NoShowState extends AppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.NO_SHOW; }
}