package cz.vsb.dbs.f1;

import cz.vsb.dbs.f1.DAO.*;
import cz.vsb.dbs.f1.DTO.*;
import cz.vsb.dbs.f1.service.RaceResultService;
import java.sql.Connection;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) throws Exception {
        DriverDao driverDao = new DriverDao();
        RaceDao raceDao = new RaceDao();
        RaceResultDao resultDao = new RaceResultDao();
        RaceResultService resultService = new RaceResultService(driverDao, raceDao, resultDao);

        try (Connection conn = Database.connect()) {
            System.out.println("=== 1. CRUD NAD TABULKOU DRIVERS ===");
            int newDriverId = driverDao.insert(conn, new DriverDto(
                    null, 1, "Roman", "Staněk", 99, LocalDate.of(2004, 2, 25), "Czech", 0, true));
            System.out.println("1.1 Vložen jezdec ID: " + newDriverId);
            System.out.println("1.2 Počet jezdců v DB: " + driverDao.findAll(conn).size());
            System.out.println("1.3 Detail jezdce: " + driverDao.findById(conn, newDriverId).orElseThrow());

            boolean driverUpdated = driverDao.update(conn, new DriverDto(
                    newDriverId, 2, "Roman", "Staněk", 99, LocalDate.of(2004, 2, 25), "Czech", 1, true));
            System.out.println("1.4 Jezdec upraven: " + driverUpdated);
            System.out.println("1.5 Smazání historického jezdce s výsledky (ID 1): " + driverDao.delete(conn, 1));

            System.out.println("\n=== 2. CRUD NAD TABULKOU RACES ===");
            int newRaceId = raceDao.insert(conn, new RaceDto(
                    null, 1, "Testovací GP Brna", 2026, LocalDate.of(2026, 8, 15)));
            System.out.println("2.1 Vložen závod ID: " + newRaceId);
            System.out.println("2.2 Počet závodů v DB: " + raceDao.findAll(conn).size());
            System.out.println("2.3 Detail závodu: " + raceDao.findById(conn, newRaceId).orElseThrow());

            boolean raceUpdated = raceDao.update(conn, new RaceDto(
                    newRaceId, 1, "Velká cena Masarykova okruhu", 2026, LocalDate.of(2026, 8, 16)));
            System.out.println("2.4 Závod upraven: " + raceUpdated);

            System.out.println("\n=== 3. NETRIVIÁLNI FUNKCE + CRUD NAD RACE_RESULTS ===");
            int resultId = resultService.recordResult(conn, new RaceResultDto(
                    null, newRaceId, newDriverId, 3, 1, 55, 5120.45, true));
            System.out.println("3.1 Výsledek zapsán v transakci, ID: " + resultId);

            // 3.1 Test zamítnutí
            try {
                resultService.recordResult(conn, new RaceResultDto(
                        null, newRaceId, newDriverId, 4, 2, 55, 5130.00, true));
            } catch (Exception e) {
                System.out.println("3.1 Očekávané zamítnutí duplicity: " + e.getMessage());
            }

            // 3.1 Test zamítnutí
            try {
                resultService.recordResult(conn, new RaceResultDto(
                        null, newRaceId, 1, 1, 1, 55, 5119.00, true));
            } catch (Exception e) {
                System.out.println("3.1 Očekávané zamítnutí obsazené pozice: " + e.getMessage());
            }

            System.out.println("3.2 Počet výsledků závodu: " + resultDao.findByRaceId(conn, newRaceId).size());
            System.out.println("3.3 Detail výsledku: " + resultDao.findById(conn, resultId).orElseThrow());

            boolean resultUpdated = resultDao.update(conn, new RaceResultDto(
                    resultId, newRaceId, newDriverId, 3, 2, 55, 5125.45, true));
            System.out.println("3.4 Výsledek upraven (penalizace +5s, 2. místo): " + resultUpdated);

            System.out.println("\n=== ÚKLID TESTOVACÍCH DAT ===");
            System.out.println("3.5 Smazání testovacího výsledku: " + resultDao.delete(conn, resultId));
            System.out.println("2.5 Smazání testovacího závodu: " + raceDao.delete(conn, newRaceId));
            System.out.println("1.5 Smazání testovacího jezdce: " + driverDao.delete(conn, newDriverId));
        }
    }
}
