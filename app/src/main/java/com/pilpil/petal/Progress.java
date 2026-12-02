package com.pilpil.petal;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.Set;

/** Local calendar dates are the identity of a check-in; no streak is ever reset. */
final class Progress {
    static boolean canCheckIn(LocalDateTime now, Set<String> dates) {
        return now.getHour() >= 19 && !dates.contains(now.toLocalDate().toString());
    }
    static LocalDate monday(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
    static long secondsUntilEvening(LocalDateTime now) {
        LocalDateTime target = now.toLocalDate().atTime(19, 0);
        if (!now.isBefore(target)) target = target.plusDays(1);
        return Duration.between(now, target).getSeconds();
    }
    static int weekCount(LocalDate date, Set<String> dates) {
        int count = 0;
        for (int i = 0; i < 7; i++) if (dates.contains(monday(date).plusDays(i).toString())) count++;
        return count;
    }
}
