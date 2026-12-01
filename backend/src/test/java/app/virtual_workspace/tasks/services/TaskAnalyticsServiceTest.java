package app.virtual_workspace.tasks.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import app.virtual_workspace.tasks.dtos.analytics.DailyTaskCountDto;
import app.virtual_workspace.tasks.dtos.analytics.DailyTaskCountProjection;
import app.virtual_workspace.tasks.dtos.analytics.TaskAnalyticsResponseDto;
import app.virtual_workspace.tasks.dtos.analytics.TaskSummaryProjection;
import app.virtual_workspace.tasks.repositories.TaskRepository;

@ExtendWith(MockitoExtension.class)
class TaskAnalyticsServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskAnalyticsService taskAnalyticsService;

    @Test
    void getAnalytics_mapsLocalDateDailyTaskBreakdown() {
        Long userId = 1L;
        Instant from = Instant.parse("2026-11-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-01T00:00:00Z");

        TaskSummaryProjection summary = mock(TaskSummaryProjection.class);
        when(summary.getTotalTasks()).thenReturn(5L);
        when(summary.getCompletedTasks()).thenReturn(3L);
        when(summary.getPendingTasks()).thenReturn(2L);
        when(taskRepository.findTaskSummary(userId, from, to)).thenReturn(summary);

        DailyTaskCountProjection dailyProjection = mock(DailyTaskCountProjection.class);
        when(dailyProjection.getDate()).thenReturn(LocalDate.of(2026, 11, 20));
        when(dailyProjection.getCreated()).thenReturn(2L);
        when(dailyProjection.getCompleted()).thenReturn(1L);
        when(taskRepository.findDailyTaskBreakdown(userId, from, to)).thenReturn(List.of(dailyProjection));
        when(taskRepository.findOldestPendingTasks(userId, org.springframework.data.domain.PageRequest.of(0, 5)))
                .thenReturn(List.of());

        TaskAnalyticsResponseDto result = taskAnalyticsService.getAnalytics(userId, from, to);

        assertThat(result.dailyBreakdown())
                .containsExactly(new DailyTaskCountDto(LocalDate.of(2026, 11, 20), 2L, 1L));
    }
}
