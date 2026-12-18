package modules;

public class BookedState extends AppointmentState {
    @Override public void checkIn(Appointment a) { a.setState(new CheckedInState()); }
    @Override public void cancel(Appointment a)  { a.setState(new CancelledState()); }
    @Override public void noShow(Appointment a)  { a.setState(new NoShowState()); }
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.BOOKED; }
}