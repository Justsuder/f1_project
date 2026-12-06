package cz.vsb.dbs.f1.DTO;

import java.time.LocalDate;

public record DriverDto(
        Integer driverId,
        int teamId,
        String firstName,
        String lastName,
        int number,
        LocalDate birthday,
        String nationality,
        Integer championshipWins,
        boolean isActive
) {}
