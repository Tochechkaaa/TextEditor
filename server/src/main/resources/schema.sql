CREATE TABLE IF NOT EXISTS snippets (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    trigger_word TEXT NOT NULL,
    body         TEXT NOT NULL,
    language     TEXT NOT NULL DEFAULT 'any',
    UNIQUE (trigger_word, language)
);
