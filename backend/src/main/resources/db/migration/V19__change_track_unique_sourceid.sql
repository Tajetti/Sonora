ALTER TABLE tracks
    ADD CONSTRAINT uk_tracks_source_id UNIQUE (source_id);