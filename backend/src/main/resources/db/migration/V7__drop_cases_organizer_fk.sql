-- Organizer is in place2Books database so we drop the foreign key pointing to it --

ALTER TABLE cases DROP COMSTRAINT cases_organizer_id_fkey;
