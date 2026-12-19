package GUI;

import java.util.ArrayList;
import modules.Appointment;
import modules.Priority;
import modules.QueueEntry;

public interface QueueService {
    ArrayList<Appointment> getCheckInCandidates();   
    ArrayList<QueueEntry> getWaiting();              
    ArrayList<QueueEntry> getCalled();
    ArrayList<Appointment> getInProgress();

    QueueEntry checkIn(Appointment a, Priority priority);
    QueueEntry callNext();
    void start(QueueEntry entry);
    void noShow(QueueEntry entry);
    
}