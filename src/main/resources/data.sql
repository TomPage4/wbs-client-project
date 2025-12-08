SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE special_case_condition;
TRUNCATE TABLE special_case;
TRUNCATE TABLE questionnaire_submission;
TRUNCATE TABLE question;
TRUNCATE TABLE outcome;

SET FOREIGN_KEY_CHECKS = 1;

-- Basic reference data
INSERT IGNORE INTO hospital (id, name, address, created_at, updated_at)
VALUES (1, 'Test Hospital', 'Cardiff', NOW(), NOW());

INSERT IGNORE INTO user_account (id, first_name, last_name, email, password, user_role, hospital_id, created_at, updated_at)
VALUES (1, 'Test', 'User', 'test@test.com', 'password', 'HOSPITAL_USER', 1, NOW(), NOW());

INSERT IGNORE INTO user_account (id, first_name, last_name, email, password, user_role, hospital_id, created_at, updated_at)
VALUES (2, 'Test', 'Admin', 'admin@test.com', 'password', 'HOSPITAL_ADMIN', 1, NOW(), NOW());

INSERT IGNORE INTO user_account (id, first_name, last_name, email, password, user_role, hospital_id, created_at, updated_at)
VALUES (3, 'WBS', 'WBSAdmin', 'wbs@test.com', 'password', 'WBS_ADMIN', 1, NOW(), NOW());

INSERT IGNORE INTO category (id, name, created_at, updated_at)
VALUES (1, 'ABO Grouping', NOW(), NOW());

/*
    OUTCOMES
    Each outcome is intended to be used by exactly one question+answer branch.
    (The special case still targets outcome_id = 1.)
*/

INSERT INTO outcome (id, category_id, default_explanation, complexity, created_at, updated_at) VALUES
                                                                                                          (1, 1, 'Case can be managed locally. Dual population supported by transfusion history and no referral to RCI required.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                          (2, 1, 'Valid ABO group with no dual population reactions. No referral to RCI required.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                          (3, 1, 'ABO findings are explainable by patient age. Repeat testing at 6 months is advised.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                          (4, 1, 'Bone marrow / stem cell transplant history with non-identical transfusion. Refer to RCI for further investigation.', 'COMPLEX', NOW(), NOW()),
                                                                                                          (5, 1, 'Dual population not fully explained by transfusion information. Refer to RCI.', 'COMPLEX', NOW(), NOW()),
                                                                                                          (6, 1, 'Dual population is supported by BMT/SCT information and can be managed locally.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                          (7, 1, 'Dual population is not supported by BMT/SCT information. Refer to RCI.', 'COMPLEX', NOW(), NOW());

INSERT INTO outcome (id, category_id, default_explanation, complexity, created_at, updated_at) VALUES
                                                                                                   (1, 1, 'Case can be managed locally. Dual population supported by transfusion history and no referral to RCI required.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                   (2, 1, 'Valid ABO group with no dual population reactions. No referral to RCI required.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                   (3, 1, 'ABO findings are explainable by patient age. Repeat testing at 6 months is advised.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                   (4, 1, 'Bone marrow / stem cell transplant history with non-identical transfusion. Refer to RCI for further investigation.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (5, 1, 'Dual population not fully explained by transfusion information. Refer to RCI.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (6, 1, 'Dual population is supported by BMT/SCT information and can be managed locally.', 'NON_COMPLEX', NOW(), NOW()),
                                                                                                   (7, 1, 'Dual population is not supported by BMT/SCT information. Refer to RCI.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (21, 2, 'Suspected variant D. Refer to RCI.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (31, 3, 'Multiple Antibodies detected.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (41, 4, 'Autoantibody interference.', 'COMPLEX', NOW(), NOW()),
                                                                                                   (101, 101, 'Sample Error. Requires reference lab investigation.', 'COMPLEX', NOW(), NOW());
/*
    QUESTIONS
*/

INSERT INTO question (id, category_id, text, info, is_start, created_at, updated_at) VALUES
                                                                                         (1, 1, 'Do you have a valid ABO?', 'Review the patient''s record: transfusion/BMT history. Valid ABO group – no dual population reactions.', 1, NOW(), NOW()),
                                                                                         (2, 1, 'Has patient been transfused in last 3 months?', NULL, 0, NOW(), NOW()),
                                                                                         (3, 1, 'Is the patient > 6 months old?', NULL, 0, NOW(), NOW()),
                                                                                         (4, 1, 'Was the patient transfused identical ABO type? (e.g. A to A)', NULL, 0, NOW(), NOW()),
                                                                                         (5, 1, 'Has the patient received a Bone Marrow / Stem Cell Transplant?', NULL, 0, NOW(), NOW()),
                                                                                         (6, 1, 'Is the dual population supported by the transfusion information?', NULL, 0, NOW(), NOW()),
                                                                                         (7, 1, 'Is the dual population supported by BMT/ SCT information?', 'BMT/SCT patients have strict transfusion protocols.', 0, NOW(), NOW())
    ON DUPLICATE KEY UPDATE
                         text      = VALUES(text),
                         info      = VALUES(info),
                         is_start  = VALUES(is_start),
                         updated_at = VALUES(updated_at);

/*
    BRANCHING LOGIC

    Each outcome_id (1..7) is used exactly once across YES/NO outcome branches.
    Special case path is unchanged and still ends at outcome_id = 1 via Q6 Yes.
*/

-- Q1: Yes -> Outcome 2, No -> Q2
UPDATE question
SET yes_outcome_id = 2,
    no_next_question_id = 2
WHERE id = 1;

-- Q2: Yes -> Q4, No -> Q3
UPDATE question
SET yes_next_question_id = 4,
    no_next_question_id = 3
WHERE id = 2;

-- Q3: Yes -> Q4, No -> Outcome 3
UPDATE question
SET yes_next_question_id = 4,
    no_outcome_id = 3
WHERE id = 3;

-- Q4: Yes -> Q5, No -> Q6
UPDATE question
SET yes_next_question_id = 5,
    no_next_question_id = 6
WHERE id = 4;

-- Q5: Yes -> Q7, No -> Outcome 4
UPDATE question
SET yes_next_question_id = 7,
    no_outcome_id = 4
WHERE id = 5;

-- Q6: Yes -> Outcome 1 (special-case target), No -> Outcome 5
UPDATE question
SET yes_outcome_id = 1,
    no_outcome_id = 5
WHERE id = 6;

-- Q7: Yes -> Outcome 6, No -> Outcome 7
UPDATE question
SET yes_outcome_id = 6,
    no_outcome_id = 7
WHERE id = 7;

-- Other categories
INSERT IGNORE INTO category (id, name, description, created_at, updated_at) VALUES
                                                                                (2, 'Rh', 'Evaluate unexpected Rh reactions.', NOW(), NOW()),
                                                                                (3, 'Antibody ID', 'Evaluate unexpected Rh reactions.', NOW(), NOW()),
                                                                                (4, 'Autoantibody ID', 'Aid in investigating autoantibody interference.', NOW(), NOW()),
                                                                                (5, 'Crossmatch', 'Support crossmatch incompatibility decisions.', NOW(), NOW());

/*
    SPECIAL CASE
    Still applied to outcome_id = 1 for the path:
    Q1 No, Q2 No, Q3 Yes, Q4 No, Q6 Yes
*/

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

/*
    SAMPLE SUBMISSIONS
*/

INSERT IGNORE INTO questionnaire_submission (
    id, hospital_id, user_id, category_id, submission_status,
    started_at, completed_at, final_outcome_id, applied_special_case_id,
    created_at, updated_at, is_education
) VALUES
      (10, 1, 1, 1, 'IN_PROGRESS',
       '2025-01-02 09:00:00', NULL,
       NULL, NULL,
       '2025-01-02 09:00:00', '2025-01-02 09:00:00', 0),

      -- Completed, non-complex with special case applied (outcome 1)
      (20, 1, 1, 1, 'COMPLETED',
       '2025-01-02 09:10:00', '2025-01-02 09:20:00',
       1,
       1,
       '2025-01-02 09:10:00', '2025-01-02 09:20:00', 0),

      -- Completed, complex (outcome 5 for example)
      (30, 1, 1, 1, 'COMPLETED',
       '2025-01-02 09:30:00', '2025-01-02 09:40:00',
       5,
       NULL,
       '2025-01-02 09:30:00', '2025-01-02 09:40:00', 0),

      -- Completed, complex (outcome 4)
      (40, 1, 1, 1, 'COMPLETED',
       '2025-01-02 10:00:00', '2025-01-02 10:10:00',
       4,
       NULL,
       '2025-01-02 10:00:00', '2025-01-02 10:10:00', 0),

      -- Completed, non-complex (outcome 2)
      (50, 1, 1, 1, 'COMPLETED',
       '2025-01-02 10:20:00', '2025-01-02 10:30:00',
       2,
       NULL,
       '2025-01-02 10:20:00', '2025-01-02 10:30:00', 0);


INSERT IGNORE INTO resource (
                             id, title, url, created_at
) VALUES
          (1, 'Welsh Blood Service', 'https://en.wikipedia.org/wiki/Welsh_Blood_Service', '2025-01-02 09:10:00'),
          (2, 'Blood', 'https://en.wikipedia.org/wiki/Blood', '2025-01-02 09:10:00'),
          (3, 'ABO', 'https://en.wikipedia.org/wiki/ABO_blood_group_system', '2025-01-02 09:10:00')



-- wbs admin graphs data

INSERT IGNORE INTO outcome (id, category_id, default_explanation, complexity, created_at, updated_at) VALUES
(21, 2, 'Suspected variant D. Refer to RCI.', 'COMPLEX', NOW(), NOW()),
(31, 3, 'Multiple Antibodies detected.', 'COMPLEX', NOW(), NOW()),
(41, 4, 'Autoantibody interference.', 'COMPLEX', NOW(), NOW());


INSERT IGNORE INTO special_case (id, outcome_id, updated_explanation, complexity_override, created_at, updated_at) VALUES
(2, 5, 'Sample Label Mismatch', 'COMPLEX', NOW(), NOW()),
(3, 21, 'Urgent: Neonatal Case', 'COMPLEX', NOW(), NOW()),
(4, 41, 'Unknown Antibody History', 'COMPLEX', NOW(), NOW());


INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (101, 1, 1, 'COMPLETED', 1, NULL, 0, DATE_SUB(NOW(), INTERVAL 30 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 30 DAY)),
                                                                                                                                                                                             (102, 1, 2, 'COMPLETED', 21, NULL, 0, DATE_SUB(NOW(), INTERVAL 25 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 25 DAY)),
                                                                                                                                                                                             (103, 1, 1, 'COMPLETED', 1, NULL, 0, DATE_SUB(NOW(), INTERVAL 20 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 20 DAY)),
                                                                                                                                                                                             (101, 1, 3, 'COMPLETED', 31, NULL, 0, DATE_SUB(NOW(), INTERVAL 14 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 14 DAY)),
                                                                                                                                                                                             (101, 1, 4, 'COMPLETED', 41, NULL, 0, DATE_SUB(NOW(), INTERVAL 7 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 7 DAY));


-- Trigger: History of Anti-D (SC ID 1)
INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (101, 1, 1, 'COMPLETED', 5, 1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY)),
                                                                                                                                                                                             (101, 1, 1, 'COMPLETED', 5, 1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- Trigger: Sample Label Mismatch (SC ID 2)
INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
    (102, 1, 1, 'COMPLETED', 5, 2, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- Trigger: Urgent: Neonatal Case (SC ID 3)
INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (103, 1, 2, 'COMPLETED', 21, 3, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (103, 1, 2, 'COMPLETED', 21, 3, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (103, 1, 2, 'COMPLETED', 21, 3, 0, NOW(), NOW(), NOW());

-- Trigger: Unknown Antibody History (SC ID 4)
INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
    (101, 1, 4, 'COMPLETED', 41, 4, 0, NOW(), NOW(), NOW());

INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (101, 1, 1, 'COMPLETED', 1, NULL, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (101, 1, 1, 'COMPLETED', 2, NULL, 0, NOW(), NOW(), NOW());


INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (102, 1, 1, 'COMPLETED', 1, NULL, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (102, 1, 1, 'COMPLETED', 2, NULL, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (102, 1, 1, 'COMPLETED', 2, NULL, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (102, 1, 1, 'COMPLETED', 3, NULL, 0, NOW(), NOW(), NOW());


INSERT INTO questionnaire_submission (hospital_id, user_id, category_id, submission_status, final_outcome_id, applied_special_case_id, is_education, created_at, updated_at, started_at) VALUES
                                                                                                                                                                                             (103, 1, 2, 'COMPLETED', 21, 3, 0, NOW(), NOW(), NOW()),
                                                                                                                                                                                             (103, 1, 2, 'COMPLETED', 21, 3, 0, NOW(), NOW(), NOW());