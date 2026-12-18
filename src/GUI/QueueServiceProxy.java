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

    @Override public ArrayList<Appointment> getCheckInCandidates() { return real.getCheckInCandidates(); }
    @Override public ArrayList<QueueEntry> getWaiting()            { return real.getWaiting(); }
    @Override public ArrayList<QueueEntry> getCalled()             { return real.getCalled(); }
    @Override public ArrayList<Appointment> getInProgress()        { return real.getInProgress(); }
    @Override public int completeFinished()                        { return real.completeFinished(); }  // automatic

    @Override
    public QueueEntry checkIn(Appointment a, Priority p) {
        requireAny(Permissions.MANAGE_QUEUE);
        return real.checkIn(a, p);
    }

    @Override
    public QueueEntry callNext() {
        requireAny(Permissions.MANAGE_QUEUE);
        return real.callNext();
    }

    @Override
    public void start(QueueEntry e) {
        requireAny(Permissions.MANAGE_QUEUE);
        real.start(e);
    }

    @Override
    public void noShow(QueueEntry e) {
        requireAny(Permissions.MANAGE_QUEUE);
        real.noShow(e);
    }
}