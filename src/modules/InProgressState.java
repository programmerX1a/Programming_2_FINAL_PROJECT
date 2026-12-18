package modules;

public class InProgressState extends AppointmentState {
    @Override public void complete(Appointment a) { a.setState(new CompletedState()); }
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.IN_PROGRESS; }
}