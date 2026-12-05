CREATE TABLE IF NOT EXISTS "Account"
(
    "id"                   INTEGER      NOT NULL,
    "name"                 VARCHAR(255) NOT NULL,
    "balanceReference"     INTEGER      NOT NULL DEFAULT 0,
    "balanceReferenceDate" date         NOT NULL,
    "balance"              INTEGER      NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);

-- Datumswerte werden von Hibernate als Epoch-Millisekunden gespeichert.
-- Stichtag: Tag vor dem ältesten Umsatz, damit alle Altdaten in den Kontostand einfließen.
INSERT INTO "Account" (name, balanceReference, balanceReferenceDate, balance)
VALUES ('Checking bank account',
        0,
        COALESCE((SELECT MIN(date) FROM "UniqueTurnover") - 86400000, CAST(strftime('%s', 'now') AS INTEGER) * 1000),
        COALESCE((SELECT SUM(CASE WHEN direction = 'IN' THEN value ELSE -value END) FROM "UniqueTurnoverInformation"), 0));

-- SQLite erlaubt bei ADD COLUMN mit REFERENCES nur NULL als Default, daher nullable
ALTER TABLE "FixedTurnover"
    ADD COLUMN "account_id" INTEGER REFERENCES "Account" ("id");
ALTER TABLE "FixedTurnover"
    ADD COLUMN "target_account_id" INTEGER REFERENCES "Account" ("id");
-- noinspection SqlWithoutWhere
UPDATE "FixedTurnover"
SET account_id = (SELECT id FROM "Account" WHERE name = 'Checking bank account');

-- SQLite erlaubt bei ADD COLUMN mit REFERENCES nur NULL als Default, daher nullable
ALTER TABLE "UniqueTurnover"
    ADD COLUMN "account_id" INTEGER REFERENCES "Account" ("id");
ALTER TABLE "UniqueTurnover"
    ADD COLUMN "target_account_id" INTEGER REFERENCES "Account" ("id");
-- noinspection SqlWithoutWhere
UPDATE "UniqueTurnover"
SET account_id = (SELECT id FROM "Account" WHERE name = 'Checking bank account');

ALTER TABLE "AccountTurnover"
    ADD COLUMN "account_id" INTEGER REFERENCES "Account" ("id");
-- noinspection SqlWithoutWhere
UPDATE "AccountTurnover"
SET account_id = (SELECT id FROM "Account" WHERE name = 'Checking bank account');