# GenAI Tools Exercise

This document fulfills the Generative AI section of the Ballast Lane technical interview exercise.

## Scenario

Generate a RESTful API for a simple task management system with:

- CRUD for tasks
- Fields: `title`, `description`, `status`, `due_date`
- Association to a basic `User` model

## Prompt used

```text
You are a senior Java engineer. Generate a production-quality Spring Boot 3.3 /
Java 21 REST API scaffold for a task management system using Clean Architecture.

Requirements:
1. Domain model: Task { id, title, description, status[TODO|IN_PROGRESS|DONE], dueDate, ownerUserId }
2. Assume User { id, username, email } already exists and is persisted.
3. Endpoints:
   - POST   /api/tasks
   - GET    /api/tasks?userId=
   - GET    /api/tasks/{id}
   - PUT    /api/tasks/{id}
   - DELETE /api/tasks/{id}
4. Layers:
   - domain (models + ports + exceptions)
   - application (use cases + validation DTOs)
   - infrastructure (JPA adapters)
   - adapter/web (controllers + global exception handler)
5. Validation:
   - title required, 3..120 chars
   - dueDate must not be in the past on create
   - status must be a valid enum
   - 404 when task missing
   - 400 for malformed payloads
6. Security:
   - JWT auth required for mutating endpoints
   - users can only mutate their own tasks unless role=ADMIN
7. Include:
   - unit tests for TaskService (create/update/delete/ownership)
   - MapStruct or manual mapper between entity and domain
   - OpenAPI annotations optional
8. Do NOT invent frameworks outside Spring Boot / JPA / Security / Validation.
9. Prefer constructor injection, records for DTOs, and no business logic in controllers.
10. Return complete code for the Task feature packages only.
```

## Representative AI output (sample)

```java
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest request,
                               @AuthenticationPrincipal String username) {
        return taskService.create(username, request);
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable Long id) {
        return taskService.getById(id);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdateTaskRequest request,
                               @AuthenticationPrincipal String username) {
        return taskService.update(id, username, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @AuthenticationPrincipal String username) {
        taskService.delete(id, username);
    }
}
```

```java
@Service
public class TaskService {

    private final TaskRepositoryPort tasks;
    private final UserRepositoryPort users;

    public TaskResponse create(String username, CreateTaskRequest request) {
        User owner = users.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.dueDate().isBefore(LocalDate.now())) {
            throw new BusinessException("dueDate must not be in the past");
        }

        Task task = new Task(
                null,
                request.title().trim(),
                request.description(),
                TaskStatus.TODO,
                request.dueDate(),
                owner.getId()
        );
        return TaskResponse.from(tasks.save(task));
    }
}
```

## How the AI output was validated

1. **Compile/type checks** — verified DTO field names matched controller signatures and that enum/status values were consistent.
2. **Architecture review** — confirmed controllers stayed thin and domain rules (past due date, ownership) lived in the application service.
3. **Security gaps** — first draft often forgot ownership checks on update/delete; those were added explicitly.
4. **Edge cases** — validated null/blank titles, invalid status strings, unknown task ids, and cross-user mutation attempts.
5. **Testability** — regenerated service tests with mocked ports instead of accepting AI tests that hit a real database.

## Corrections applied to AI suggestions

| AI suggestion | Issue | Correction |
|---|---|---|
| Put JPA annotations on domain `Task` | Breaks Clean Architecture independence | Kept pure domain model + separate `TaskEntity` |
| Returned entities directly from controllers | Leaks persistence concerns | Introduced response DTOs/records |
| Used `@Autowired` field injection | Harder to test | Switched to constructor injection |
| Missing ownership authorization | Security hole | Added owner/admin checks before mutate/delete |
| Soft-failed validation with generic 500 | Poor API contract | Mapped to 400 via `@Valid` + exception handler |

## Handling edge cases, auth, and validation

- **Validation**: Bean Validation on request records + explicit domain checks for date/status transitions.
- **Authentication**: JWT filter populates security context; mutating endpoints require authentication.
- **Authorization**: service compares authenticated user id with `ownerUserId` (admin bypass optional).
- **Idempotent deletes**: deleting a missing task returns 404 rather than silent success, matching explicit API contracts.
- **Concurrency**: optimistic note for production — add `@Version` if multi-writer updates become common.

## Relation to this Pokemon project

The same prompt discipline was used for the Pokemon assessment:

- Specify architecture boundaries first
- Demand ports/adapters explicitly
- Require failure modes (`400` / `404`) in the prompt
- Treat AI output as a draft, then harden auth, validation, and tests manually
