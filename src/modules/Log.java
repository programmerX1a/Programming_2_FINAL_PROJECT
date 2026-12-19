package modules;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// One entry of the session's activity log: what happened and when
public class Log {
    private final String description;
    private final LocalDateTime time;

    public Log(String description) {
        this(description, LocalDateTime.now());
    }

    public Log(String description, LocalDateTime time) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("Log description is required");
        if (time == null)
            throw new IllegalArgumentException("Log time is required");
        this.description = description.trim();
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTime() {
        return time;
    }

    @Override
    public String toString() {
        return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "  " + description;
    }
}
