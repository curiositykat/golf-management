# Scorecard schema changes

The scorecard API requires the following changes to the externally managed MySQL schema. These are intentionally not Flyway migrations.

```sql
ALTER TABLE Scorecard DROP FOREIGN KEY FK_SCORECARD_MATCHHISTORY;
ALTER TABLE Scorecard ADD COLUMN PAR INT NULL AFTER MATCH_STATS_ID;
UPDATE Scorecard SET PAR = 72 WHERE PAR IS NULL;
ALTER TABLE Scorecard MODIFY COLUMN PAR INT NOT NULL;
ALTER TABLE Scorecard MODIFY COLUMN DATE_PLAYED DATETIME NOT NULL;
```

`MATCH_HISTORY_ID` remains `CHAR(36) NOT NULL`, but is a standalone, server-generated scorecard round identifier. Replace the example `PAR = 72` backfill with verified historical values where available before enforcing `NOT NULL`.
