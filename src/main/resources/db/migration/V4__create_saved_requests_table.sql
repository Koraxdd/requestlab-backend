CREATE TABLE saved_requests
(
    id            UUID PRIMARY KEY,
    collection_id UUID          NOT NULL,
    name          VARCHAR(100)  NOT NULL,
    method        VARCHAR(10)   NOT NULL,
    url           VARCHAR(2048) NOT NULL,
    headers       JSONB         NOT NULL DEFAULT '[]'::jsonb,
    body          TEXT,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CONSTRAINT fk_saved_requests_collection
        FOREIGN KEY (collection_id) REFERENCES collections (id) ON DELETE CASCADE
);

CREATE INDEX idx_saved_requests_collection_id ON saved_requests (collection_id);