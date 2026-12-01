package app.virtual_workspace.timer.dtos.analytics;

import java.time.LocalDate;

/** Used for native SQL date_trunc results (daily, weekly, monthly breakdowns). */
public interface FocusBreakdownProjection {
    LocalDate getDate();
    Long getFocusSeconds();
}
