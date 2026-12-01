package app.virtual_workspace.timer.services;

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

import app.virtual_workspace.timer.dtos.analytics.DailyFocusDto;
import app.virtual_workspace.timer.dtos.analytics.FocusBreakdownProjection;
import app.virtual_workspace.timer.dtos.analytics.MonthlyFocusDto;
import app.virtual_workspace.timer.dtos.analytics.TimerAnalyticsResponseDto;
import app.virtual_workspace.timer.dtos.analytics.TimerSummaryProjection;
import app.virtual_workspace.timer.dtos.analytics.WeeklyFocusDto;
import app.virtual_workspace.timer.repositories.TimerSessionRepository;

@ExtendWith(MockitoExtension.class)
class TimerSessionAnalyticsServiceTest {

    @Mock
    private TimerSessionRepository timerSessionRepository;

    @InjectMocks
    private TimerSessionAnalyticsService timerSessionAnalyticsService;

    @Test
    void getAnalytics_mapsLocalDateBreakdownsWithoutConversion() {
        Long userId = 1L;
        Instant from = Instant.parse("2026-11-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-01T00:00:00Z");

        TimerSummaryProjection summary = mock(TimerSummaryProjection.class);
        when(summary.getTotalSessions()).thenReturn(3L);
        when(summary.getTotalFocusSeconds()).thenReturn(1800L);
        when(summary.getLongestSessionSeconds()).thenReturn(900L);
        when(summary.getAvgSessionSeconds()).thenReturn(600.0);
        when(timerSessionRepository.findTimerSummary(userId, from, to)).thenReturn(summary);

        FocusBreakdownProjection dailyProjection = projection(LocalDate.of(2026, 11, 20), 600L);
        FocusBreakdownProjection weeklyProjection = projection(LocalDate.of(2026, 11, 16), 1200L);
        FocusBreakdownProjection monthlyProjection = projection(LocalDate.of(2026, 11, 1), 1800L);
        when(timerSessionRepository.findDailyFocusBreakdown(userId, from, to)).thenReturn(List.of(dailyProjection));
        when(timerSessionRepository.findWeeklyFocusBreakdown(userId, from, to)).thenReturn(List.of(weeklyProjection));
        when(timerSessionRepository.findMonthlyFocusBreakdown(userId, from, to)).thenReturn(List.of(monthlyProjection));
        when(timerSessionRepository.findPerRoomFocusBreakdown(userId, from, to)).thenReturn(List.of());

        TimerAnalyticsResponseDto result = timerSessionAnalyticsService.getAnalytics(userId, from, to);

        assertThat(result.dailyBreakdown()).containsExactly(new DailyFocusDto(LocalDate.of(2026, 11, 20), 600L));
        assertThat(result.weeklyBreakdown()).containsExactly(new WeeklyFocusDto(LocalDate.of(2026, 11, 16), 1200L));
        assertThat(result.monthlyBreakdown()).containsExactly(new MonthlyFocusDto(LocalDate.of(2026, 11, 1), 1800L));
    }

    private static FocusBreakdownProjection projection(LocalDate date, Long focusSeconds) {
        FocusBreakdownProjection projection = mock(FocusBreakdownProjection.class);
        when(projection.getDate()).thenReturn(date);
        when(projection.getFocusSeconds()).thenReturn(focusSeconds);
        return projection;
    }
}
