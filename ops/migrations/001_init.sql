CREATE TABLE IF NOT EXISTS schema_migrations (
    version TEXT PRIMARY KEY,
    applied_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS words (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    main_word TEXT NOT NULL UNIQUE,
    category TEXT NOT NULL,
    difficulty TEXT NOT NULL CHECK (difficulty IN ('sade', 'orta', 'cetin')),
    language TEXT NOT NULL DEFAULT 'azerbaycan',
    prohibited_words TEXT NOT NULL
);

INSERT OR IGNORE INTO words (main_word, category, difficulty, language, prohibited_words) VALUES
    ('Telefon', 'Əşya', 'sade', 'azerbaycan', '["Zəng","Mobil","Ekran","Nömrə"]'),
    ('Kitab', 'Əşya', 'sade', 'azerbaycan', '["Oxumaq","Səhifə","Roman","Vərəq"]'),
    ('Kompüter', 'Əşya', 'orta', 'azerbaycan', '["Ekran","Klaviatura","İnternet","Siçan"]'),
    ('Mikroskop', 'Əşya', 'cetin', 'azerbaycan', '["Kiçik","Böyütmək","Laboratoriya","Hüceyrə"]'),
    ('Dəniz', 'Yer', 'sade', 'azerbaycan', '["Su","Dalğa","Çimərlik","Qum"]'),
    ('Kitabxana', 'Yer', 'orta', 'azerbaycan', '["Kitab","Oxumaq","Sakit","Rəf"]'),
    ('Rəsədxana', 'Yer', 'cetin', 'azerbaycan', '["Ulduz","Teleskop","Astronomiya","Səma"]'),
    ('Plov', 'Yemək', 'sade', 'azerbaycan', '["Düyü","Zəfəran","Qazmaq","Milli"]'),
    ('Paxlava', 'Yemək', 'orta', 'azerbaycan', '["Şirniyyat","Novruz","Qoz","Şərbət"]'),
    ('Ləvəngi', 'Yemək', 'cetin', 'azerbaycan', '["Qoz","Soğan","Toyuq","Lənkəran"]'),
    ('Pişik', 'Heyvan', 'sade', 'azerbaycan', '["Miyav","Ev","Siçan","Bığ"]'),
    ('Zürafə', 'Heyvan', 'orta', 'azerbaycan', '["Uzun","Boyun","Afrika","Yarpaq"]'),
    ('Xameleon', 'Heyvan', 'cetin', 'azerbaycan', '["Rəng","Dəyişmək","Kərtənkələ","Gizlənmək"]');
