package app.virtual_workspace.tasks.dtos.analytics;

import java.time.LocalDate;

/**
 * Native SQL projection for the daily task breakdown.
 * "date" is the truncated day; "created" uses created_at; "completed" uses completed_at.
 */
public interface DailyTaskCountProjection {
    LocalDate getDate();
    Long getCreated();
    Long getCompleted();
}
