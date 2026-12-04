## Zapsání výsledku jezdce v závodě
# Účel
Sportovní komisař (nebo administrátor systému) zapíše výsledek konkrétního aktivního jezdce v konkrétním závodě do tabulky f1.race_results. 
Funkce zajišťuje datovou konzistenci výsledkové listiny i při souběžném zadávání dat více komisaři.

# Vstupy a výstupy
- Vstupy: race_id, driver_id, starting_position, finishing_position (může být NULL při DNF), lap_number, duration_seconds (může být NULL), is_classified.
- Úspěch: Vygenerované result_id nově uloženého záznamu.
- Neúspěch: Srozumitelné oznámení chyby vstupu, neexistujícího či neaktivního jezdce, neexistujícího závodu, duplicitního záznamu jezdce, již obsazené cílové pozice nebo databázové chyby.

# Pravidla funkce
1. Identifikátory race_id, driver_id, starting_position, lap_number a příznak is_classified musí být zadány a hodnoty musí dávat smysl (startovní pozice $\ge 1$, počet kol $\ge 0$).
2. Pokud je jezdec klasifikován (is_classified = true), musí být zadána kladná cílová pozice (finishing_position >= 1). Pokud klasifikován není (is_classified = false, tj. DNF), musí být finishing_position i duration_seconds rovny NULL.
3. Jezdec musí v databázi existovat a mít příznak drivers.is_active = true; závod musí v databázi existovat.
4. Jeden jezdec může mít v rámci jednoho závodu zapsán pouze jeden výsledek (vynuceno logikou funkce i databázovým omezením UNIQUE (race_id, driver_id)).
5. Dva různí klasifikovaní jezdci nesmí mít v jednom závodě stejnou cílovou pozici (finishing_position).

# Transakce a souběh
Služba předá požadavek DAO vrstvě, která řídí jednu databázovou transakci s izolační úrovní READ COMMITTED na jednom spojení:
1. Načte jezdce pomocí SELECT ... FOR UPDATE, ověří jeho existenci a aktivitu. Zámek drží do konce transakce.
2. Načte závod pomocí SELECT ... FOR KEY SHARE, čímž chrání záznam závodu před smazáním po dobu běhu transakce.
3. Pomocí SELECT ... FOR UPDATE zkontroluje v tabulce f1.race_results, zda již neexistuje výsledek pro dvojici (race_id, driver_id) a zda není zadaná cílová pozice v tomto závodě již obsazena.
4. Vloží záznam a provede COMMIT. Při porušení pravidel nebo databázové chybě provede ROLLBACK. Pořadí zamykání je pevně dané (drivers $\rightarrow$ races $\rightarrow$ race_results), čímž se předchází vzniku uváznutí (deadlocku).
