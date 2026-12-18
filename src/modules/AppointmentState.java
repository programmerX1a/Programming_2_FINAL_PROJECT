package modules;

public abstract class AppointmentState {

    public void checkIn(Appointment a)  { invalid("check in"); }
    public void start(Appointment a)    { invalid("start"); }
    public void complete(Appointment a) { invalid("complete"); }
    public void cancel(Appointment a)   { invalid("cancel"); }
    public void noShow(Appointment a)   { invalid("mark as no-show"); }
    public abstract AppointmentStatus getStatus();

    private void invalid(String action) {
        throw new IllegalStateException("Cannot " + action + " a " + getStatus() + " appointment");
    }

    // rebuilds the right state when loading from the file
    public static AppointmentState fromStatus(AppointmentStatus status) {
        switch (status) {
            case BOOKED:      return new BookedState();
            case CHECKED_IN:  return new CheckedInState();
            case IN_PROGRESS: return new InProgressState();
            case COMPLETED:   return new CompletedState();
            case CANCELLED:   return new CancelledState();
            case NO_SHOW:     return new NoShowState();
            default: throw new IllegalArgumentException("Unknown status: " + status);
        }
    }
}