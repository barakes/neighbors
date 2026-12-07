# שכנים – Neighbors

[![CI](https://github.com/barakes/neighbors/actions/workflows/ci.yml/badge.svg)](https://github.com/barakes/neighbors/actions/workflows/ci.yml)

A quiet place to be together, for people who spend most of their time at home and find it hard to go out.
No chat, no profiles, no likes, no streaks. You see a building at night: every lit window is someone
who is here right now. You can just be there, or do one small thing alongside the others.

**Try it:** https://small-steps-elsi.onrender.com
*(Free hosting: the first visit after a period of inactivity can take up to a minute while the server wakes up.
On a phone, "Add to home screen" installs it like an app.)*

> **Status:** a mental-health professional reviewed the first version, and her answers are now in the app
> (a first screen that says this isn't therapy, a fuller list of help lines, "not yet", "something else", kind words).
> A second round of her review, on the new wording, is in progress. Everything that may still change lives in
> one place in the code (`TEXTS`, `GROUPS` and `STUCK` in `app.js`, `TEXTS` in `ladder.js`, `DEFAULT_STEPS` in `LadderService`).

---

## What it does

**Clear from the first screen**
- Before entering, once on each phone: this is a place for small steps together, **not diagnosis and not therapy**,
  open 24/7, and usable even when no neighbors are around. After that, a quiet line under the building says it again.

**Quiet presence**
- Press **"אני כאן"** ("I'm here") and your window lights up. The server gives you a random window of your own;
  everyone sees the same building, and only your phone knows which window is yours (it has a light frame).
- Pick a small task (drink a glass of water, open a window, step out to the balcony...), or write your own
  in one short line ("something else", in every group). Press **"עשיתי"** ("done"): a few warm words
  ("הצלחת!", "וואו!") and your window glows for a moment for everyone.
- The app doesn't say how many others are busy right now: the professional review pointed out that it invites comparing.
- The server never learns which task you picked, only that you're doing *something*. A task that isn't marked
  done disappears quietly after 30 minutes: no failure, nothing stored.
- **"עוד לא עשיתי" ("not yet")** opens a short conversation written in advance: *"What makes it hard right now?"*
  Each answer ("it looks too big", "I have no strength", "I'm afraid of what will happen"...) gets its own reply
  and next steps: try again, an easier task, or just stay. "It's very hard, not only the task" leads straight to
  the help page. No free text and no AI: every reply can be checked by a professional, and nothing leaves the phone.
- **Every reply can be heard** ("🔊 להקשיב"), only when the person presses: never by itself, since someone may be
  among other people. Recorded once in a calm voice (`tools/make-voice.mjs`, ElevenLabs, chosen among the free
  voices with `tools/voice-samples.mjs`) and served with the site, so no outside service is involved while it's
  used, and it plays offline. A reply whose wording changed has no voice until it's recorded again.
- **"תזכירו לי אחר כך" ("remind me later")**, only when the person asks: in 15 minutes, an hour or 3 hours, or today at
  any time the person picks (so a task picked in the morning can wait for the evening), a
  notification says *"As agreed, we're reminding you: the task you chose is waiting. And if now isn't a good time,
  that's fine too."* Opening it goes straight back to the task. Once, never again, and "done" cancels it.
  Never "you haven't been here for 3 days". No account needed: a reminder belongs to a phone, not to a person.
- **Kind words.** When a neighbor's window glows, you can send them one of six fixed words ("כל הכבוד!", "להמשיך כך!"...).
  Only they see it, at most once from each neighbor for each finish, and only within 2 minutes.
  Nobody is ever told how many kind words they didn't get.
- People with a ladder get another group, **"הסולם שלי"**: their own steps as tasks. Doing one together with the
  neighbors also marks it on the ladder. The presence channel still hears only "start": the step never leaves the phone that way.

**My successes ("ההצלחות שלי")**
- Every task marked "done" is counted, on the phone only: how many times each task was done in the last week,
  and on which days. Not "I did it once", but how often it comes back (the professional's second review).
- Every day of the week at least once: "on the right way". Twice: "getting stronger". Three times: "it's becoming a habit".
  Nothing is said about a week that wasn't like that, and nothing here needs an account or leaves the phone.

**Ideas and feedback, only when people choose to send them**
- After a task someone wrote themselves, they can press **"offer this task to everyone"**. It's sent without a name
  or anything about them; if it fits, the developer adds it to everyone's list in the code.
- **"What do you think of שכנים?"**: how much it helps (1-5) and what's missing. The page says plainly that nobody
  reads it right away and it isn't a professional, with a link to the help lines right beside the box.
- The developer reads both on an admin page, with a password that exists only as an environment variable
  (`ADMIN_TOKEN`, 32+ characters; without it the admin doesn't exist at all, every request is a 404). Wrong guesses
  are limited, the comparison takes the same time whatever was typed, and what was handled is deleted.
  Anything left is deleted after 180 days. No address is stored: it's used only, in memory, to limit sending.

**A ladder out ("סולם החוצה")**, being replaced by "my successes" (the link on the home screen now goes there)
- A personal ladder of small steps, from inside the room to sitting in a café. Add your own steps, edit,
  reorder or delete them, and mark a step as done.
- A reached step stays reached: a hard day doesn't take it away.
- The page starts by explaining what the ladder is for, before asking anyone to sign up.
- Needs an account only to keep the ladder. Everything you write is encrypted before it's stored.
- Steps are marked on the ladder only by the person, from the ladder or from its own group: the app doesn't
  guess that "open a window" was the step "open the shutter". Whether to offer that is a question for the professional review.

**Help, always**
- **"קשה מאוד עכשיו? כאן יש עזרה"** is a button fixed at the bottom of every screen. It opens a page of help lines:
  emergency numbers, ERAN, SAHAR, NATAL, the national resilience center, the sexual-assault crisis lines, the LGBTQ
  line, and last the health funds' lines, numbers that dial on tap.
  It works without signing in, **and without internet**: the app keeps it on the phone.

## Privacy and security

The guiding rule: whatever isn't collected can't leak.

- **Presence lives only in the server's memory.** Who was here, and when, is never written anywhere.
- **Accounts hold a username and a BCrypt password hash.** No email, no phone, no real name.
- **Ladder steps are encrypted with AES-256-GCM** (`TextCipher`) before they reach the database:
  - a new random IV for every text, so the same step never looks the same twice;
  - GCM detects changed bytes instead of decrypting them into garbage;
  - each text is bound to its owner (associated data), so bytes copied into someone else's row won't decrypt;
  - the key comes only from an environment variable, and the server refuses to start without a valid one.
  A test reads the raw bytes from the table and checks that the words don't appear in them.
- **Sign-in tokens are random, and only their SHA-256 hash is stored.** The tables alone can't sign anyone in.
  Tokens expire after 30 days and are cleaned up.
- **Same answer, same time** for an unknown username and a wrong password, so nobody can find out who has an account.
- **Attempt limits:** 10 wrong passwords in 15 minutes, or 5 sign-ups an hour, from one address (a sliding window).
  Once blocked, even the right password waits, so an attacker can't tell which guess was right.
- **The real client address behind the proxy:** Render serves through Cloudflare, so the server itself sees a
  Cloudflare address, and `X-Forwarded-For` can be faked by the client. I tested this on a live server
  with forged headers (in [PlainLetter](https://github.com/barakes/PlainLetter)): `CF-Connecting-IP` is written by
  Cloudflare, and requests that try to send it are refused. The limits count by it (`ClientAddress`).
- **"Delete my account" deletes everything at once**, account, tokens and ladder (`ON DELETE CASCADE`), with no waiting period.
- **Someone else's step answers 404**, exactly like a step that doesn't exist.
- **Text people write is always shown as text** (`textContent`, never `innerHTML`), so it can't run as code.
- **The offline copy never includes API answers**, so one person's ladder can't stay on a shared phone.
- **No third parties:** no analytics, no ads, no external fonts (loading one would tell another company who visits).
  The one exception is reminders, which can't work without the phone maker's push service (Google, Apple, Mozilla).
  So they're opt-in, and **every message is encrypted for the phone alone** (RFC 8291, written with the JDK only and
  checked byte for byte against the RFC's own example): the push service carries it but can't read it.
- **Reminders keep almost nothing:** the phone's push address, its keys and the time. Not the task, not an account.
  Sent once and deleted. The text never says what the task is or what the app is for: a locked screen is seen by others.
- **The server sends pushes only to real push services** (Google, Apple, Mozilla, Microsoft), over plain HTTPS,
  without following redirects. Otherwise anyone could make it send requests to any address (SSRF).
- **VAPID** (RFC 8292): every push is signed with the server's private key, so nobody else can send to these phones
  even if they learn a push address. The server refuses to start without the keys, or with two keys that aren't a pair.
- **Security headers on every answer** (`SecurityHeadersFilter`): a strict **Content-Security-Policy** (scripts and
  styles only from this site, as files: no inline scripts at all, so injected code wouldn't run even if it got in),
  `Referrer-Policy: no-referrer` (a help line never learns which app someone came from), `nosniff`,
  no camera/microphone/location, HTTPS only, and no framing by other sites.

## Keeping presence honest

- **No ghost windows.** A phone that sleeps or loses signal often disappears without closing its connection.
  The page sends a small `ping` every 25 seconds; a page silent for 90 seconds is let go and its window goes dark
  for everyone. When the phone wakes, the page reconnects at once and lights its window again (and its task, if it was doing one).
- **Leaving says goodbye.** Going to the ladder or the help page closes the connection properly, so the window
  goes dark at once instead of looking like a second neighbor for a minute and a half.
- **No glow storms.** A window glows at most once a minute, however many times someone presses "done".
  Picking another task while already busy changes nothing anyone can see, so it sends nothing.
- **No fake crowds.** At most 10 lit windows and 20 open pages from one address. Not lower on purpose:
  Israeli mobile networks put many unrelated people behind one IPv4 address (CGNAT), and a limit of 2 or 3
  would shut out real people who just happen to use the same carrier.

## Reliability

- **The server doesn't sleep in the evening.** The free plan puts it to sleep after 15 minutes without visitors,
  and waking takes up to a minute: too long for someone opening the app on a hard evening. A scheduled GitHub Action
  (`wake.yml`) visits it every 10 minutes from 16:00 to 00:00 Israel time (winter), when people are most likely to come.
  Not around the clock, because the free hours are shared with my other projects.
- **The help page works offline**, from the copy the service worker keeps on the phone.
- **Reminders only when the server can keep them.** A sleeping server can't send anything, so a reminder is offered
  only for times inside the awake hours (the same hours as `wake.yml`, in UTC so they don't move with daylight saving).
  One that came due while the server slept anyway is dropped rather than sent hours late. With a server that never
  sleeps, the hours are set to empty and any time works, with no code change.
- **Updates reach everyone.** The service worker always asks the server first (`cache: "no-cache"`), and the server
  tells browsers to check before reusing their copy. Without this, a browser once served an old page with a new
  script after an update, and the page stopped working until a hard refresh.

## Accessibility and calm

- Your window differs from the others by **a frame, not only a color**; reached steps say so in words.
- The count is also said in words (`aria-live`) for screen readers; the building itself is decorative.
- Big touch targets (44–64 px), visible keyboard focus, and **no animation** for people who asked their phone for less motion.
- Warm wording, no "you haven't been here for 3 days", no points that go down.
- Before a destructive action (deleting the account), the focus goes to "cancel".

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2 (Web MVC, WebSocket, Data JPA, Validation, Scheduling) |
| Database | PostgreSQL 17 (Neon), Flyway migrations, Hibernate schema validation |
| Security | AES-256-GCM (`javax.crypto`), BCrypt (Spring Security Crypto), SHA-256 hashed tokens |
| Push | Web Push with RFC 8291 encryption and VAPID (RFC 8292), ECDH P-256, HKDF, ES256: JDK only, no library |
| Real-time | Raw WebSocket with a tiny protocol (`here`, `start`, `done`, `cheer`, `ping`) |
| Client | Plain HTML, CSS and JavaScript; an installable web app (manifest + service worker) |
| Tests | JUnit, Mockito, Testcontainers (a real PostgreSQL) |
| CI/CD | GitHub Actions (tests on every push, a scheduled wake-up), Docker (multi-stage, non-root), Render |

## Architecture

```mermaid
flowchart LR
    P[Phone or browser] <-- WebSocket --> PH[PresenceHandler<br/>in memory only<br/>pings, limits]
    PH --> CA[ClientAddress]
    P -- HTTPS / JSON --> F[SecurityHeadersFilter]
    F --> AC[AccountController]
    F --> LC[LadderController]
    AC --> L[AttemptLimiter + ClientAddress]
    AC --> AS[AccountService<br/>BCrypt, hashed tokens]
    LC --> AS
    LC --> LS[LadderService]
    LS --> TC[TextCipher<br/>AES-256-GCM]
    F --> RC[ReminderController]
    RC --> RS[ReminderService<br/>every minute: what's due]
    RS --> WP[WebPushCrypto + Vapid]
    WP -- encrypted push --> PS[Push service<br/>Google, Apple, Mozilla]
    PS -. notification .-> P
    AS --> DB[(PostgreSQL<br/>accounts, login_tokens,<br/>ladder_steps, reminders)]
    LS --> DB
    RS --> DB
    SW[Service worker] -. keeps pages offline .-> P
```

Presence never touches the database. The ladder's text is encrypted before it leaves `LadderService`,
so the database only ever sees bytes.

## API

| Method | Path | Description |
|---|---|---|
| `WS` | `/ws/presence` | Send `here`, `start`, `done`, `cheer SEAT KIND` (a kind word, by its number in a fixed list), and `ping` every 25 s. Receive `presence` (count, busy, lit windows), `you` (your window), `done` (a window to glow), `cheer` (a kind word for you), `tooMany` (too many windows from this address). |
| `POST` | `/api/account/register` | `{"username","password"}` → `201 {"username","token"}`; `400`, `409` name taken, `429` |
| `POST` | `/api/account/login` | `{"username","password"}` → `{"username","token"}`; `401`, `429` |
| `GET` | `/api/account/me` | → `{"username"}`; `401` |
| `POST` | `/api/account/logout` | → `204` |
| `DELETE` | `/api/account` | Deletes the account and everything in it → `204` |
| `GET` | `/api/ladder` | The ladder, bottom step first (the default ladder the first time) |
| `POST` | `/api/ladder` | `{"text"}` → `201`, the new step at the top; up to 20 steps of up to 80 characters |
| `PUT` | `/api/ladder/{id}` | `{"text"}` → the step |
| `DELETE` | `/api/ladder/{id}` | → `204` |
| `POST` | `/api/ladder/{id}/reached` | → the step, reached for good |
| `PUT` | `/api/ladder/order` | `{"ids":[...]}`, every step exactly once → the ladder in its new order |
| `GET` | `/api/reminders/options` | `{"publicKey","minutes":[...],"times":[...],"fromUtc","untilUtc"}`: the server's VAPID key and the choices it can keep now |
| `POST` | `/api/reminders` | `{"endpoint","p256dh","auth","minutes"}`, or `"at"`: one of the offered times → `201`; `400` not a push service, bad keys or a time it can't keep; `429` |
| `POST` | `/api/reminders/cancel` | `{"endpoint"}` → `204` |

Every `/api/ladder` and account call (except register and login) needs `Authorization: Bearer <token>`.
Reminders need no account.

## Running it

Needs Java 25, a PostgreSQL database, and these environment variables:

| Variable | What |
|---|---|
| `DB_URL` | `jdbc:postgresql://host/dbname?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | the database user |
| `LADDER_KEY` | Base64 of 32 random bytes. Keep a copy somewhere safe: without it, saved ladders can't be read. |
| `VAPID_PUBLIC_KEY`, `VAPID_PRIVATE_KEY` | The server's push keys. Run `VapidKeyGenerator` once (right-click, Run) and copy the two values. |

A key, in PowerShell:

```
$b = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Then `./gradlew bootRun` and open http://localhost:8080. Flyway creates the tables on the first start.

## Tests

`./gradlew test` (Docker must be running): 118 tests, run by GitHub Actions on every push.

- **Presence:** windows, tasks, the 30-minute timeout (with a clock the test moves forward), who hears what,
  silent pages let go after 90 seconds, pings keeping a page alive, one glow a minute, the per-address limits,
  and kind words: only to someone who just finished, only they hear it, once per neighbor per finish,
  never to yourself, and nothing outside the fixed list.
- **Accounts:** unique names regardless of case, Hebrew names, hashes only, the same answer for unknown names and
  wrong passwords, expired tokens, deleting everything.
- **Ladder:** the default ladder, editing and reordering, nobody touching someone else's steps, limits, and
  **the raw database bytes don't contain the text**.
- **Encryption:** round trip, a new IV every time, changed bytes refused, another owner's row refused, another key refused.
- **Push:** the encryption matches RFC 8291's example **byte for byte**; the VAPID token is signed and verifiable;
  mismatched keys are refused at start.
- **Reminders:** sent once when due and not before, replaced when asked again, cancelled by "done", dropped when
  the server woke too late, only real push services (no `http`, other hosts, look-alike hosts, user info or other ports),
  only the offered times and only in the awake hours, and one phone's broken keys don't stop the others.
  "Today at..." is checked in winter and in summer time: a morning request for the evening is sent in the evening,
  and a time the server would still be asleep for isn't offered.
- **Limits:** the sliding window, separate addresses, the client address header (for HTTP and for WebSocket).
- **The HTTP API end to end:** real requests through the controllers and the headers filter, checking the
  status codes: 401 without a token, 404 for someone else's step, 400 and 409 on sign-up, 429 after too many
  attempts (and not for another address), and the security headers on API answers.

Database tests run against a real, temporary PostgreSQL in Docker (Testcontainers), never against the production database.

## Limitations

- Free hosting: outside the evening hours the server may sleep and take up to a minute to wake. Presence also starts over after a restart.
- Presence lives in one server's memory, which fits one instance. Several instances would need a shared channel (for example Redis pub/sub).
- The sign-in token is kept in the browser's local storage, which suits an app without user-generated HTML;
  a version with more users would move it to an `HttpOnly` cookie.
- The help lines and their hours were checked in November 2026 and must be checked again before every release.
  The lines that answer right away come first; the health funds' lines come last, with a note that they can keep
  someone waiting. Every number is checked against an official or primary source before it's added.
