package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import modules.*;

public class QueueServiceProxy implements QueueService {
    private final QueueService real;
    private final Session session;

    public QueueServiceProxy(QueueService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void requireAny(Permissions... perms) {
        for (Permissions p : perms)
            session.can(p);
  
    }

    @Override
    public ArrayList<Appointment> getCheckInCandidates() {
        return real.getCheckInCandidates();
    }

    @Override
    public ArrayList<QueueEntry> getWaiting() {
        return real.getWaiting();
    }

    @Override
    public ArrayList<QueueEntry> getCalled() {
        return real.getCalled();
    }

    @Override
    public ArrayList<Appointment> getInProgress() {
        return real.getInProgress();
    }

    @Override
    public QueueEntry checkIn(Appointment a, Priority p) {
        requireAny(Permissions.MANAGE_QUEUE);
        QueueEntry entry = real.checkIn(a, p);
        session.log("checked in " + a.getPatient().getName() + " (token #" + entry.getToken() + ", " + p + ")");
        return entry;
    }

    @Override
    public QueueEntry callNext() {
        requireAny(Permissions.MANAGE_QUEUE, Permissions.EXAMINE_PATIENTS);
        QueueEntry entry = real.callNext();
        session.log("called token #" + entry.getToken() + " (" + entry.getAppointment().getPatient().getName() + ")");
        return entry;
    }

    @Override
    public void start(QueueEntry e) {
        requireAny(Permissions.MANAGE_QUEUE, Permissions.EXAMINE_PATIENTS);
        real.start(e);
        session.log("started consultation for " + e.getAppointment().getPatient().getName());
    }

    @Override
    public void noShow(QueueEntry e) {
        requireAny(Permissions.MANAGE_QUEUE, Permissions.EXAMINE_PATIENTS);
        real.noShow(e);
        session.log("marked token #" + e.getToken() + " as no-show");
    }
}
