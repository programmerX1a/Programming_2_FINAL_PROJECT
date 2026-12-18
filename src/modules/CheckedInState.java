package modules;

public class CheckedInState extends AppointmentState {
    @Override public void start(Appointment a)  { a.setState(new InProgressState()); }
    @Override public void noShow(Appointment a) { a.setState(new NoShowState()); }   // called but didn't come
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.CHECKED_IN; }
}