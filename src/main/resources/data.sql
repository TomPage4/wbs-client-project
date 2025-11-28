SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE special_case_condition;
TRUNCATE TABLE special_case;
TRUNCATE TABLE questionnaire_submission;
TRUNCATE TABLE question;
TRUNCATE TABLE outcome;

SET FOREIGN_KEY_CHECKS = 1;

INSERT IGNORE INTO hospital (id, name, address, created_at, updated_at)
VALUES (1, 'Test Hospital', 'Cardiff', NOW(), NOW());

INSERT IGNORE INTO user_account (id, first_name, last_name, email, password, user_role, hospital_id, created_at, updated_at)
VALUES (1, 'Test', 'User', 'test@test.com', 'password', 'HOSPITAL_USER', 1, NOW(), NOW());

INSERT IGNORE INTO category (id, name, created_at, updated_at)
VALUES (1, 'ABO Grouping', NOW(), NOW());

INSERT INTO outcome (id, category_id, default_explanation, complexity, created_at, updated_at) VALUES
                                                                                                          (1, 1, 'Case can be managed locally. No dual population detected and no referral to RCI required.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                          (2, 1, 'Complex issue detected. Refer to RCI for further investigation.', 'COMPLEX', NOW(), NOW()),
                                                                                                          (3, 1,  'Please repeat test and consider further investigation.', 'COMPLEX', NOW(), NOW());

INSERT IGNORE INTO outcome (id, category_id, default_explanation, complexity, created_at, updated_at) VALUES
                                                                                                                 (4, 1, 'Plain complex outcome with no special case.', 'COMPLEX', '2025-01-01 09:18:00', '2025-01-01 09:18:00'),
                                                                                                                 (5, 1, 'Plain non-complex outcome with no special case.', 'NON_COMPLEX', '2025-01-01 09:19:00', '2025-01-01 09:19:00');

INSERT INTO question (id, category_id, text, info, is_start, created_at, updated_at) VALUES
                                                                                         (1, 1, 'Do you have a valid ABO?', 'Review the patients record: Transfusion/BMT history. Valid ABO group – no dual population reactions.', 1, NOW(), NOW()),
                                                                                         (2, 1, 'Has patient been transfused in last 3 months?', NULL, 0, NOW(), NOW()),
                                                                                         (3, 1, 'Is the patient > 6 months old?', NULL, 0, NOW(), NOW()),
                                                                                         (4, 1, 'Was the patient transfused identical ABO type? (e.g. A to A)', NULL, 0, NOW(), NOW()),
                                                                                         (5, 1, 'Has the patient received a Bone Marrow / Stem Cell Transplant?', NULL, 0, NOW(), NOW()),
                                                                                         (6, 1, 'Is the dual population supported by the transfusion information?', NULL, 0, NOW(), NOW()),
                                                                                         (7, 1, 'Is the dual population supported by BMT/ SCT information?', 'BMT/SCT patients have strict transfusion protocol.', 0, NOW(), NOW())
    ON DUPLICATE KEY UPDATE
                         text = VALUES(text),
                         info = VALUES(info),
                         is_start = VALUES(is_start),
                         updated_at = VALUES(updated_at);

UPDATE question
SET yes_outcome_id = 1,
    no_next_question_id = 2
WHERE id = 1;

UPDATE question
SET yes_next_question_id = 4,
    no_next_question_id = 3
WHERE id = 2;

UPDATE question
SET yes_next_question_id = 4,
    no_outcome_id = 1
WHERE id = 3;

UPDATE question
SET yes_next_question_id = 5,
    no_next_question_id = 6
WHERE id = 4;

UPDATE question
SET yes_next_question_id = 7,
    no_outcome_id = 2
WHERE id = 5;

UPDATE question
SET yes_outcome_id = 1,
    no_outcome_id = 2
WHERE id = 6;

UPDATE question
SET yes_outcome_id = 1,
    no_outcome_id = 2
WHERE id = 7;

INSERT IGNORE INTO category (id, name, created_at, updated_at) VALUES
                                                                   (2, 'Rh', NOW(), NOW()),
                                                                   (3, 'Antibody ID', NOW(), NOW()),
                                                                   (4, 'Autoantibody ID', NOW(), NOW()),
                                                                   (5, 'Crossmatch', NOW(), NOW());

INSERT INTO special_case (
    id, outcome_id, updated_explanation,
    complexity_override, created_at, updated_at
) VALUES
    (
        1,
        1,
        'Path 1-No, 2-No, 3-Yes, 4-No, 6-Yes: although the algorithm ends as non-complex, this combination should be treated as complex and referred to RCI.',
        'COMPLEX',
        '2025-01-01 09:30:00',
        '2025-01-01 09:30:00'
    );

INSERT INTO special_case_condition (id, special_case_id, question_id, expected_answer) VALUES
                                                                                           (1, 1, 1, 0),
                                                                                           (2, 1, 2, 0),
                                                                                           (3, 1, 3, 1),
                                                                                           (4, 1, 4, 0),
                                                                                           (5, 1, 6, 1);

INSERT IGNORE INTO questionnaire_submission (
    id, hospital_id, user_id, category_id, submission_status,
    started_at, completed_at, final_outcome_id, applied_special_case_id,
    created_at, updated_at, is_education
) VALUES
      (10, 1, 1, 1, 'IN_PROGRESS',
       '2025-01-02 09:00:00', NULL,
       NULL, NULL,
       '2025-01-02 09:00:00', '2025-01-02 09:00:00', 0),

      (20, 1, 1, 1, 'COMPLETED',
       '2025-01-02 09:10:00', '2025-01-02 09:20:00',
       1,
       1,
       '2025-01-02 09:10:00', '2025-01-02 09:20:00', 0),

      (30, 1, 1, 1, 'COMPLETED',
       '2025-01-02 09:30:00', '2025-01-02 09:40:00',
       2,
       NULL,
       '2025-01-02 09:30:00', '2025-01-02 09:40:00', 0),

      (40, 1, 1, 1, 'COMPLETED',
       '2025-01-02 10:00:00', '2025-01-02 10:10:00',
       4,
       NULL,
       '2025-01-02 10:00:00', '2025-01-02 10:10:00', 0),

      (50, 1, 1, 1, 'COMPLETED',
       '2025-01-02 10:20:00', '2025-01-02 10:30:00',
       5,
       NULL,
       '2025-01-02 10:20:00', '2025-01-02 10:30:00', 0);
