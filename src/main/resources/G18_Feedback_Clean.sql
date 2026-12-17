-- Run in a new SQLite database.
PRAGMA foreign_keys = ON;
BEGIN;

CREATE TABLE modules (
    module_code TEXT PRIMARY KEY NOT NULL,
    module_name TEXT NOT NULL
);
CREATE TABLE lecturers (
    lecturer_id TEXT PRIMARY KEY NOT NULL,
    lecturer_name TEXT NOT NULL,
    email TEXT
);
CREATE TABLE module_lecturers (
    module_code TEXT NOT NULL REFERENCES modules(module_code),
    lecturer_id TEXT NOT NULL REFERENCES lecturers(lecturer_id),
    teaching_section TEXT NOT NULL,
    is_lic INTEGER CHECK (is_lic IN (0,1)),
    PRIMARY KEY (module_code, lecturer_id)
);
CREATE TABLE semesters (
    semester_id TEXT PRIMARY KEY NOT NULL,
    academic_year INTEGER NOT NULL,
    semester_number INTEGER NOT NULL CHECK (semester_number IN (1,2))
);
CREATE TABLE feedback_sessions (
    session_id TEXT PRIMARY KEY NOT NULL,
    module_code TEXT NOT NULL,
    lecturer_id TEXT NOT NULL,
    semester_id TEXT NOT NULL REFERENCES semesters(semester_id),
    study_level INTEGER NOT NULL CHECK (study_level > 0),
    feedback_period TEXT NOT NULL CHECK (feedback_period IN ('MID','END')),
    opens_at TEXT NOT NULL,
    closes_at TEXT NOT NULL,
    enrolment INTEGER NOT NULL CHECK (enrolment > 0),
    status TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED')),
    CHECK (julianday(opens_at) IS NOT NULL AND julianday(closes_at) IS NOT NULL AND julianday(closes_at) > julianday(opens_at)),
    FOREIGN KEY (module_code, lecturer_id) REFERENCES module_lecturers(module_code, lecturer_id)
);
CREATE TABLE questions (
    question_id TEXT PRIMARY KEY NOT NULL,
    question_type TEXT NOT NULL CHECK (question_type IN ('RATING','MCQ','TEXT')),
    section_name TEXT NOT NULL,
    prompt TEXT NOT NULL,
    active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1)),
    UNIQUE (question_id, question_type)
);
CREATE TABLE mcq_options (
    question_id TEXT NOT NULL,
    option_letter TEXT NOT NULL,
    option_text TEXT NOT NULL,
    question_type TEXT NOT NULL DEFAULT 'MCQ' CHECK (question_type = 'MCQ'),
    PRIMARY KEY (question_id, option_letter),
    FOREIGN KEY (question_id, question_type) REFERENCES questions(question_id, question_type)
);
CREATE TABLE session_questions (
    session_id TEXT NOT NULL REFERENCES feedback_sessions(session_id),
    question_id TEXT NOT NULL REFERENCES questions(question_id),
    required INTEGER NOT NULL DEFAULT 1 CHECK (required IN (0,1)),
    display_order INTEGER NOT NULL CHECK (display_order > 0),
    PRIMARY KEY (session_id, question_id),
    UNIQUE (session_id, display_order)
);
-- Store access codes separately from answers.
CREATE TABLE access_codes (
    session_id TEXT NOT NULL REFERENCES feedback_sessions(session_id),
    access_code TEXT NOT NULL,
    used INTEGER NOT NULL DEFAULT 0 CHECK (used IN (0,1)),
    PRIMARY KEY (session_id, access_code)
) WITHOUT ROWID;
-- Use random IDs for anonymous responses.
CREATE TABLE responses (
    form_id TEXT PRIMARY KEY NOT NULL DEFAULT (lower(hex(randomblob(16)))),
    session_id TEXT NOT NULL REFERENCES feedback_sessions(session_id),
    UNIQUE (form_id, session_id)
) WITHOUT ROWID;
CREATE TABLE answers (
    form_id TEXT NOT NULL,
    session_id TEXT NOT NULL,
    question_id TEXT NOT NULL,
    question_type TEXT NOT NULL,
    rating INTEGER CHECK (rating IN (1,2,3,4,5)),
    option_letter TEXT,
    comment_text TEXT CHECK (length(trim(comment_text)) BETWEEN 1 AND 250),
    PRIMARY KEY (form_id, question_id),
    FOREIGN KEY (form_id, session_id) REFERENCES responses(form_id, session_id),
    FOREIGN KEY (session_id, question_id) REFERENCES session_questions(session_id, question_id),
    FOREIGN KEY (question_id, question_type) REFERENCES questions(question_id, question_type),
    FOREIGN KEY (question_id, option_letter) REFERENCES mcq_options(question_id, option_letter),
    CHECK ((question_type = 'RATING') = (rating IS NOT NULL)),
    CHECK ((question_type = 'MCQ') = (option_letter IS NOT NULL)),
    CHECK ((question_type = 'TEXT') = (comment_text IS NOT NULL))
) WITHOUT ROWID;

INSERT INTO modules VALUES
('EC2093','Foundation of Digital Design'),
('EC2132','Microcomputers'),
('EC2203','Electrical Circuits'),
('EC2493','Object Oriented Programming'),
('MA2112','Fourier Analysis'),
('ME2820','Fluid Mechanics and Thermodynamics');
INSERT INTO lecturers VALUES
('L001','Dr. Nushara',NULL),('L002','Mr. Lasantha',NULL),
('L003','Ms. Thanushika',NULL),('L004','Prof. Chulantha',NULL),
('L005','Mr. Thimira',NULL),('L006','Nandika Miguntanna',NULL),
('L007','Dilum Perera',NULL);
-- NULL means the LIC is not confirmed.
INSERT INTO module_lecturers VALUES
('EC2093','L001','Full Module',NULL),('EC2132','L002','Full Module',NULL),
('EC2203','L003','Full Module',NULL),('EC2493','L004','Full Module',NULL),
('MA2112','L005','Full Module',NULL),('ME2820','L006','Fluid Mechanics',NULL),
('ME2820','L007','Thermodynamics',NULL);
-- Sample session details.
INSERT INTO semesters VALUES ('SEM2026S2',2026,2);
INSERT INTO feedback_sessions VALUES
('S001','EC2493','L004','SEM2026S2',2,'END','2026-12-01 08:00','2026-12-10 17:00',40,'OPEN');
-- Sample questions.
INSERT INTO questions VALUES
('Q001','RATING','Teaching','How clear were the explanations? (1 = very unclear, 5 = very clear)',1),
('Q002','MCQ','Learning','Which activity helped you learn the most?',1),
('Q003','TEXT','Comments','What could we improve in this module?',1);
INSERT INTO mcq_options (question_id,option_letter,option_text) VALUES
('Q002','a','Lectures'),('Q002','b','Lab sessions'),('Q002','c','Tutorials'),('Q002','d','Group discussions');
INSERT INTO session_questions VALUES ('S001','Q001',1,1),('S001','Q002',1,2),('S001','Q003',0,3);
-- Generate 40 sample access codes.
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<40)
INSERT INTO access_codes (session_id,access_code,used)
SELECT 'S001',lower(hex(randomblob(16))),CASE WHEN i<=30 THEN 1 ELSE 0 END FROM n;
-- Generate 30 sample responses.
WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i<30)
INSERT INTO responses (session_id) SELECT 'S001' FROM n;
INSERT INTO answers (form_id,session_id,question_id,question_type,rating)
SELECT form_id,session_id,'Q001','RATING',1+(random() & 2147483647)%5 FROM responses WHERE session_id='S001';
INSERT INTO answers (form_id,session_id,question_id,question_type,option_letter)
SELECT form_id,session_id,'Q002','MCQ',substr('abcd',1+(random() & 2147483647)%4,1) FROM responses WHERE session_id='S001';
INSERT INTO answers (form_id,session_id,question_id,question_type,comment_text)
SELECT form_id,session_id,'Q003','TEXT','More worked examples would help.' FROM responses WHERE session_id='S001';
COMMIT;

-- Read saved data.
SELECT m.module_code,m.module_name,l.lecturer_name,ml.teaching_section,ml.is_lic
FROM module_lecturers ml JOIN modules m ON m.module_code=ml.module_code
JOIN lecturers l ON l.lecturer_id=ml.lecturer_id;
SELECT q.question_id,q.prompt,q.question_type,sq.required
FROM session_questions sq JOIN questions q ON q.question_id=sq.question_id
WHERE sq.session_id='S001' ORDER BY sq.display_order;
SELECT a.question_id,a.rating,o.option_text,a.comment_text
FROM answers a LEFT JOIN mcq_options o ON o.question_id=a.question_id AND o.option_letter=a.option_letter
WHERE a.session_id='S001';
SELECT COUNT(*) AS response_count FROM responses WHERE session_id='S001';
PRAGMA foreign_key_check;

-- Java must check and mark the access code as used, then save the response and answers in one transaction.
-- Do not link access codes to responses or log them together.
