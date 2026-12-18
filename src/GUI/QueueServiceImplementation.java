package GUI;

import FileUtil.QueueAdapter;
import FileUtil.QueueWriteAdapter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import modules.*;

public class QueueServiceImplementation implements QueueService {
    private static final String FILE = "queue.txt";
    private static final int CONSULTATION_SECONDS = 5;

    private final AppointmentService appointments;
    private final PriorityQueue<QueueEntry> waiting =
            new PriorityQueue<>((a, b) -> a.getPriority().compareTo(b.getPriority()));
    private final ArrayList<QueueEntry> called = new ArrayList<>();
    private final Map<Integer, LocalDateTime> startedAt = new HashMap<>();   // appointment id → start time

    public QueueServiceImplementation(AppointmentService appointments) {
        this.appointments = appointments;

        for (QueueEntry e : new QueueAdapter(appointments.getAll()).getEntities(FILE)) {
            // ignore stale entries: the appointment must still be CHECKED_IN, and from today
            if (e.getAppointment().getStatus() != AppointmentStatus.CHECKED_IN) continue;
            if (!e.getCheckInTime().toLocalDate().equals(LocalDate.now())) continue;

            if (e.isCalled()) called.add(e);
            else waiting.add(e);
        }
    }

    // ───── lists for the screen ─────

    @Override
    public ArrayList<Appointment> getCheckInCandidates() {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments.getAll())
            if (a.getStatus() == AppointmentStatus.BOOKED && a.getDate().equals(LocalDate.now()))
                result.add(a);
        result.sort(Comparator.comparing(Appointment::getTime));
        return result;
    }

    @Override
    public ArrayList<QueueEntry> getWaiting() {
        ArrayList<QueueEntry> view = new ArrayList<>(waiting);
        view.sort(waiting.comparator());     // iterating a PriorityQueue is NOT sorted, so sort a copy
        return view;
    }

    @Override
    public ArrayList<QueueEntry> getCalled() {
        return new ArrayList<>(called);
    }

    @Override
    public ArrayList<Appointment> getInProgress() {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments.getAll())
            if (a.getStatus() == AppointmentStatus.IN_PROGRESS) result.add(a);
        return result;
    }

    // ───── actions ─────

    @Override
    public QueueEntry checkIn(Appointment a, Priority priority) {
        if (a == null) throw new IllegalArgumentException("Select an appointment to check in");
        if (priority == null) throw new IllegalArgumentException("Choose a priority");
        if (!a.getDate().equals(LocalDate.now()))
            throw new IllegalArgumentException("Only today's appointments can be checked in");

        appointments.checkIn(a);                         // State: BOOKED → CHECKED_IN (or throws)

        QueueEntry entry = new QueueEntry(nextToken(), a, priority, LocalDateTime.now(), false);
        waiting.add(entry);
        save();
        return entry;
    }

    @Override
    public QueueEntry callNext() {
        QueueEntry next = waiting.poll();                // most urgent first
        if (next == null) throw new IllegalArgumentException("No patients waiting");
        next.setCalled(true);
        called.add(next);
        save();
        return next;
    }

    @Override
    public void start(QueueEntry entry) {
        requireCalled(entry);
        appointments.start(entry.getAppointment());      // State: CHECKED_IN → IN_PROGRESS
        startedAt.put(entry.getAppointment().getID(), LocalDateTime.now());
        called.remove(entry);
        save();
    }

    @Override
    public void noShow(QueueEntry entry) {
        requireCalled(entry);
        appointments.noShow(entry.getAppointment());     // State: CHECKED_IN → NO_SHOW
        called.remove(entry);
        save();
    }

    @Override
    public int completeFinished() {
        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Appointment a : getInProgress()) {
            // started time if known; otherwise (e.g. after a restart) the scheduled time
            LocalDateTime start = startedAt.getOrDefault(a.getID(), LocalDateTime.of(a.getDate(), a.getTime()));
            if (!now.isBefore(start.plusSeconds(CONSULTATION_SECONDS))) {
                appointments.complete(a);                // State: IN_PROGRESS → COMPLETED
                startedAt.remove(a.getID());
                count++;
            }
        }
        return count;
    }

    // ───── helpers ─────

    private void requireCalled(QueueEntry entry) {
        if (entry == null) throw new IllegalArgumentException("Select a called patient first");
        if (!called.contains(entry)) throw new IllegalArgumentException("This patient has not been called");
    }

    private int nextToken() {
        int max = 0;
        for (QueueEntry e : waiting) max = Math.max(max, e.getToken());
        for (QueueEntry e : called)  max = Math.max(max, e.getToken());
        return max + 1;
    }

    private void save() {
        ArrayList<QueueEntry> all = new ArrayList<>(waiting);
        all.addAll(called);
        new QueueWriteAdapter().writeEntities(all, FILE);
    }
}