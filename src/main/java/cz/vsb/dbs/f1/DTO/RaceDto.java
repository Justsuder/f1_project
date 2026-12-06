package cz.vsb.dbs.f1.DTO;

import java.time.LocalDate;

public record RaceDto(
        Integer raceId,
        int circuitId,
        String name,
        Integer seasonYear,
        LocalDate raceDate
) {}
