package com.pilpil.petal;

import org.junit.Test;
import java.time.*;
import java.util.*;
import static org.junit.Assert.*;

public class ProgressTest {
    @Test public void eveningWindowHasExactBoundaries() {
        Set<String> empty = Collections.emptySet();
        assertFalse(Progress.canCheckIn(LocalDateTime.parse("2026-12-02T18:59:59"), empty));
        assertTrue(Progress.canCheckIn(LocalDateTime.parse("2026-12-02T19:00:00"), empty));
        assertTrue(Progress.canCheckIn(LocalDateTime.parse("2026-12-02T23:59:59"), empty));
        assertFalse(Progress.canCheckIn(LocalDateTime.parse("2026-12-03T00:00:00"), empty));
    }
    @Test public void cannotLogTwiceButCanLogNextEvening() {
        Set<String> dates = Set.of("2026-12-02");
        assertFalse(Progress.canCheckIn(LocalDateTime.parse("2026-12-02T20:00:00"), dates));
        assertTrue(Progress.canCheckIn(LocalDateTime.parse("2026-12-03T19:00:00"), dates));
    }
    @Test public void weeksStartMondayAcrossYearBoundary() {
        assertEquals(LocalDate.parse("2025-12-29"), Progress.monday(LocalDate.parse("2026-01-04")));
        assertEquals(2, Progress.weekCount(LocalDate.parse("2026-01-04"), Set.of("2025-12-28", "2025-12-29", "2026-01-04", "2026-01-05")));
    }
    @Test public void countdownTargetsLocalEvening() {
        assertEquals(1, Progress.secondsUntilEvening(LocalDateTime.parse("2026-12-02T18:59:59")));
        assertEquals(19 * 3600, Progress.secondsUntilEvening(LocalDateTime.parse("2026-12-03T00:00:00")));
    }
}
