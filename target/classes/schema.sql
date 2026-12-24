-- Hibernate ddl-auto=update does not alter existing CHECK constraints.
-- Keep applications.status in sync with ApplicationStatus (PENDING, APPROVED, REJECTED, CANCELLED).
ALTER TABLE applications DROP CONSTRAINT IF EXISTS applications_status_check;
ALTER TABLE applications ADD CONSTRAINT applications_status_check
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'));
