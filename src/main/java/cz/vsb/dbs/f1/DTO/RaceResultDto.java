package cz.vsb.dbs.f1.DTO;

public record RaceResultDto(
        Integer resultId,
        int raceId,
        int driverId,
        int startingPosition,
        Integer finishingPosition,
        int lapNumber,
        Double durationSeconds,
        boolean isClassified
) {}
