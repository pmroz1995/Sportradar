# Live Football World Cup Scoreboard

A small Java 17 library that manages multiple simultaneous football matches. It is an in-memory component whose core (`com.sportradar.scoreboard`) has no framework dependencies. A Spring Boot REST API (`com.sportradar.scoreboard.rest`) exposes it to scouts, who report scores, and to clients, who read them. See [REST API](#rest-api).

## Requirements covered

Core operations:

1. **Start a new match** with a 0–0 score.
2. **Update the score** of a match in progress.
3. **Finish a match** in progress.
4. **Get a summary of matches in progress**, ordered by total score (descending) and, for equal totals, by most recently started first.

Additional operations:

5. **Get a match by its id**, including after it has finished. See [Additional feature](#additional-feature-lookup-by-match-id).
6. **Get the goals scored by a team** in matches in progress. See [Goals scored by a team](#goals-scored-by-a-team).

### Example scenario

Matches are started and updated in this order:

| Order started | Match | Score |
| --- | --- | --- |
| 1 | Mexico – Canada | 0 – 5 |
| 2 | Spain – Brazil | 10 – 2 |
| 3 | Germany – France | 2 – 2 |
| 4 | Uruguay – Italy | 6 – 6 |
| 5 | Argentina – Australia | 3 – 1 |

The summary is:

1. Uruguay 6 – Italy 6
2. Spain 10 – Brazil 2
3. Mexico 0 – Canada 5
4. Argentina 3 – Australia 1
5. Germany 2 – France 2

This scenario is an automated test (`shouldOrderAcceptanceScenarioByTotalScoreThenMostRecentlyStarted`).

## Build and test

Requires JDK 17 or newer. The Maven wrapper is included, so a local Maven installation is optional.

```bash
./mvnw clean verify      # Linux / macOS
mvnw.cmd clean verify    # Windows
```

Run the REST API (default port 8080):

```bash
./mvnw spring-boot:run   # Linux / macOS
mvnw.cmd spring-boot:run # Windows
```

## Quick example

```java
Scoreboard scoreboard = new ScoreboardService();

Match match = scoreboard.startMatch("Mexico", "Canada");
scoreboard.updateScore(match.id(), 0, 5);

List<Match> liveMatches = scoreboard.getSummary();
scoreboard.finishMatch(match.id());

Optional<Match> historicalMatch = scoreboard.getMatchById(match.id());
```

## Assumptions

The requirements leave several questions open. These are the answers I chose:

- **Team names** must be non-null and non-blank; leading and trailing whitespace is trimmed.
- **A team cannot play itself**; the comparison is case-insensitive.
- **The same team may appear in different matches.** The library does not enforce tournament scheduling rules.
- **Scores** must be non-negative. `updateScore` replaces the current score; it is not a delta.
- **Score corrections are allowed**, including lowering a score, because upstream sports feeds may correct erroneous events.
- **Match identity** is a generated UUID, so a pair of teams is not a key.
- **Finishing** a match removes it from the summary.
- **Errors:**
  - Invalid names, negative scores, and null identifiers throw `IllegalArgumentException`.
  - Updating or finishing an unknown match throws `NoSuchElementException`.
  - Updating or finishing an already finished match throws `IllegalStateException`.
  - A rejected call never changes the scoreboard.
- **The summary is a snapshot:** callers receive an unmodifiable list that does not change when the scoreboard changes afterwards.

## Design and reasoning

- **Small public API:** `Scoreboard` defines the supported operations; `ScoreboardService` is the in-memory implementation.
- **Immutable snapshots:** `Match` is a Java record. State transitions (`withScore`, `finished`) are package-private, so callers cannot change a match through a returned object and only the service can move it through its lifecycle.
- **Lifecycle:** A match starts at 0–0, can be updated while in progress, and can be finished once. Finished matches stay in memory with status `FINISHED`, so a repeated update or finish is reported as a lifecycle error (`IllegalStateException`) instead of being confused with an unknown id.
- **Ordering:** Summary order is total score descending, then start instant descending. A monotonically increasing internal start sequence resolves identical timestamps deterministically (for example, when a fixed clock is used in tests). The total is a `long`, so very large scores cannot overflow and corrupt the order.
- **Concurrency:** State lives in a `ConcurrentHashMap`. Check-then-act transitions (update, finish) run inside `computeIfPresent`, which is atomic per match, so two threads can never finish the same match twice. The start sequence is an `AtomicLong`. There is no global lock, so independent matches never block each other and readers never block writers.
- **Time:** `Clock` is injected, with UTC system time as the default, which keeps time-dependent behaviour deterministic in tests.
- **Code style:** The code follows the repository's clean code skill ([`SKILL.md`](.opencode/skills/java-pure-clean-code-uncle-bob/SKILL.md)): SOLID, YAGNI, guard clauses instead of nested conditionals, composition over inheritance, `final` fields, and tests written as Arrange / Act / Assert with AssertJ.

## Additional feature: lookup by match ID

`Optional<Match> getMatchById(UUID)` returns a match whether it is in progress or already finished, and an empty `Optional` for an unknown id. A null id is rejected with `IllegalArgumentException`.

**Why this feature:** the summary only lists live matches, so a consumer that needs the final result of a match, or wants to reconcile a single event from an upstream feed, would otherwise have to track every `Match` it ever received. Looking a match up by id is the most common follow-up to `startMatch`, which hands out the id. It is also cheap and safe here: finished matches are already retained for lifecycle checks, so the feature adds no new state, only a read-only view of it. An `Optional` return value makes "not found" explicit without exposing `null` or throwing for a normal query.

It was introduced in its own git commit.

## Goals scored by a team

`long getGoalsScoredByTeam(String teamName)` returns the goals scored by a team in matches that are in progress.

- Only matches in progress count; once a match finishes, its goals no longer count.
- A team normally plays one match at a time, so the result is that match's score. The library does not enforce this, so if a team appears in several matches in progress their goals are summed.
- Team names are trimmed and compared ignoring case.
- A `null` or blank team name is rejected with `IllegalArgumentException`, like in the other operations. Returning `0` would be misleading because it is indistinguishable from a team that is playing a goalless draw.
- A well-formed name of a team without a match in progress returns `0`.
- The result is a `long`, so summing large scores cannot overflow.

## REST API

The API is designed for Richardson Maturity Model level 3: resources, HTTP verbs and status codes, and hypermedia (HAL, `application/hal+json`). Scouts and clients use the **same resources** with different verbs; nothing in the URLs is role specific. Start at the entry point `GET /api` and follow the links instead of hard-coding URLs.

| Resource | URI | Verbs |
| --- | --- | --- |
| Entry point | `/api` | `GET` |
| Matches in progress | `/api/matches` | `GET` summary, `POST` start a match (`201` + `Location`) |
| A match | `/api/matches/{matchId}` | `GET` |
| Score of a match | `/api/matches/{matchId}/score` | `GET` (clients), `PUT` replace the score (scouts) |
| Status of a match | `/api/matches/{matchId}/status` | `PUT` `{ "status": "FINISHED" }` |
| Goals of a team | `/api/teams/{teamName}/goals` | `GET` |

Status codes: `200` success, `201` created, `400` invalid input (bad name, negative or missing score, malformed JSON or id, status other than `FINISHED`), `404` unknown match, `405` unsupported verb (with an `Allow` header), `409` the match has already finished, `415` unsupported media type. Errors are `application/problem+json`.

Hypermedia drives the lifecycle: a match in progress offers `update-score` and `finish` links, and a finished match no longer does. Live responses send `Cache-Control: no-cache`.

```bash
curl http://localhost:8080/api
curl -X POST http://localhost:8080/api/matches -H "Content-Type: application/json" \
     -d '{"homeTeam":"Mexico","awayTeam":"Canada"}'
curl -X PUT http://localhost:8080/api/matches/{matchId}/score -H "Content-Type: application/json" \
     -d '{"homeScore":2,"awayScore":1}'
curl http://localhost:8080/api/matches/{matchId}/score
curl http://localhost:8080/api/teams/Mexico/goals
```

Notes:
- A missing `homeScore` or `awayScore` is rejected with `400`; it never defaults to 0.
- `PUT` replaces the score, so retries are safe. Several scouts on one match follow last-write-wins; there is no versioning.
- There is no authentication yet. A scout-only rule for `PUT` can be added later without changing the URLs.

## Trade-offs and future considerations

- **In-memory only:** State is lost when the process stops. Persistence and distributed consistency are outside this exercise's scope.
- **Per-match atomicity, not a global snapshot:** `ConcurrentHashMap` iteration is weakly consistent. A summary built while several matches are being updated reflects each match at a single point in time, but not necessarily all matches at the same instant. A coarse `synchronized` implementation would give a fully consistent snapshot at the cost of serialising every operation; this implementation favours throughput and independent updates.
- **Finished matches are never evicted:** Memory grows with the number of matches played. An eviction policy would be needed for a long-running process; it is not required here.
- **UUID identifiers:** Convenient for independent callers and distributed systems, but less human-friendly than a domain-specific match number.
- **No event history:** Only the latest score is stored. An audit or event stream would be appropriate for replay and correction workflows but is not required here.
- **Single implementation behind `Scoreboard`:** The interface is kept as the library's public contract, not for speculative extension.
- **No deletion operation:** The public API intentionally stays limited to the four required operations plus the two additional read-only queries.

## AI usage

The AI usage summary, prompt history, and the artifacts that guided the implementation are in [`AI.md`](.opencode/skills/java-pure-clean-code-uncle-bob/AI.md). The exercise requirements and the decisions agreed before coding are in [`PROMPT.md`](.opencode/skills/java-pure-clean-code-uncle-bob/PROMPT.md). Both sit next to the clean code skill that guided the implementation.

## Project structure

```text
.opencode/
  skills/
    java-pure-clean-code-uncle-bob/
      AI.md          AI usage summary, prompt history and guiding artifacts
      PROMPT.md      Exercise requirements and agreed implementation decisions
      SKILL.md       Clean code skill the implementation was written against
.mvn/wrapper/        Maven wrapper configuration
src/
  main/java/com/sportradar/scoreboard/
    Match.java
    MatchStatus.java
    MatchValidator.java
    Scoreboard.java
    ScoreboardService.java
    TrackedMatch.java
  main/java/com/sportradar/scoreboard/rest/
    Spring Boot REST layer: controllers, request/response records,
    MatchModelAssembler (hypermedia links), RestExceptionHandler
  main/resources/application.properties
  test/java/com/sportradar/scoreboard/
    MatchTest.java
    MutableClock.java
    ScoreboardServiceConcurrencyTest.java
    ScoreboardServiceTest.java
  test/java/com/sportradar/scoreboard/rest/
    Controller tests (MockMvc) and ScoreboardApiIntegrationTest,
    which follows hypermedia links from the entry point
mvnw
mvnw.cmd
pom.xml
README.md
```
