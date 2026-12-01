CREATE TABLE access_logs (
  id BIGINT GENERATED ALWAYS AS IDENTITY,
  link_id BIGINT NOT NULL,
  accessed_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
  referrer TEXT,
  user_agent TEXT,
  browser VARCHAR(50),
  os VARCHAR(50),
  device VARCHAR(20),
  language VARCHAR(35),
  PRIMARY KEY(id),
  FOREIGN KEY(link_id) REFERENCES links(id)
);

CREATE INDEX access_logs_link_id_idx ON access_logs(link_id);

