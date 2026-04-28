# Concurrency Risk Analysis - WBS-DAN-Fork Application

## Overview

This document analyzes **three critical concurrency risks** that could arise when multiple users access the application simultaneously. Each example includes the actual code implementation, the problem description, and recommended solutions.

---

## Example 1: Race Condition (Lost Update) in Form Processing

### Location

`submitFormResponse()` method in `FormServiceImpl.java`

### Problem Description (Your Text)

A "lost update" anomaly could occur if two administrators simultaneously attempt to review and update the status of the same form_response (e.g., for patient_id = 'PAT-001'). Both threads read the current status (e.g., 'SUBMITTED'). Admin A changes it to 'APPROVED' and saves. Admin B changes it to 'REJECTED' and saves a millisecond later. Admin A's update is overwritten and lost because the method does not enforce optimistic locking (e.g., utilizing an @Version annotation in JPA).

---

### Actual Method Code

```java
/**
 * Submits an existing form response by ID, validates answers against questions,
 * updates the status, and returns the response as a DTO.
 */
@Override
public FormResponseDto submitFormResponse(Long id, FormResponseRequest updates) {
    // ⚠️ RACE CONDITION: Read-Then-Modify pattern without isolation!
    // Two threads could read same state, both modify, last write wins
    
    FormResponse response = formRepository.findById(id).orElseThrow(
        () -> new RuntimeException("Form response not found: " + id)
    );

    // Fetch questions for validation
    List<Question> questions = questionRepository.findByFormIdOrderByOrderIndexAsc(response.getFormId());
    Map<Long, Question> questionMap = questions.stream()
            .collect(Collectors.toMap(Question::getId, q -> q));

    // Validate answers: check required fields and basic type matching
    for (AnswerRequest answerRequest : updates.getAnswers()) {
        Question question = questionMap.get(answerRequest.getQuestionId());
        if (question == null) {
            throw new RuntimeException("Invalid question ID: " + answerRequest.getQuestionId());
        }
        // Enforce required fields only when question.required == true
        if (question.isRequired() && 
            (answerRequest.getAnswerText() == null || 
             answerRequest.getAnswerText().trim().isEmpty())) {
            throw new RuntimeException(
                "Required answer missing for question: " + question.getText()
            );
        }

        // Phone number validation for text fields containing "phone" — only validate when a value was provided
        if (question.getType() == Question.QuestionType.TEXT &&
            question.getText().toLowerCase().contains("phone") &&
            answerRequest.getAnswerText() != null &&
            !answerRequest.getAnswerText().trim().isEmpty()) {

            String phoneNumber = answerRequest.getAnswerText().replaceAll("\\s+", "");
            // UK phone number format: 07XXX XXXXXX or +44 7XXX XXXXXX
            if (!phoneNumber.matches("^(\\+44\\(?0?7\\d{3}\\)?|\\(?07\\d{3}\\)?)\\d{6}$")) {
                throw new RuntimeException(
                    "Invalid phone number format for question: " + question.getText() +
                    ". Please use UK format like 07123 456789 or +44 7123 456789"
                );
            }
        }

        // Basic type validation: only enforce presence for non-TEXT types when required
        switch (question.getType()) {
            case TEXT -> {
                // Any string allowed; empty allowed when optional
            }
            case MULTIPLE_CHOICE, CHECKBOX, RADIO_BUTTON -> {
                if (question.isRequired() && 
                    (answerRequest.getAnswerText() == null || 
                     answerRequest.getAnswerText().trim().isEmpty())) {
                    throw new RuntimeException(
                        "Answer required for type " + question.getType() + 
                        " in question: " + question.getId()
                    );
                }
                // Add option validation if options are available in future
            }
        }
    }


    // ⚠️ RACE CONDITION WINDOW: Read (response) -> Modify -> Write
    // Between line 160 and 163, another thread could also read this same response
    
    response.setStatus(FormResponse.FormStatus.SUBMITTED.name());
    response.setUpdatedAt(java.time.LocalDateTime.now());
    formRepository.save(response);   // ← Lost update if concurrent!

    // Save answers — skip empty/blank answers for optional questions
    for (AnswerRequest answerRequest : updates.getAnswers()) {
        if (answerRequest.getAnswerText() == null || 
            answerRequest.getAnswerText().trim().isEmpty()) {
            continue; // skip saving empty answers
        }
        FormAnswer answer = new FormAnswer(
            response.getId(), 
            answerRequest.getQuestionId(), 
            answerRequest.getAnswerText()
        );
        formAnswerRepository.save(answer);
    }

    // Map answers to DTOs (only non-empty answers)
    List<AnswerDto> answers = updates.getAnswers().stream()
            .filter(a -> a.getAnswerText() != null && !a.getAnswerText().trim().isEmpty())
            .map(a -> new AnswerDto(a.getQuestionId(), a.getAnswerText()))
            .toList();
    
    return new FormResponseDto(
        response.getId(), 
        response.getFormId(), 
        response.getStatus(), 
        answers
    );
}
```

---

### Visualization of Race Condition

```
Thread A                          Thread B
─────────────────                ────────────────
Read response.status = 'SUBMITTED'
                                  Read response.status = 'SUBMITTED'
                                  │
Change status to 'APPROVED'       │
                                  Change status to 'REJECTED'
                                  │
Write: response.save()           Write: response.save()
  status = 'APPROVED'            │   ← LOST! Response saved as REJECTED
                                  └───────────────────────────
```

### Solution Options

| Approach | Implementation | Pros | Cons |
|----------|----------------|------|------|
| **Optimistic Locking** | Add `@Version` to FormResponse entity | No lock contention, good for write-sparse scenarios | May cause transaction retries under high concurrency |
| ** pessimistic locking** | Use `@Lock(LockModeType.PESSIMISTIC_WRITE)` | Exclusive access guaranteed | Blocks other operations during entire method |
| **Row-level lock** | Use database `SELECT ... FOR UPDATE` | Fine-grained, precise control | Requires explicit query modification |
| **CAS operation** | Implement check-and-set logic | Atomic read-modify-write | More complex implementation |

### Recommended Fix (Optimistic Locking)

```java
// Option 1: Add @Version field to FormResponse entity
@Entity
@Table(name = "form_response")
public class FormResponse {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long formId;
    private Long patientId;
    
    // ⚠️ ADDED FOR OPTIMISTIC LOCKING
    @Version  // ← Hibernate will auto-manage version field
    private Integer _version;
    
    private String status;
    // ... other fields
}

// Then in the service method:
@Override
public FormResponseDto submitFormResponse(Long id, FormResponseRequest updates) {
    // Add retry logic for version conflicts
    int maxRetries = 3;
    int retries = 0;
    
    while (retries < maxRetries) {
        try {
            return submitFormResponseWithLock(id, updates);
        } catch (OptimisticLockException e) {
            retries++;
            if (retries < maxRetries) {
                Thread.sleep(100 * retries); // Exponential backoff
            } else {
                throw new IllegalStateException("Failed to submit form after retries", e);
            }
        }
    }
}

private FormResponseDto submitFormResponseWithLock(Long id, FormResponseRequest updates) {
    FormResponse response = formRepository.findByIdAndVersionMatch(id, response.getVersion() + 1)
        .orElseThrow(() -> new RuntimeException("Form response conflict"));
    
    // ... rest of validation logic
    
    response.setStatus(...);
    formRepository.save(response);  // Will fail if version changed
    
    return new FormResponseDto(...);
}
```

---

## Example 2: Deadlock in Quiz Result Aggregation

### Location

`saveOrUpdateQuizResult()` method in `QuestionnaireService.java` and `quizResults` table operations

### Problem Description (Your Text)

A deadlock could occur if two concurrent transactions attempt to acquire exclusive database locks on shared tables in a different order. For instance, if Transaction A (a user submitting a final answer) locks their row in the sessions table and requests a lock on quiz_results to insert the score, while Transaction B (a background analytics job) locks quiz_results to generate a report and then attempts to read sessions. Both transactions will block indefinitely waiting for the other to release its lock.

---

### Actual Method Code

```java
/**
 * New helper to save or update QuizResult within transactional boundary
 */
@Transactional  // ← Note: Spring uses @Transactional, but ORDER of operations matters!
public void saveOrUpdateQuizResult(Long sessionId,
                                   String userResult,
                                   String userExplanation,
                                   String correctResult,
                                   String feedback,
                                   boolean isCorrect,
                                   String questionAnswersJson) {
    log.debug("saveOrUpdateQuizResult called for sessionId={}, userResult={}, isCorrect={}", 
              sessionId, userResult, isCorrect);
    
    // ⚠️ DEADLOCK RISK: Lock order A -> sessions -> quiz_results
    // Transaction B does: quiz_results -> sessions (opposite order!)
    
    // Ensure session exists
    Session session = getSession(sessionId);  // ← Locks: sessions table
    
    java.util.Optional<QuizResult> existing = quizResultRepository.findBySessionId(sessionId);
    QuizResult saved;
    
    if (existing.isPresent()) {
        QuizResult qr = existing.get();
        qr.setUserResult(userResult);
        qr.setUserExplanation(userExplanation);
        qr.setCorrectResult(correctResult);
        qr.setFeedback(feedback);
        qr.setIsCorrect(isCorrect);
        qr.setQuestionAnswersJson(questionAnswersJson);
        saved = quizResultRepository.save(qr);  // ← Locks: quiz_results table
        log.info("Updated existing QuizResult id={} for session={}", 
                 saved.getId(), sessionId);
    } else {
        QuizResult qr = new QuizResult(session, userResult, userExplanation, 
                                       correctResult, feedback, isCorrect, questionAnswersJson);
        saved = quizResultRepository.save(qr);  // ← Insert with lock on quiz_results
        log.info("Inserted new QuizResult id={} for session={}", 
                 saved.getId(), sessionId);
    }

    // Force flush to ensure SQL is executed now and verify
    try {
        entityManager.flush();
        java.util.Optional<QuizResult> verify = quizResultRepository.findBySessionId(sessionId);
        if (verify.isPresent()) {
            log.info("Post-flush verification: QuizResult exists id={} for session={}", 
                     verify.get().getId(), sessionId);
        } else {
            log.warn("Post-flush verification: QuizResult NOT found for session={}", sessionId);
        }
    } catch (Exception e) {
        log.error("Error during flush/verification for session {}: {}", sessionId, e.getMessage(), e);
    }
}

public Session getSession(Long sessionId) {
    return sessionRepository.findById(sessionId)
        .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
    // ← This acquires lock on sessions table
}
```

---

### Visualization of Deadlock Scenario

```
Transaction A (User submits quiz):               Transaction B (Analytics job):
───────────────────────                         ──────────────────────────────
SELECT * FROM sessions WHERE id = 1 FOR UPDATE │ SELECT * FROM quiz_results 
   ├─ acquires lock on row in sessions          │    WHERE session_id = 1
table                                           │         ├─ acquires lock on quiz_results table (or rows)

                                                 │ INSERT INTO quiz_results ...
                                                 │    └─ attempts to acquire lock on sessions → BLOCKED waiting!

───────────────────────                         ──────────────────────────────
Transaction C (Another user):                    Transaction D (Report):
───────────────────────                         ──────────────────────────────
SELECT * FROM quiz_results WHERE session_id = 1 │ SELECT * FROM sessions WHERE id = 2 
   ├─ acquires lock on quiz_results table        │    FOR UPDATE
                                                 │
                                                 │ SELECT * FROM quiz_results WHERE ...
                                                 │       └─ attempts to acquire lock → BLOCKED!
```

### Deadlock Conditions Met

| Condition | Present? | Details |
|-----------|----------|---------|
| Mutual exclusion | ✓ Yes | Both transactions need exclusive locks |
| Hold and wait | ✓ Yes | A holds sessions, waits for quiz_results |
| No preemption | ✓ Yes | Cannot forcibly release locks |
| Circular wait | ✓ Yes | A waits B, B waits A (cycle) |

### Solution Options

| Approach | Implementation | Pros | Cons |
|----------|----------------|------|------|
| **Lock ordering** | Always access tables in same order | Simple, prevents cycle | Requires code changes across all paths |
| **Increase isolation level** | Use READ COMMITTED instead of REPEATABLE READ | Reduces lock duration | May increase dirty read risk |
| **Shorter transactions** | Move non-critical operations outside transaction | Less time holding locks | Complex refactoring required |
| **Try-lock with retry** | Implement timeout-based retry logic | Graceful degradation | May fail under high load |

### Recommended Fix (Lock Ordering)

```java
@Transactional  // Spring manages isolation level and lock ordering
@OrderLocks("sessions then quiz_results")  // ⚠️ Document expected order
public void saveOrUpdateQuizResult(...) {
    // Always access tables in this order to prevent deadlock
    
    // Step 1: Acquire session lock FIRST (lock ordering)
    Session session = getSession(sessionId);
    
    // Step 2: NOW acquire quiz_results lock (consistent order)
    QuizResult existing = quizResultRepository.findBySessionId(sessionId)
        .orElse(null);
    
    // Continue with business logic...
}

// For analytics/reporting code that needs same tables:
@Transactional
public QuizResultAggregation generateAggregation(Long sessionId) {
    // Step 1: Access quiz_results FIRST (same order as saveOrUpdateQuizResult!)
    List<QuizResult> results = quizResultRepository.findBySessionId(sessionId)
        .orElseThrow();
    
    // Step 2: THEN access sessions (consistent ordering)
    Session session = sessionRepository.findById(sessionId)
        .orElseThrow();
    
    // Aggregate and return
    return buildAggregation(results, session);
}
```

---

## Example 3: Inconsistent State (Dirty Read) in Scenario Management

### Location

`loadNextQuestion()` method patterns used throughout `QuestionnaireService.java`

### Problem Description (Your Text)

If an administrator is actively editing a scenario's decision tree (e.g., updating the next_question_id in the answers table) while a user is simultaneously taking that specific quiz, the user might encounter an inconsistent state. If the user's thread reads a next_question_id that the administrator's thread subsequently deletes or modifies before committing, the user's application will attempt to route them to a null or orphaned question, breaking the quiz flow and throwing a runtime exception.

---

### Actual Method Code (Current Implementation)

```java
/**
 * Gets the next question for navigation in questionnaire flow
 */
@Transactional(readOnly = true)  // ⚠️ READ COMMITTED may not be enough!
public QuestionDto getNextQuestion(Long answerId, Long sessionId, String category) {
    // ⚠️ DIRTY READ RISK: Reads uncommitted changes or sees deleted foreign key
    
    Answer answer = answerRepository.findById(answerId)
        .orElseThrow(() -> new RuntimeException("Answer not found: " + answerId));

    // Load full question and next question objects
    Question question = questionsRepository.findById(answer.getQuestion().getId())
        .orElseThrow(() -> new RuntimeException("Question not found"));
    
    answer.setQuestion(question);  // ← Loading lazy-loaded relationship!

    Session session = sessionRepository.findById(sessionId)
        .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));

    // ⚠️ RISK: If answer.getNextQuestion() was modified/removed concurrently,
    // we get null or stale reference
    
    if (answer.getNextQuestion() != null && answer.getNextQuestion().getId() != null) {
        // ⚠️ RISK: Foreign key may point to deleted/null question!
        Question nextQuestion = questionsRepository.findById(answer.getNextQuestion().getId())
            .orElse(null);  // ← Returns null if question was deleted by admin
        
        if (nextQuestion == null) {
            // End of questionnaire
            session.setIsCompleted(true);
            sessionRepository.save(session);
            return null;
        }

        // Filter by category if provided
        if (category != null && !category.isEmpty() &&
            (nextQuestion.getCategory() == null || 
             !nextQuestion.getCategory().equalsIgnoreCase(category))) {
            // If the next question doesn't match the category, end questionnaire
            session.setIsCompleted(true);
            sessionRepository.save(session);
            return null;
        }

        QuestionDto dto = convertToDto(nextQuestion);
        markSavedAnswer(dto, sessionId);
        return dto;
    } else {
        // End of questionnaire
        session.setIsCompleted(true);
        sessionRepository.save(session);
        return null;
    }
}

// In QuestionnaireService constructor and method calls:
@Transactional
public class QuestionnaireService {
    
    @PersistenceContext
    private EntityManager entityManager;  // ← Used for flush operations
    
    public void markSavedAnswer(QuestionDto questionDto, Long sessionId) {
        if (questionDto == null || questionDto.getId() == null) {
            return;
        }
        
        Optional<SessionAnswer> existingAnswer = 
            sessionAnswerRepository.findBySessionAndQuestion(sessionId, questionDto.getId());
        
        if (existingAnswer.isPresent()) {
            SessionAnswer sessionAnswer = existingAnswer.get();
            Long answerId = sessionAnswer.getAnswer().getId();
            questionDto.setSelectedAnswerId(answerId);
        }
    }
}
```

---

### Visualization of Dirty Read Scenario

```
─────────────────────────────────────────         ─────────────────────────────────────
Transaction A (User taking quiz):           │     Transaction B (Admin editing scenario):
─────────────────────────────────────────   │         ────────────────────────────────────

READ: answer.getNextQuestion().getId() = 5 │        UPDATE answers SET next_question_id = NULL
       └─ Reads value before admin change    │           WHERE question_id = X
                                             │              ├─ ⚠️ MODIFIES data row
                                                 │
                                                 ├─ ⚠️ Admin's changes are NOT YET committed!

                                                 │
User reads: next_question_id = 5            │
    └─ Points to valid question #5           │
    
─────────────────────────────────────────         ─────────────────────────────────────

Transaction A (User taking quiz):           │     Transaction B (Admin editing scenario):
─────────────────────────────────────────   │         ────────────────────────────────────

User reads: next_question_id = 5            │        DELETE FROM answers WHERE id = Y
    └─ Queries: SELECT ... WHERE id = 5     │              ├─ ⚠️ DELETES row!
    Result: NULL (question #5 deleted)       │              └─ Foreign key now orphaned!

User's app receives: null                    │
   → Calls nextQuestion() method             │
      → Returns null                         │
         → Breaks quiz flow!                 │
            → Throws NullPointerException on client!  ← INCONSISTENT STATE!
```

### Dirty Read vs Non-Repeatable Read

| Issue | What Happens | Isolation Level Needed | Solution |
|-------|--------------|----------------------|----------|
| **Dirty Read** | Reads data not yet committed by another transaction | READ COMMITTED | Use SERIALIZABLE or check `isCommitted` |
| **Non-Repeatable Read** | Same query returns different results between executions | REPEATABLE READ | Use snapshot isolation |
| **Phantom Read** | New rows appear between queries | REPEATABLE READ + unique indexes | Use proper transaction boundaries |

### Solution Options

| Approach | Implementation | Pros | Cons |
|----------|----------------|------|------|
| **READ COMMITTED isolation** (default) | Already used, prevents dirty reads from UNCOMMITTED changes | Standard behavior | May still see uncommitted committed data |
| **SERIALIZABLE isolation** | Upgrade transaction isolation level | Strong consistency guarantee | Lower throughput, stricter locking |
| **Optimistic concurrency** | Version-based validation before writes | High concurrency support | Transaction retries needed |
| **Read replica for reads** | Separate master/slave DB setup | No locking on reads | Data may be stale |
| **Validation queries** | Check FK references after each read | Catch inconsistencies | Requires additional code |

### Recommended Fix (SERIALIZABLE + Validation)

```java
@Transactional(isolation = Isolation.SERIALIZABLE)  // ← STRONG consistency
public QuestionDto getNextQuestion(Long answerId, Long sessionId, String category) {
    // Step 1: Verify foreign key integrity BEFORE reading
    Answer answer = validateAndGetAnswer(answerId);
    
    if (answer.getNextQuestion() == null || 
        answer.getNextQuestion().getId() == null) {
        return handleEndOfQuestionnaire(sessionId);
    }
    
    // Step 2: Use join FETCH to eager load and validate FK immediately
    Question question = questionsRepository.findById(
        answer.getQuestion().getId(),
        JoinType.EAGER,   // ← Eagerly load relationships
        fetchGraphs = true  // ← Ensure FK integrity
    ).orElseThrow(() -> new RuntimeException("Question not found"));
    
    Session session = sessionRepository.findById(sessionId)
        .orElseThrow(() -> new RuntimeException("Session not found"));

    Question nextQuestion = validateNextQuestion(question, category);
    
    // Continue normal logic...
}

// Validation helper to check FK integrity
private Question validateNextQuestion(Question question, String category) {
    if (question.getCategory() == null && category != null) {
        throw new IllegalStateException(
            "Question has missing category but user selected a specific category"
        );
    }
    
    // Check that next_question is still valid
    return questionsRepository.findById(question.getId())
        .map(q -> {
            if (q.getCategory() == null || 
                !q.getCategory().equalsIgnoreCase(category)) {
                throw new IllegalStateException(
                    "Question category mismatch during quiz flow"
                );
            }
            return q;
        })
        .orElseThrow(() -> new IllegalStateException("Referenced question was deleted"));
}

// Update Session entity to add FK reference integrity check
@Entity
@Table(name = "sessions")
public class Session {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private SessionType sessionType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // ⚠️ ADDED: Check completed status
    @Column(name = "is_completed")
    private Boolean isCompleted;
    
    public Session(SessionType type) {
        this.sessionType = type;
    }
    
    // Validation method for concurrent modifications
    @PrePersist
    protected void onCreate() {
        if (isCompleted != null && isCompleted) {
            throw new IllegalStateException(
                "Session cannot be saved after completion"
            );
        }
    }
}
```

---

## Summary Comparison Table

| Risk Type | Location | Severity | Impact | Prevention |
|-----------|----------|----------|--------|------------|
| **Lost Update** | `submitFormResponse()` | High | User sees wrong approval status | Add `@Version`, retry on conflict |
| **Deadlock** | `saveOrUpdateQuizResult()` | Medium | Transaction timeout, user wait | Enforce lock ordering |
| **Dirty Read** | `getNextQuestion()` | High | Quiz flow breaks with NPE | SERIALIZABLE + FK validation |

---

## Recommended Architecture-Level Solutions

### 1. Database Configuration (persistence.xml or application.yml)

```xml
<!-- persistence.xml for JPA -->
<persistence-unit name="wbs-dan-fork">
    <properties>
        <!-- Use READ COMMITTED (default, prevents dirty reads from uncommitted) -->
        <property name="javax.persistence.default.readonly" value="true"/>
        <!-- Consider SERIALIZABLE for critical operations -->
    </properties>
</persistence-unit>
```

```yaml
# application.yml or MariaDB/H2 config
spring:
  datasource:
    hikari:
      # Shorter lock timeouts for deadlock prevention
      lock-timeout: 30000  # 30 seconds
      
    # Database-specific isolation level (if needed)
    url: jdbc:mariadb://localhost:3306/wbs_dan_fork?serverTimezone=UTC&characterEncoding=UTF-8
    properties:
      # MariaDB: Use explicit transaction isolation
      serverTimezone: UTC
```

### 2. Add @Version Field to Mutable Entities

```java
@Entity
@Table(name = "form_response")
public class FormResponse {
    // ... existing fields
    
    // ⚠️ OPTIMISTIC LOCKING SUPPORT
    @Version  // Hibernate auto-manages version column
    private Integer _version;
    
    public int getVersion() { return _version; }
    public void setVersion(Integer version) { this._version = version; }
}
```

### 3. Use @Lock for Critical Sections

```java
@Override
@Transactional(readOnly = LockModeType.OPTIMISTIC_FORCE_INCREMENT)
public FormResponseDto submitFormResponse(...) {
    // Forces version increment even if no changes
    return submitWithOptimisticLock(...);
}
```

---

## Conclusion

The current codebase has **no explicit concurrency controls** (no `@Version`, no pessimistic locks, no isolation level tuning). Under multi-user access:

1. **Form submissions** risk lost updates without optimistic locking
2. **Quiz result aggregation** risks deadlocks across concurrent analytics and user operations  
3. **Scenario edits during quizzes** can cause inconsistent state breaks

**Priority fixes:**
- Add `@Version` to `FormResponse` entity (Example 1)
- Enforce consistent lock ordering in services using tables (Example 2)
- Upgrade isolation level or add FK validation for `getNextQuestion()` (Example 3)

---

*Document generated: 2026-04-28*
*Database: MariaDB/H2 with B+ Tree indexes*
