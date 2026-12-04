# Minispecifikace: Zapsání výsledku jezdce v závodě
Vstupy: #race_id, #driver_id, #starting_position, #finishing_position, #lap_number, #duration_seconds, #is_classified.
Výstup: #result_id při úspěchu, nebo popis chyby při zamítnutí.
## Ověř vstupní parametry v aplikaci:
1. Pokud chybí #race_id, #driver_id, #starting_position, #lap_number nebo #is_classified, vrať chybu vstupu bez zahájení transakce.
2. Pokud #starting_position < 1 nebo #lap_number < 0, vrať chybu vstupu.
3. Pokud #is_classified = true a (#finishing_position IS NULL nebo #finishing_position < 1), vrať chybu nekonzistentní klasifikace.
4. Pokud #is_classified = false a (#finishing_position IS NOT NULL nebo #duration_seconds IS NOT NULL), vrať chybu nekonzistentního DNF záznamu.

1. Zahaj transakci s izolační úrovní READ COMMITTED:
 ```sql
BEGIN ISOLATION LEVEL READ COMMITTED;
```

2. Načti a uzamkni jezdce:
```sql
SELECT is_active
FROM f1.drivers
WHERE driver_id = #driver_id
FOR UPDATE;
```
Pokud řádek neexistuje nebo is_active = false, proveď ROLLBACK a vrať chybu „Jezdec neexistuje nebo není aktivní“.

3. Načti a uzamkni závod:
```sql
SELECT race_id
FROM f1.races
WHERE race_id = #race_id
FOR KEY SHARE;
```
Pokud řádek neexistuje, proveď ROLLBACK a vrať chybu „Závod neexistuje“.

4. Ověř duplicitu výsledku jezdce a obsazenost cílové pozice:
```sql
SELECT result_id
FROM f1.race_results
WHERE race_id = #race_id AND driver_id = #driver_id
FOR UPDATE;
```
Pokud řádek existuje, proveď ROLLBACK a vrať chybu „Výsledek jezdce pro tento závod je již zapsán“.

Pokud #is_classified = true, zkontroluj obsazenost cílové pozice:
```sql
SELECT result_id
FROM f1.race_results
WHERE race_id = #race_id AND finishing_position = #finishing_position
FOR UPDATE;
```
Pokud řádek existuje, proveď ROLLBACK a vrať chybu „Cílová pozice je v tomto závodě již obsazena“.

5. Vlož nový výsledek závodu a ulož vrácené ID do #result_id:
```sql
INSERT INTO f1.race_results (
    race_id, driver_id, starting_position, finishing_position,
    lap_number, duration_seconds, is_classified
)
VALUES (
    #race_id, #driver_id, #starting_position, #finishing_position,
    #lap_number, #duration_seconds, #is_classified
)
RETURNING result_id;
```

7. Proveď COMMIT. Teprve po úspěšném potvrzení vrať #result_id.

8. Při databázové chybě nebo konfliktu unikátního klíče (race_id, driver_id) proveď ROLLBACK a oznam chybu. Při ztrátě spojení během COMMIT je výsledek neznámý a před opakováním je nutné ověřit stav v databázi.
