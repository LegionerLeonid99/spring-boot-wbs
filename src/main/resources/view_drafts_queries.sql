-- =========================================
-- QUERIES TO VIEW DRAFTS AND SUBMISSIONS
-- =========================================

-- 1. View ALL DRAFTS in the system
SELECT
    fr.id AS response_id,
    fr.form_id,
    fr.patient_id,
    fr.status,
    fr.created_at,
    fr.updated_at
FROM form_response fr
WHERE fr.status = 'DRAFT'
ORDER BY fr.created_at DESC;

-- 2. View ALL SUBMITTED FORMS
SELECT
    fr.id AS response_id,
    fr.form_id,
    fr.patient_id,
    fr.status,
    fr.created_at,
    fr.updated_at
FROM form_response fr
WHERE fr.status = 'SUBMITTED'
ORDER BY fr.created_at DESC;

-- 3. View DRAFT with its ANSWERS (shows what was saved in the draft)
SELECT
    fr.id AS response_id,
    fr.form_id,
    fr.patient_id,
    fr.status,
    fa.question_id,
    q.text AS question_text,
    fa.value AS answer,
    fr.created_at,
    fr.updated_at
FROM form_response fr
LEFT JOIN form_answer fa ON fr.id = fa.form_response_id
LEFT JOIN questions q ON fa.question_id = q.id
WHERE fr.status = 'DRAFT'
ORDER BY fr.id, q.order_index;

-- 4. View SUBMITTED FORMS with their ANSWERS
SELECT
    fr.id AS response_id,
    fr.form_id,
    fr.patient_id,
    fr.status,
    fa.question_id,
    q.text AS question_text,
    fa.value AS answer,
    fr.created_at,
    fr.updated_at
FROM form_response fr
LEFT JOIN form_answer fa ON fr.id = fa.form_response_id
LEFT JOIN questions q ON fa.question_id = q.id
WHERE fr.status = 'SUBMITTED'
ORDER BY fr.id, q.order_index;

-- 5. Count drafts vs submitted forms
SELECT
    status,
    COUNT(*) AS count
FROM form_response
GROUP BY status;

-- 6. View specific patient's drafts
SELECT
    fr.id AS response_id,
    fr.form_id,
    fr.patient_id,
    fr.status,
    fr.created_at,
    fr.updated_at
FROM form_response fr
WHERE fr.patient_id = 12345  -- Change this to your patient ID
  AND fr.status = 'DRAFT'
ORDER BY fr.created_at DESC;

-- 7. View all answers for a specific draft (by response_id)
SELECT
    fa.id AS answer_id,
    fa.question_id,
    q.text AS question_text,
    fa.value AS answer,
    fa.created_at
FROM form_answer fa
JOIN questions q ON fa.question_id = q.id
WHERE fa.form_response_id = 1  -- Change this to your draft response ID
ORDER BY q.order_index;

