package cz.vsb.dbs.f1.service;

import cz.vsb.dbs.f1.DAO.DriverDao;
import cz.vsb.dbs.f1.DAO.RaceDao;
import cz.vsb.dbs.f1.DAO.RaceResultDao;
import cz.vsb.dbs.f1.DTO.RaceResultDto;

import java.sql.Connection;
import java.sql.SQLException;

public class RaceResultService {
    private final DriverDao driverDao;
    private final RaceDao raceDao;
    private final RaceResultDao resultDao;

    public RaceResultService(DriverDao driverDao, RaceDao raceDao, RaceResultDao resultDao) {
        this.driverDao = driverDao;
        this.raceDao = raceDao;
        this.resultDao = resultDao;
    }

    // 3.1 Netriviální transakční funkce: Zapsání výsledku jezdce v závodě
    public int recordResult(Connection conn, RaceResultDto r) throws SQLException {
        if (r.startingPosition() < 1 || r.lapNumber() < 0) {
            throw new IllegalArgumentException("Neplatná startovní pozice nebo počet kol.");
        }
        if (r.isClassified() && (r.finishingPosition() == null || r.finishingPosition() < 1)) {
            throw new IllegalArgumentException("Klasifikovaný jezdec musí mít platnou cílovou pozici.");
        }
        if (!r.isClassified() && (r.finishingPosition() != null || r.durationSeconds() != null)) {
            throw new IllegalArgumentException("Neklasifikovaný jezdec (DNF) nesmí mít cílovou pozici ani čas.");
        }

        boolean prevAutoCommit = conn.getAutoCommit();
        int prevIsolation = conn.getTransactionIsolation();
        conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        conn.setAutoCommit(false);

        try {
            if (!driverDao.lockAndCheckActive(conn, r.driverId())) {
                throw new IllegalStateException("Neplatný nebo neaktivní jezdec.");
            }
            if (!raceDao.lockAndExists(conn, r.raceId())) {
                throw new IllegalStateException("Závod neexistuje.");
            }
            if (resultDao.hasConflict(conn, r)) {
                throw new IllegalStateException("Konflikt výsledku (duplicita nebo obsazená pozice).");
            }

            int newId = resultDao.insert(conn, r);
            conn.commit();
            return newId;
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(prevAutoCommit);
            conn.setTransactionIsolation(prevIsolation);
        }
    }
}
