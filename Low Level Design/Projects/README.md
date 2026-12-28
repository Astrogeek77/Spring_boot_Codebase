# Low Level Design: Cricbuzz (Live Cricket Score & Commentary App)

> A complete LLD guide: requirements, entities, UML diagrams, design patterns, pseudocode, concurrency, API/DB design, and interview Q&A.

---

## Table of Contents

1. [Problem Statement](#1-problem-statement)
2. [Requirement Gathering](#2-requirement-gathering)
3. [Actors and Use Cases](#3-actors-and-use-cases)
4. [Core Objects and Entities](#4-core-objects-and-entities)
5. [Class Diagram](#5-class-diagram)
6. [Design Patterns Used](#6-design-patterns-used)
7. [State Diagram (Match Lifecycle)](#7-state-diagram-match-lifecycle)
8. [Sequence Diagrams](#8-sequence-diagrams)
9. [Pseudocode for Key Flows](#9-pseudocode-for-key-flows)
10. [Java Skeleton for Key Patterns](#10-java-skeleton-for-key-patterns)
11. [SOLID Principles Mapping](#11-solid-principles-mapping)
12. [Concurrency and Thread Safety](#12-concurrency-and-thread-safety)
13. [API Design](#13-api-design)
14. [Database Schema](#14-database-schema)
15. [Package Structure](#15-package-structure)
16. [Extensibility](#16-extensibility)
17. [Edge Cases](#17-edge-cases)
18. [Interview Questions and Answers](#18-interview-questions-and-answers)
19. [45-Minute Interview Strategy](#19-45-minute-interview-strategy)

---

## 1. Problem Statement

Design a system like **Cricbuzz** that provides:

- Live score updates, ball by ball
- Live commentary
- Scorecards (batting, bowling, partnerships, fall of wickets)
- Match, team, and player information and statistics
- Subscriptions and notifications (wickets, milestones, match start/end)

**LLD focus:** class design, relationships, patterns, and the core scoring engine. HLD concerns (CDN, sharding, Kafka) are only mentioned where they affect class design.

---

## 2. Requirement Gathering

### 2.1 Clarifying Questions to Ask the Interviewer

| Question | Why it matters |
|---|---|
| Which formats: T20, ODI, Test, T10, The Hundred? | Drives `MatchFormat` strategy (overs, innings count, follow-on rules) |
| Is scoring done by an official scorer or auto-fed? | Defines the input source for ball events |
| Do we need DLS / rain-affected target calculation? | Strategy for target calculation |
| Real-time push or polling? | Observer + WebSocket/SSE vs REST polling |
| Do users need accounts and personalized feeds? | User, Subscription entities |
| Is commentary human-written, auto-generated, or both? | Commentary generator abstraction |
| Do we support multiple languages? | Localization of commentary |
| Do we store historical stats (career records)? | Stats aggregation module |
| Is in-scope: fantasy, betting, video? | Usually out of scope |

### 2.2 Functional Requirements

**FR1: Match management**
- Create and schedule a match between two teams in a tournament/series, with venue, format, and umpires.
- Record toss result and playing XI.
- Track match status: Scheduled, Toss, Live, Break, Completed, Abandoned.

**FR2: Live scoring**
- A scorer records every ball: runs, extras (wide, no-ball, bye, leg-bye), wickets (with type and fielder), boundaries.
- System updates batsman, bowler, team, and innings stats in real time.
- Handles over completion, strike rotation, innings end, and target chasing.

**FR3: Scorecard**
- Batting card: runs, balls, 4s, 6s, strike rate, dismissal info.
- Bowling card: overs, maidens, runs, wickets, economy.
- Fall of wickets, partnerships, extras, run rate, required run rate.

**FR4: Commentary**
- Ball-by-ball commentary text, plus key moment highlights.
- Filter by wickets, boundaries, overs.

**FR5: Notifications**
- Users subscribe to matches, teams, or players.
- Alerts on: match start, wicket, milestone (50/100), innings end, result.

**FR6: Search and browse**
- Search teams, players, series, matches.
- View upcoming, live, and completed matches.

**FR7: Stats**
- Player career stats per format; team records; head-to-head.

### 2.3 Non-Functional Requirements

| Category | Requirement |
|---|---|
| Latency | Score update visible to users within about 1 to 2 seconds |
| Availability | 99.99% during live matches |
| Scalability | Millions of concurrent viewers per marquee match (read-heavy) |
| Consistency | Scorer writes must be strongly consistent and ordered; reads can be eventually consistent |
| Extensibility | New formats and rules without modifying core engine |
| Auditability | Every ball event stored immutably; allow corrections (undo/amend) |

### 2.4 Out of Scope (State Explicitly)

Video streaming, fantasy leagues, betting, payments, ads, social features.

### 2.5 Assumptions

- A single authorized scorer per match (with optional backup scorer).
- Ball events are the source of truth; scorecards are derived.
- Time zones are handled at the presentation layer (store UTC).

---

## 3. Actors and Use Cases

**Actors:** Viewer (guest/registered), Scorer, Admin, Notification Service (system).

```mermaid
flowchart LR
    Viewer((Viewer))
    Scorer((Scorer))
    Admin((Admin))
    System((Notification Service))

    Viewer --> UC1[View live score]
    Viewer --> UC2[View scorecard]
    Viewer --> UC3[Read commentary]
    Viewer --> UC4[Subscribe to match or team]
    Viewer --> UC5[Search players and teams]
    Viewer --> UC6[View stats]

    Scorer --> UC7[Start match and record toss]
    Scorer --> UC8[Record ball event]
    Scorer --> UC9[Undo or correct last ball]
    Scorer --> UC10[End innings or match]

    Admin --> UC11[Create series and schedule match]
    Admin --> UC12[Manage teams and players]
    Admin --> UC13[Assign scorer]

    System --> UC14[Push notifications]
    UC8 -. triggers .-> UC14
```

---

## 4. Core Objects and Entities

| Entity | Responsibility | Key attributes |
|---|---|---|
| `Player` | Person who plays | id, name, dob, role, battingStyle, bowlingStyle |
| `Team` | Squad of players | id, name, players, captain |
| `Series` / `Tournament` | Group of matches | id, name, format, matches |
| `Venue` | Ground | id, name, city, capacity |
| `Match` | Aggregate root for a game | id, teams, venue, format, status, toss, innings, result |
| `MatchFormat` | Rules (strategy) | totalOvers, maxInnings, powerplays, ballsPerOver |
| `Innings` | One team's batting turn | battingTeam, bowlingTeam, totalRuns, wickets, overs, extras |
| `Over` | Six legal deliveries | overNumber, bowler, balls |
| `Ball` / `BallEvent` | Atomic scoring event (immutable) | ballNumber, bowler, striker, nonStriker, runs, extraType, wicket |
| `Wicket` | Dismissal | type, batsmanOut, bowler, fielder |
| `Extra` | Wide, NoBall, Bye, LegBye | type, runs |
| `BattingScore` | Per batsman in innings | runs, balls, fours, sixes, out status |
| `BowlingScore` | Per bowler in innings | overs, maidens, runs, wickets |
| `Partnership` | Pair batting together | batsman1, batsman2, runs, balls |
| `Commentary` | Text for a ball/over | ballRef, text, type, timestamp |
| `User` | Registered viewer | id, name, preferences |
| `Subscription` | User interest | user, targetType, targetId, eventTypes |
| `Notification` | Message to deliver | id, user, payload, channel |
| `Umpire` | Official | id, name, role |

**Key modelling insight:** `BallEvent` is the **single source of truth**. Everything else (scores, overs, partnerships, stats) is **derived** by applying events. This enables undo, replay, and audit.

---

## 5. Class Diagram

```mermaid
classDiagram
    direction TB

    class Match {
        -String id
        -Team teamA
        -Team teamB
        -Venue venue
        -MatchFormat format
        -MatchState state
        -Toss toss
        -List~Innings~ innings
        -MatchResult result
        -List~MatchObserver~ observers
        +start()
        +recordBall(BallEvent e)
        +undoLastBall()
        +endInnings()
        +registerObserver(MatchObserver o)
        +notifyObservers(MatchEvent e)
    }

    class MatchFormat {
        <<interface>>
        +getTotalOvers() int
        +getMaxInnings() int
        +getMaxOversPerBowler() int
        +isMatchOver(Match m) boolean
        +calculateTarget(Innings first) int
    }
    class T20Format
    class ODIFormat
    class TestFormat
    MatchFormat <|.. T20Format
    MatchFormat <|.. ODIFormat
    MatchFormat <|.. TestFormat

    class MatchState {
        <<interface>>
        +start(Match m)
        +recordBall(Match m, BallEvent e)
        +endInnings(Match m)
        +abandon(Match m)
    }
    class ScheduledState
    class LiveState
    class BreakState
    class CompletedState
    MatchState <|.. ScheduledState
    MatchState <|.. LiveState
    MatchState <|.. BreakState
    MatchState <|.. CompletedState

    class Innings {
        -Team battingTeam
        -Team bowlingTeam
        -int totalRuns
        -int wickets
        -List~Over~ overs
        -Map~Player, BattingScore~ battingScores
        -Map~Player, BowlingScore~ bowlingScores
        -List~Partnership~ partnerships
        -Player striker
        -Player nonStriker
        +applyBall(BallEvent e)
        +revertBall(BallEvent e)
        +isComplete() boolean
    }

    class Over {
        -int number
        -Player bowler
        -List~BallEvent~ balls
        +legalBallCount() int
        +isComplete() boolean
    }

    class BallEvent {
        <<immutable>>
        -long sequenceNo
        -Player bowler
        -Player striker
        -Player nonStriker
        -int runsOffBat
        -Extra extra
        -Wicket wicket
        -Instant timestamp
        +isLegalDelivery() boolean
        +totalRuns() int
    }

    class Extra {
        -ExtraType type
        -int runs
    }
    class Wicket {
        -WicketType type
        -Player batsmanOut
        -Player fielder
    }

    class Team {
        -String id
        -String name
        -List~Player~ squad
        -Player captain
    }
    class Player {
        -String id
        -String name
        -PlayerRole role
    }

    class BattingScore
    class BowlingScore
    class Partnership

    class MatchObserver {
        <<interface>>
        +onEvent(MatchEvent e)
    }
    class ScoreboardUpdater
    class CommentaryGenerator
    class NotificationService
    class StatsAggregator
    MatchObserver <|.. ScoreboardUpdater
    MatchObserver <|.. CommentaryGenerator
    MatchObserver <|.. NotificationService
    MatchObserver <|.. StatsAggregator

    class ScoringStrategy {
        <<interface>>
        +apply(Innings i, BallEvent e)
    }
    class RunScoringStrategy
    class ExtraScoringStrategy
    class WicketScoringStrategy
    ScoringStrategy <|.. RunScoringStrategy
    ScoringStrategy <|.. ExtraScoringStrategy
    ScoringStrategy <|.. WicketScoringStrategy

    class User {
        -String id
        -List~Subscription~ subscriptions
    }
    class Subscription {
        -TargetType targetType
        -String targetId
        -Set~EventType~ eventTypes
    }

    class MatchService {
        +createMatch()
        +getMatch(id)
    }
    class ScoringService {
        +recordBall(matchId, BallEvent)
        +undo(matchId)
    }
    class MatchRepository {
        <<interface>>
    }

    Match "1" *-- "1..4" Innings
    Match --> MatchFormat
    Match --> MatchState
    Match "1" --> "2" Team
    Match --> "*" MatchObserver
    Innings "1" *-- "*" Over
    Over "1" *-- "*" BallEvent
    BallEvent --> Extra
    BallEvent --> Wicket
    Innings *-- BattingScore
    Innings *-- BowlingScore
    Innings *-- Partnership
    Team "1" o-- "11..15" Player
    User "1" *-- "*" Subscription
    ScoringService --> Match
    MatchService --> MatchRepository
```

---

## 6. Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Observer** | `Match` publishes `MatchEvent`s; `ScoreboardUpdater`, `CommentaryGenerator`, `NotificationService`, `StatsAggregator` subscribe | Decouples scoring from side effects. Add new consumers with zero change to `Match` |
| **Strategy** | `MatchFormat` (T20/ODI/Test), `ScoringStrategy` (runs/extras/wicket), `TargetCalculationStrategy` (Standard/DLS), `NotificationChannel` (Push/SMS/Email) | Swap rules and algorithms without `if-else` on format |
| **State** | `MatchState` (Scheduled, Live, Break, Completed, Abandoned) | Different behaviour per lifecycle stage; illegal transitions rejected cleanly |
| **Factory** | `MatchFactory.create(format, ...)`, `NotificationFactory` | Centralizes construction of format-specific match objects |
| **Builder** | `BallEvent.builder()`, `Match.builder()` | Many optional fields (extras, wicket, fielder) |
| **Singleton** | `NotificationDispatcher`, `Config` (prefer DI over manual singletons) | One shared instance for shared resource |
| **Command** | `RecordBallCommand` with `execute()`/`undo()` | Enables undo/redo of scorer actions and audit log |
| **Memento** | Snapshot of innings state for fast undo/replay | Alternative to replaying all events |
| **Facade** | `MatchCenterFacade` returns a combined view: score + scorecard + commentary | Simplifies client API |
| **Repository** | `MatchRepository`, `PlayerRepository` | Persistence abstraction |
| **Decorator** | Commentary enrichment (base text + milestone + stats flair) | Compose commentary features |
| **Chain of Responsibility** | Ball processing pipeline: Validate, Apply, Persist, Publish | Each handler has one job |
| **Pub/Sub (distributed form of Observer)** | Kafka/Redis topics per match | Fan-out to millions of subscribers |
| **CQRS (architectural)** | Write path: scorer commands. Read path: denormalized scoreboard | Read-heavy workload |

### Why Observer is the heart of this design

```
Scorer -> ScoringService -> Match.recordBall()
                                 |
                                 +--> notifyObservers(BallRecorded)
                                         |-- ScoreboardUpdater  (update cached scoreboard)
                                         |-- CommentaryGenerator (produce text)
                                         |-- NotificationService (wicket/milestone alerts)
                                         |-- StatsAggregator    (career stats)
                                         |-- WebSocketBroadcaster (push to clients)
```

---

## 7. State Diagram (Match Lifecycle)

```mermaid
stateDiagram-v2
    [*] --> Scheduled
    Scheduled --> TossDone: recordToss
    TossDone --> Live: startMatch
    Live --> InningsBreak: endInnings
    InningsBreak --> Live: startNextInnings
    Live --> Interrupted: rain or bad light
    Interrupted --> Live: resume
    Interrupted --> Abandoned: noResult
    Live --> Completed: resultDeclared
    Live --> SuperOver: tied
    SuperOver --> Completed
    Scheduled --> Cancelled: cancel
    Completed --> [*]
    Abandoned --> [*]
    Cancelled --> [*]
```

---

## 8. Sequence Diagrams

### 8.1 Recording a Ball

```mermaid
sequenceDiagram
    actor Scorer
    participant API as ScoringController
    participant SS as ScoringService
    participant M as Match
    participant I as Innings
    participant R as MatchRepository
    participant O as Observers

    Scorer->>API: POST /matches/{id}/balls
    API->>SS: recordBall(matchId, ballDto)
    SS->>SS: validate(ballDto)
    SS->>R: load(matchId)
    R-->>SS: Match
    SS->>M: recordBall(BallEvent)
    M->>M: state.recordBall()
    M->>I: applyBall(event)
    I->>I: update runs, wickets, over, strike
    I-->>M: updated
    M->>R: persist event (append-only)
    M->>O: notifyObservers(BallRecorded)
    par Observers run in parallel
        O->>O: ScoreboardUpdater.update()
        O->>O: CommentaryGenerator.generate()
        O->>O: NotificationService.checkTriggers()
        O->>O: WebSocketBroadcaster.push()
    end
    M-->>SS: ok
    SS-->>API: 200 OK
    API-->>Scorer: updated score
```

### 8.2 Subscription and Notification

```mermaid
sequenceDiagram
    actor User
    participant SubSvc as SubscriptionService
    participant NS as NotificationService
    participant Ch as NotificationChannel

    User->>SubSvc: subscribe(matchId, [WICKET, MILESTONE])
    SubSvc-->>User: subscribed

    Note over NS: Wicket event arrives from Match
    NS->>SubSvc: findSubscribers(matchId, WICKET)
    SubSvc-->>NS: users
    loop each subscriber
        NS->>Ch: send(user, message)
    end
```

---

## 9. Pseudocode for Key Flows

### 9.1 Record a Ball (Core Engine)

```text
function recordBall(matchId, ballInput):
    match = repository.load(matchId)

    # 1. Validate
    if match.state != LIVE:
        throw IllegalStateException
    validate(ballInput):   # bowler allowed? batsmen at crease? over quota?
        assert ballInput.bowler in match.currentInnings.bowlingTeam
        assert ballInput.bowler != previousOverBowler       # no consecutive overs
        assert bowlerOvers(ballInput.bowler) < format.maxOversPerBowler

    # 2. Build immutable event
    event = BallEvent.builder()
              .sequenceNo(match.nextSequenceNo())
              .bowler(...).striker(...).nonStriker(...)
              .runsOffBat(...).extra(...).wicket(...)
              .build()

    # 3. Apply to innings (derived state)
    innings = match.currentInnings
    innings.applyBall(event)

    # 4. Persist (append-only event log)
    repository.appendEvent(matchId, event)

    # 5. Check terminal conditions
    if innings.isComplete():
        match.endInnings()
    if match.format.isMatchOver(match):
        match.declareResult()

    # 6. Publish
    match.notifyObservers(new BallRecorded(event, innings.snapshot()))
```

### 9.2 Apply Ball to Innings

```text
function Innings.applyBall(event):
    total = event.runsOffBat + (event.extra?.runs ?? 0)
    this.totalRuns += total

    # Batsman stats (extras like wide do not count as ball faced; no-ball does not count as legal)
    if event.extra == null or event.extra.type in [BYE, LEG_BYE]:
        battingScores[event.striker].ballsFaced += 1       # wides excluded
    if event.extra?.type != WIDE:
        battingScores[event.striker].runs += event.runsOffBat
        if event.runsOffBat == 4: battingScores[striker].fours++
        if event.runsOffBat == 6: battingScores[striker].sixes++

    # Bowler stats (byes and leg-byes are NOT charged to bowler)
    bowlerRuns = event.runsOffBat
    if event.extra.type in [WIDE, NO_BALL]:
        bowlerRuns += event.extra.runs
    bowlingScores[event.bowler].runsConceded += bowlerRuns

    # Over management
    currentOver.add(event)
    if event.isLegalDelivery():
        bowlingScores[event.bowler].legalBalls += 1

    # Wicket
    if event.wicket != null:
        wickets += 1
        battingScores[event.wicket.batsmanOut].markOut(event.wicket)
        bowlingScores[event.bowler].wickets += 1  (unless run out)
        recordFallOfWicket(totalRuns, wickets, currentOverBall)
        closeCurrentPartnership()
        striker = nextBatsman()                 # new batsman arrives
        openNewPartnership()
    else:
        partnership.add(total, event.isLegalDelivery())

    # Strike rotation
    runsRan = event.runsOffBat (+ byes/leg-byes)
    if runsRan is odd: swap(striker, nonStriker)
    if currentOver.isComplete():
        swap(striker, nonStriker)           # end of over
        startNewOver()
```

### 9.3 Over Completion and Maiden Detection

```text
function Over.isComplete():
    return legalBallCount() == 6

function Over.isMaiden():
    return isComplete()
       and all balls have (runsOffBat == 0)
       and no WIDE or NO_BALL extras
    # byes and leg-byes do not break a maiden
```

### 9.4 Undo Last Ball (Command Pattern)

```text
class RecordBallCommand:
    execute():
        innings.applyBall(event)
        eventStore.append(event)
    undo():
        eventStore.markReverted(event.sequenceNo)    # soft delete, keep audit trail
        innings.revertBall(event)                    # or rebuild from snapshot
        publish(BallReverted(event))

function undoLastBall(matchId):
    cmd = commandStack.pop()
    cmd.undo()
```

**Alternative:** rebuild innings by replaying the filtered event log. Simpler and less error-prone; use snapshots every N balls for speed.

### 9.5 Target and Result Calculation

```text
function calculateResult(match):
    first, second = match.innings[0], match.innings[1]
    target = format.calculateTarget(first)           # Strategy: standard (+1) or DLS

    if second.totalRuns >= target:
        winner = second.battingTeam
        margin = (10 - second.wickets) + " wickets"
    elif second.isComplete() and second.totalRuns == target - 1:
        result = TIE  -> trigger SuperOver (if tournament rule)
    else:
        winner = first.battingTeam
        margin = (target - 1 - second.totalRuns) + " runs"
    return MatchResult(winner, margin)
```

### 9.6 Run Rate Calculations

```text
currentRunRate  = totalRuns / (legalBalls / 6.0)
requiredRunRate = (target - totalRuns) / (ballsRemaining / 6.0)
strikeRate      = runs * 100.0 / ballsFaced
economy         = runsConceded / (legalBalls / 6.0)
```

### 9.7 Observer Notification Flow

```text
class Match:
    observers = CopyOnWriteArrayList<MatchObserver>

    function notifyObservers(event):
        for obs in observers:
            executor.submit(() -> {
                try:  obs.onEvent(event)
                catch e: log(e)      # one failing observer must not break scoring
            })

class NotificationService implements MatchObserver:
    function onEvent(event):
        if event is BallRecorded:
            if event.ball.wicket != null:          trigger(WICKET, event)
            if event.batsmanReached(50 or 100):    trigger(MILESTONE, event)
        if event is InningsEnded:                  trigger(INNINGS_END, event)
        if event is MatchCompleted:                trigger(RESULT, event)

    function trigger(type, event):
        subscribers = subscriptionRepo.find(event.matchId, type)
        for user in subscribers:
            for channel in user.preferredChannels:
                channel.send(user, format(type, event))
```

### 9.8 Commentary Generation

```text
function generate(event):
    base = pickTemplate(event)     # "FOUR! Cover drive by Kohli, races away."
    text = base
    if event.isBoundary():               text = new BoundaryDecorator(text)
    if event.milestone() != null:        text = new MilestoneDecorator(text)
    if event.wicket != null:             text = new WicketDecorator(text)
    return Commentary(event.ballRef, text, timestamp)
```

### 9.9 Search

```text
function search(query):
    results = []
    results += playerIndex.prefixSearch(query)     # Trie / inverted index
    results += teamIndex.prefixSearch(query)
    results += seriesIndex.prefixSearch(query)
    return rank(results)
```

---

## 10. Java Skeleton for Key Patterns

### 10.1 Observer

```java
public interface MatchObserver {
    void onEvent(MatchEvent event);
}

public sealed interface MatchEvent permits BallRecorded, InningsEnded, MatchCompleted {
    String matchId();
}

public record BallRecorded(String matchId, BallEvent ball, InningsSnapshot snapshot) implements MatchEvent {}

public class Match {
    private final List<MatchObserver> observers = new CopyOnWriteArrayList<>();
    private final ExecutorService executor;

    public void registerObserver(MatchObserver o) { observers.add(o); }

    private void publish(MatchEvent event) {
        for (MatchObserver o : observers) {
            executor.submit(() -> {
                try { o.onEvent(event); }
                catch (Exception e) { log.error("Observer failed", e); }
            });
        }
    }
}
```

### 10.2 Strategy for Match Format

```java
public interface MatchFormat {
    int totalOvers();
    int maxInnings();
    int maxOversPerBowler();
    int calculateTarget(Innings first);
}

public class T20Format implements MatchFormat {
    public int totalOvers() { return 20; }
    public int maxInnings() { return 2; }
    public int maxOversPerBowler() { return 4; }
    public int calculateTarget(Innings first) { return first.getTotalRuns() + 1; }
}

public class ODIFormat implements MatchFormat {
    public int totalOvers() { return 50; }
    public int maxInnings() { return 2; }
    public int maxOversPerBowler() { return 10; }
    public int calculateTarget(Innings first) { return first.getTotalRuns() + 1; }
}
```

### 10.3 State Pattern

```java
public interface MatchState {
    void start(Match m);
    void recordBall(Match m, BallEvent e);
    void endInnings(Match m);
}

public class ScheduledState implements MatchState {
    public void start(Match m) { m.setState(new LiveState()); }
    public void recordBall(Match m, BallEvent e) {
        throw new IllegalStateException("Match not started");
    }
    public void endInnings(Match m) { throw new IllegalStateException("Match not started"); }
}

public class LiveState implements MatchState {
    public void start(Match m) { throw new IllegalStateException("Already live"); }
    public void recordBall(Match m, BallEvent e) { m.currentInnings().applyBall(e); }
    public void endInnings(Match m) { m.setState(new BreakState()); }
}
```

### 10.4 Immutable Ball Event with Builder

```java
public final class BallEvent {
    private final long sequenceNo;
    private final Player bowler, striker, nonStriker;
    private final int runsOffBat;
    private final Extra extra;       // nullable
    private final Wicket wicket;     // nullable
    private final Instant timestamp;

    private BallEvent(Builder b) { /* assign fields */ }

    public boolean isLegalDelivery() {
        return extra == null || (extra.type() != ExtraType.WIDE && extra.type() != ExtraType.NO_BALL);
    }
    public int totalRuns() { return runsOffBat + (extra == null ? 0 : extra.runs()); }

    public static Builder builder() { return new Builder(); }
    public static class Builder { /* fluent setters + build() */ }
}
```

### 10.5 Command for Undo

```java
public interface ScorerCommand {
    void execute();
    void undo();
}

public class RecordBallCommand implements ScorerCommand {
    private final Innings innings;
    private final BallEvent event;
    public void execute() { innings.applyBall(event); }
    public void undo()    { innings.revertBall(event); }
}
```

### 10.6 Notification Channel Strategy and Factory

```java
public interface NotificationChannel { void send(User u, String message); }
public class PushChannel  implements NotificationChannel { /* FCM/APNs */ }
public class SmsChannel   implements NotificationChannel { /* SMS gateway */ }
public class EmailChannel implements NotificationChannel { /* SMTP */ }

public class ChannelFactory {
    public static NotificationChannel get(ChannelType type) {
        return switch (type) {
            case PUSH  -> new PushChannel();
            case SMS   -> new SmsChannel();
            case EMAIL -> new EmailChannel();
        };
    }
}
```

---

## 11. SOLID Principles Mapping

| Principle | Application |
|---|---|
| **S**ingle Responsibility | `Innings` computes score; `CommentaryGenerator` writes text; `NotificationService` sends alerts; `MatchRepository` persists |
| **O**pen/Closed | New format (The Hundred) = new `MatchFormat` class; new consumer = new `MatchObserver`; no edits to `Match` |
| **L**iskov Substitution | Any `MatchFormat` or `NotificationChannel` can replace another without breaking callers |
| **I**nterface Segregation | Small interfaces: `MatchObserver`, `NotificationChannel`, `ScoringStrategy` instead of a god interface |
| **D**ependency Inversion | `ScoringService` depends on `MatchRepository` interface, not on a JPA/Mongo implementation |

---

## 12. Concurrency and Thread Safety

| Concern | Solution |
|---|---|
| Two scorers submit simultaneously | Single-writer per match: route all writes for a `matchId` to one partition/actor; or use optimistic locking with `version` on match aggregate |
| Out-of-order ball events | `sequenceNo` per match; reject gaps or duplicates (idempotency key) |
| Observers slow down scoring | Async dispatch via executor/queue; scoring path never blocks on notifications |
| Millions of readers | Immutable `ScoreboardSnapshot` cached (Redis); readers never touch the write model |
| Observer list modified while iterating | `CopyOnWriteArrayList` |
| Counters (viewers, stats) | `AtomicLong` / `LongAdder` |
| Duplicate notifications | Idempotency key `(userId, matchId, eventSeq)` |

**Design tip:** model each live match as an **actor** (single-threaded mailbox). This removes most locking issues.

---

## 13. API Design

### REST

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/matches?status=live` | List matches by status |
| `GET` | `/matches/{id}` | Match summary and live score |
| `GET` | `/matches/{id}/scorecard` | Full scorecard |
| `GET` | `/matches/{id}/commentary?page=&filter=` | Commentary (wickets/boundaries/all) |
| `POST` | `/matches` | Create match (Admin) |
| `POST` | `/matches/{id}/toss` | Record toss (Scorer) |
| `POST` | `/matches/{id}/balls` | Record ball (Scorer) |
| `DELETE` | `/matches/{id}/balls/last` | Undo last ball (Scorer) |
| `POST` | `/subscriptions` | Subscribe |
| `DELETE` | `/subscriptions/{id}` | Unsubscribe |
| `GET` | `/players/{id}/stats?format=T20` | Player stats |
| `GET` | `/search?q=kohli` | Search |

### Real-time

- `WS /live/matches/{id}` or **SSE** for score push. Messages are small deltas, not the whole scorecard.

### Sample Ball Request

```json
{
  "sequenceNo": 142,
  "bowlerId": "p_101",
  "strikerId": "p_007",
  "nonStrikerId": "p_018",
  "runsOffBat": 4,
  "extra": null,
  "wicket": null
}
```

---

## 14. Database Schema

```sql
CREATE TABLE player (
  id VARCHAR(36) PRIMARY KEY, name VARCHAR(100), role VARCHAR(20),
  batting_style VARCHAR(20), bowling_style VARCHAR(30), dob DATE
);

CREATE TABLE team (id VARCHAR(36) PRIMARY KEY, name VARCHAR(100), country VARCHAR(50));

CREATE TABLE team_player (team_id VARCHAR(36), player_id VARCHAR(36), PRIMARY KEY (team_id, player_id));

CREATE TABLE series (id VARCHAR(36) PRIMARY KEY, name VARCHAR(150), format VARCHAR(10), start_date DATE, end_date DATE);

CREATE TABLE match_info (
  id VARCHAR(36) PRIMARY KEY, series_id VARCHAR(36), team_a_id VARCHAR(36), team_b_id VARCHAR(36),
  venue_id VARCHAR(36), format VARCHAR(10), status VARCHAR(20),
  toss_winner_id VARCHAR(36), toss_decision VARCHAR(10),
  start_time TIMESTAMP, result_winner_id VARCHAR(36), result_margin VARCHAR(50),
  version BIGINT                       -- optimistic locking
);

CREATE TABLE innings (
  id VARCHAR(36) PRIMARY KEY, match_id VARCHAR(36), innings_no INT,
  batting_team_id VARCHAR(36), bowling_team_id VARCHAR(36),
  total_runs INT, wickets INT, legal_balls INT, extras INT
);

-- Append-only event log: SOURCE OF TRUTH
CREATE TABLE ball_event (
  match_id VARCHAR(36), sequence_no BIGINT, innings_no INT, over_no INT, ball_in_over INT,
  bowler_id VARCHAR(36), striker_id VARCHAR(36), non_striker_id VARCHAR(36),
  runs_off_bat INT, extra_type VARCHAR(10), extra_runs INT,
  wicket_type VARCHAR(20), batsman_out_id VARCHAR(36), fielder_id VARCHAR(36),
  reverted BOOLEAN DEFAULT FALSE, created_at TIMESTAMP,
  PRIMARY KEY (match_id, sequence_no)
);

CREATE TABLE commentary (
  id BIGINT PRIMARY KEY, match_id VARCHAR(36), sequence_no BIGINT, text TEXT, type VARCHAR(20), created_at TIMESTAMP
);

CREATE TABLE app_user (id VARCHAR(36) PRIMARY KEY, name VARCHAR(100), email VARCHAR(150));

CREATE TABLE subscription (
  id VARCHAR(36) PRIMARY KEY, user_id VARCHAR(36), target_type VARCHAR(10), target_id VARCHAR(36), event_types VARCHAR(100)
);
CREATE INDEX idx_sub_target ON subscription(target_type, target_id);
```

**Storage notes:** event log in an append-only store (Postgres partitioned / Cassandra); scoreboard snapshots in Redis; search in Elasticsearch/Trie.

---

## 15. Package Structure

```text
com.cricapp
├── api
│   ├── controller        # MatchController, ScoringController, SubscriptionController
│   └── dto               # BallRequest, ScorecardResponse
├── domain
│   ├── model             # Match, Innings, Over, BallEvent, Player, Team ...
│   ├── format            # MatchFormat, T20Format, ODIFormat, TestFormat
│   ├── state             # MatchState + implementations
│   ├── strategy          # ScoringStrategy, TargetCalculationStrategy
│   └── event             # MatchEvent, BallRecorded, InningsEnded ...
├── service
│   ├── MatchService, ScoringService, SubscriptionService, StatsService, SearchService
├── observer
│   ├── ScoreboardUpdater, CommentaryGenerator, NotificationService, StatsAggregator
├── notification
│   ├── channel           # PushChannel, SmsChannel, EmailChannel, ChannelFactory
├── repository            # Interfaces + JPA/Mongo implementations
├── command               # ScorerCommand, RecordBallCommand
└── config
```

---

## 16. Extensibility

| Change request | How the design handles it |
|---|---|
| Add "The Hundred" (100 balls, 5-ball sets) | New `MatchFormat`; `ballsPerOver`/set size configurable |
| DLS method for rain | New `TargetCalculationStrategy` |
| Super Over | New `Innings` flow in `MatchState` (`SuperOverState`) |
| New alert type (e.g., hat-trick) | New trigger in `NotificationService` or new observer |
| Women's / domestic leagues | Same model; metadata on `Series` |
| Multi-language commentary | `CommentaryGenerator` takes a `Locale`; template bundles |
| Auto-scoring via computer vision / feed | New `BallEventSource`; core engine unchanged |
| Fantasy points | New observer computing points from `BallEvent`s |
| DRS / review | New event type `ReviewEvent` that can amend a prior ball |

---

## 17. Edge Cases

- Wide / no-ball: extra delivery, over not advanced; no-ball allows free hit (T20/ODI)
- No-ball + run out is valid; no-ball + bowled is not out
- Byes/leg-byes count to team total and extras but not to bowler or batsman
- Run-out on a no-ball or while completing a run: which batsman is out and runs completed
- Retired hurt, retired out, "timed out", "obstructing the field"
- Batsman changes strike on odd runs; and at end of over (except when wicket falls at end of over and new batsman positioning)
- Bowler injured mid-over: another bowler completes the remaining balls
- Penalty runs (5 runs)
- Overthrows and boundary 4/6 with extras
- Rain: reduced overs, revised target, interrupted innings
- Tie, Super Over, bowl-out
- Follow-on (Test), declaration, innings forfeiture
- Concussion substitute
- Scorer error corrections after many balls (amend event vs undo chain)
- Duplicate submission (network retry): idempotency by `sequenceNo`

---

## 18. Interview Questions and Answers

### Design Questions

**Q1. What are the core entities, and which is the aggregate root?**
`Match` is the aggregate root. It owns `Innings`, which own `Over`s and `BallEvent`s. All changes go through `Match` to preserve invariants (e.g., only 10 wickets, over limits).

**Q2. Why is `BallEvent` immutable and why is it the source of truth?**
Immutability gives audit, replay, and thread safety. Scorecards, partnerships, and stats are projections, so they can be rebuilt after a bug fix or rule change, and undo becomes "mark reverted and recompute".

**Q3. How do you support T20, ODI, and Test without `if-else`?**
Strategy pattern: `MatchFormat` encapsulates overs, innings count, bowler limits, and target logic. `Match` depends on the interface only (Open/Closed).

**Q4. How do you notify multiple systems when a ball is bowled?**
Observer pattern. `Match` publishes events; scoreboard, commentary, notifications, and stats subscribe. Distributed form: Kafka topic per match with consumer groups.

**Q5. Why State pattern for match lifecycle?**
Operations are valid only in certain states (can't record a ball in `Scheduled`). State objects encapsulate valid transitions and remove large conditional blocks.

**Q6. How would you implement undo?**
Command pattern or event-sourcing: mark the last event as `reverted`, then rebuild/revert innings stats and publish `BallReverted` so clients correct the UI. Snapshots every N balls make rebuild cheap.

**Q7. How do you handle extras correctly in stats?**
- Wide: team +1 (or more), bowler charged, **not** a legal ball, batsman ball not faced.
- No-ball: team +1, bowler charged, not legal ball, batsman can score off bat (credited to batsman).
- Bye / leg-bye: team and extras, **not** charged to bowler, ball is legal and counts as faced.

**Q8. How do you calculate a maiden over?**
Over is complete (6 legal balls), zero runs off bat, no wides/no-balls; byes and leg-byes don't break a maiden.

**Q9. How would you add DLS?**
`TargetCalculationStrategy` interface with `StandardTarget` and `DLSTarget`. `MatchFormat` or `Match` delegates; interruptions create `Interruption` records that DLS consumes.

**Q10. How do you ensure observers never block or break scoring?**
Dispatch asynchronously via executor/queue, catch exceptions per observer, use a dead-letter queue for failed notifications, and keep the write path to just validate, apply, persist.

### Concurrency / Scale

**Q11. Two scorers submit the same ball. What happens?**
Each event has a per-match `sequenceNo` (unique key). Duplicate is rejected or treated idempotently; optimistic locking (`version`) prevents lost updates.

**Q12. How do you serve millions of readers without hurting the scorer path?**
CQRS: scorer writes to the event log; observers produce a denormalized scoreboard in Redis/CDN; clients get updates via WebSocket/SSE fan-out or short polling with ETag/caching.

**Q13. Push or pull for live scores?**
Push (WebSocket/SSE) for engaged users, with fallback to polling (cacheable at CDN with 1 to 2 s TTL) for scale and unreliable networks. Send deltas, not full scorecards.

**Q14. Which parts need strong consistency?**
Ball ordering and aggregate invariants (write side). Scoreboard views, stats, and notifications can be eventually consistent.

### Pattern / Principles

**Q15. Why not a Singleton `Match`?**
Many matches run simultaneously; each is a separate aggregate. Singleton would be wrong and untestable. Singletons are acceptable only for stateless shared infra, and DI is preferred.

**Q16. Where is Factory used?**
`MatchFactory` builds a `Match` with the right `MatchFormat`, innings count, and rules; `ChannelFactory` creates notification channels.

**Q17. Where would Decorator fit?**
Commentary enrichment: base text plus boundary, milestone, and wicket decorations, composable and independent.

**Q18. How is SRP respected?**
`Innings` handles score math, `Over` handles ball grouping, `CommentaryGenerator` text, `NotificationService` alerts, `Repository` persistence.

**Q19. Which principle would you violate if `Match` had `sendSms()`?**
SRP (and DIP). Notifications belong in a service reached through an observer and channel abstraction.

### Extensibility / Edge

**Q20. How would you add "Super Over"?**
Add `SuperOverState`; create two single-over `Innings` with 1-over format and 2-wicket limit; `MatchFormat.onTie()` returns the tie-break strategy.

**Q21. How to support fantasy points later?**
Add a `FantasyPointsObserver` consuming `BallRecorded` events; no changes in the core.

**Q22. How would you test the scoring engine?**
Unit test `Innings.applyBall` with table-driven cases (extras, wickets, strike changes). Property-based tests: total runs equals the sum of event runs; legal balls per over never exceed 6. Replay a recorded real match and compare with the official scorecard.

**Q23. How would you design search for players and teams?**
Trie or Elasticsearch with prefix/fuzzy matching, a separate index updated asynchronously from the write model.

**Q24. How do you compute career stats efficiently?**
`StatsAggregator` observer incrementally updates per-player, per-format counters on match completion (or per ball into a streaming aggregate), rather than scanning all events each time.

**Q25. What would you do if a scorer fixes a mistake 3 overs later?**
Support an `AmendBallCommand` that edits the historical event (new version), recomputes derived state from that point (replay), re-publishes corrected scoreboard, and logs the amendment for audit.

### Quick-fire

| Question | Short answer |
|---|---|
| Is `Over` an entity or value object? | Entity within the Innings aggregate (has identity by number and bowler) |
| Where to keep strike rotation logic? | Inside `Innings.applyBall` |
| Should observers be sync or async? | Async, with isolation |
| How to avoid `if (format == T20)`? | Strategy (`MatchFormat`) |
| Composition vs inheritance for `T20Match`/`ODIMatch`? | Composition: one `Match` plus `MatchFormat` |
| Best concurrency model per match? | Single-writer / actor |

---

## 19. 45-Minute Interview Strategy

| Time | Activity |
|---|---|
| 0 to 5 min | Clarify requirements; list FR, NFR, out-of-scope; confirm formats and real-time needs |
| 5 to 10 min | Identify actors, use cases, and core entities; state `BallEvent` as source of truth |
| 10 to 25 min | Class diagram: `Match`, `Innings`, `Over`, `BallEvent`, `MatchFormat`, `MatchState`, observers |
| 25 to 35 min | Walk through `recordBall` pseudocode: extras, wickets, strike rotation, over end, observer publish |
| 35 to 40 min | Patterns: Observer, Strategy, State, Command, Factory, Builder (justify each in one line) |
| 40 to 45 min | Concurrency, extensibility (DLS, Super Over), edge cases, trade-offs |

### Common Mistakes to Avoid

- Putting scoring logic inside `Match` or controllers instead of `Innings`
- Mutable `Ball` objects with no audit trail
- Hard-coding T20 rules (20 overs, 4 overs per bowler)
- Notifying users synchronously from the scoring path
- Treating wides/no-balls as legal deliveries
- Ignoring undo and corrections
- Forgetting idempotency and ordering of events
- Overusing Singleton

### Final Checklist

- [ ] Requirements and assumptions stated
- [ ] Aggregate root identified (`Match`)
- [ ] Event-sourced `BallEvent` explained
- [ ] Class diagram with relationships and multiplicity
- [ ] At least 4 patterns, each with a justification
- [ ] Core pseudocode (`recordBall`, `applyBall`)
- [ ] Concurrency story (single writer, async observers)
- [ ] Extensibility examples (new format, DLS, Super Over)
- [ ] Edge cases (extras, run-outs, rain, ties)

---

*Tip: Render the Mermaid diagrams on GitHub, GitLab, VS Code (Markdown Preview Mermaid Support), or at mermaid.live.*
