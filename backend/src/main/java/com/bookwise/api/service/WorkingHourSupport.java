package com.bookwise.api.service;

import com.bookwise.api.entity.WorkingHour;

import java.time.*;
import java.time.zone.ZoneOffsetTransition;
import java.util.List;

public final class WorkingHourSupport {

    private WorkingHourSupport() {
    }

    public static boolean isWithinWorkingHours(
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            ZoneId zoneId,
            List<WorkingHour> workingHours) {

        if (!endAt.isAfter(startAt)) {
            return false;
        }

        LocalDate date = startAt.atZoneSameInstant(zoneId).toLocalDate();

        Instant start = startAt.toInstant();
        Instant end = endAt.toInstant();

        while (start.isBefore(end)) {

            ZoneOffset offset = zoneId.getRules().getOffset(start);

            ZoneOffsetTransition transition =
                    zoneId.getRules().nextTransition(start);

            Instant segmentEnd = end;

            if (transition != null
                    && transition.getInstant().isBefore(end)) {

                segmentEnd = transition.getInstant();
            }

            LocalDateTime localStart =
                    LocalDateTime.ofInstant(start, offset);

            LocalDateTime localEnd =
                    LocalDateTime.ofInstant(segmentEnd, offset);

            if (!localStart.toLocalDate().equals(date)
                    || localEnd.isAfter(date.plusDays(1).atStartOfDay())
                    || !isCovered(localStart, localEnd, date, workingHours)) {

                return false;
            }

            start = segmentEnd;
        }

        return true;
    }

    private static boolean isCovered(
            LocalDateTime start,
            LocalDateTime end,
            LocalDate date,
            List<WorkingHour> workingHours) {

        LocalDateTime coveredUntil = start;

        for (WorkingHour workingHour : workingHours) {

            LocalDateTime hourStart = date.atStartOfDay()
                    .plusMinutes(workingHour.getStartMinute());

            LocalDateTime hourEnd = date.atStartOfDay()
                    .plusMinutes(workingHour.getEndMinute());

            if (!hourEnd.isAfter(coveredUntil)) {
                continue;
            }

            if (hourStart.isAfter(coveredUntil)) {
                return false;
            }

            coveredUntil = hourEnd;

            if (!coveredUntil.isBefore(end)) {
                return true;
            }
        }

        return false;
    }
}