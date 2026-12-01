CREATE TABLE links (
  id BIGINT GENERATED ALWAYS AS IDENTITY,
  original_url TEXT NOT NULL,
  short_code VARCHAR(6) NOT NULL,
  stats_token VARCHAR(32) NOT NULL,
  created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
  PRIMARY KEY(id),
  UNIQUE(short_code),
  UNIQUE(stats_token)
);
