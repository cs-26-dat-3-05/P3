-- Changed the case table so that organizer doesnt have to be found for there to be a case with a not yet found organizer --
-- Its just a guard against the organizer not being typed in, mustyped whatever in p2b's own database while still keeping the failed payout from the api call --
-- Same goes for event --

ALTER TABLE cases
    ALTER COLUMN organizer_id DROP NOT NULL,
    ALTER COLUMN event_id DROP NOT NULL;
