-- Apply only after auditing public.participants for invalid phone values and
-- duplicate numbers using the canonical expression in TEST_PLAN.md.
-- The transaction preserves the existing constraint and index if validation
-- or unique-index creation fails.
BEGIN;

ALTER TABLE public.participants
    DROP CONSTRAINT IF EXISTS chk_participant_phone;

ALTER TABLE public.participants
    DROP CONSTRAINT IF EXISTS chk_participant_phone_ten_digits;

ALTER TABLE public.participants
    ADD CONSTRAINT chk_participant_phone_ten_digits
    CHECK (
        (
            CASE
                WHEN LEFT(REGEXP_REPLACE(
                    BTRIM(phone_number),
                    '[[:space:]()./-]',
                    '',
                    'g'
                ), 3) = '+46'
                THEN SUBSTRING(REGEXP_REPLACE(
                    BTRIM(phone_number),
                    '[[:space:]()./-]',
                    '',
                    'g'
                ) FROM 4)
                ELSE REGEXP_REPLACE(
                    BTRIM(phone_number),
                    '[[:space:]()./-]',
                    '',
                    'g'
                )
            END
        ) ~ '^[0-9]{10}$'
    ) NOT VALID;

ALTER TABLE public.participants
    VALIDATE CONSTRAINT chk_participant_phone_ten_digits;

DROP INDEX IF EXISTS public.uq_participant_phone_number;

CREATE UNIQUE INDEX uq_participant_phone_number
    ON public.participants (
        (CASE
            WHEN LEFT(REGEXP_REPLACE(
                BTRIM(phone_number),
                '[[:space:]()./-]',
                '',
                'g'
            ), 3) = '+46'
            THEN SUBSTRING(REGEXP_REPLACE(
                BTRIM(phone_number),
                '[[:space:]()./-]',
                '',
                'g'
            ) FROM 4)
            ELSE REGEXP_REPLACE(
                BTRIM(phone_number),
                '[[:space:]()./-]',
                '',
                'g'
            )
        END)
    );

COMMIT;
