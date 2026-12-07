// "שכנים" – a building at night. Every lit window is someone here right now.

// ---------------------------------------------------------------------------------------------
// All the words people see, in one place.
// These are waiting for the mental-health professional's review (questions 1-10 in
// "שכנים – מה אני מבקש לבדוק"). Change them here only; nothing else in the code holds text.
// ---------------------------------------------------------------------------------------------
const TEXTS = {
    // The first screen, once on each phone (question 4).
    introTitle: "ברוכים הבאים ל\"שכנים\"",
    introText: [
        "כאן עושים צעדים קטנים ביחד, בלי לדבר עם אף אחד.",
        "\"שכנים\" היא לא אבחון ולא טיפול. היא עוד כלי שיכול לעזור להתמודד ביום־יום, וגם לצד טיפול, אם יש.",
        "האפליקציה פתוחה תמיד, 24 שעות ביממה. אפשר להשתמש בה גם כשאין שכנים מחוברים.",
        "אם קשה מאוד, יש קישור לעזרה בכל מסך.",
    ],
    introOk: "הבנתי, להיכנס",
    // Under the building, always (the full first screen is shown only once on each phone).
    notTherapy: "\"שכנים\" היא לא טיפול. בכל מצוקה, יש עזרה בכפתור למטה.",

    greetingBefore: "טוב שבאת",
    greetingAfter: "החלון שלך דלוק",
    connecting: "מתחבר...",
    reconnecting: "מתחבר מחדש...",

    // Before pressing "I'm here": how many are here.
    nobodyYet: "כרגע אין כאן עוד שכנים, ואפשר להיכנס בכל זאת. החלון שלך יכול להיות הראשון.",
    oneHere: "עכשיו ער כאן שכן אחד",
    manyHere: (n) => `עכשיו ערים כאן ${n} שכנים`,

    // After pressing: how many others are here with you.
    firstWindow: "כרגע אין כאן עוד שכנים, ואפשר להמשיך בכל זאת. הצעד הזה בשבילך.",
    oneWithYou: "עוד שכן אחד ער איתך",
    manyWithYou: (n) => `עוד ${n} שכנים ערים איתך`,

    hereButton: "אני כאן",
    hereNote: "אין צורך לדבר עם אף אחד. רק להיות.",
    tooMany: "מהחיבור הזה כבר דולקים הרבה חלונות. אפשר לנסות שוב בעוד כמה דקות.",

    groupsQuestion: "רוצה לעשות משהו קטן ביחד עם השכנים? במה להתחיל?",
    justBeing: "גם רק להיות כאן נחשב.",
    groupTitle: (name) => `${name}: מה מתאים לך עכשיו?`,
    back: "חזרה",
    otherGroup: "אחר",
    otherGroupHint: "משימה משלך",
    otherChoice: "אחר...",
    customLabel: "משימה אחת, במשפט קצר. אף אחד אחר לא רואה אותה.",
    customPlaceholder: "למשל: לנקות את הבית",
    customStart: "להתחיל",
    successesLink: "ההצלחות שלי",
    feedbackLink: "מה דעתך על \"שכנים\"?",
    // A task the person wrote: they may offer it to everyone (second review). Only if they press, nothing about them.
    suggest: "להציע את המשימה הזאת לכולם",
    suggestNote: "המשימה תישלח בלי שם ובלי שום פרט עליך. אם היא תתאים, נוסיף אותה לכולם.",
    suggestSent: "תודה! שלחנו את ההצעה.",
    suggestFailed: "לא הצלחנו לשלוח עכשיו. אפשר לנסות שוב בעוד רגע.",

    doing: (task) => `עכשיו: ${task}`,
    // No line about how many others are busy (question 10): it invites comparing.
    doneButton: "עשיתי",
    notYetButton: "עוד לא עשיתי",
    changeTask: "לבחור משהו אחר",

    // "Remind me later" (question 16: "as agreed, we remind"). The reminder's own words are in sw.js.
    remindButton: "תזכירו לי אחר כך",
    remindQuestion: "מתי להזכיר?",
    remindChoice: { 15: "בעוד רבע שעה", 60: "בעוד שעה", 180: "בעוד שלוש שעות" },
    remindNote: "ההתראה לא תגיד מה המשימה. היא רק תזכיר שמשהו קטן מחכה לך.",
    remindSet: { 15: "נזכיר לך בעוד רבע שעה.", 60: "נזכיר לך בעוד שעה.", 180: "נזכיר לך בעוד שלוש שעות." },
    remindAtLabel: "או בשעה שנוח לך, היום:",
    remindAtButton: "להזכיר בשעה הזאת",
    remindAtRange: (from, until) => `אפשר לבחור שעה בין ${from} ל־${until}.`,
    remindSetAt: (time) => `נזכיר לך היום ב־${time}.`,
    remindHours: (from, until) => `אפשר לקבל תזכורות בין ${from} ל־${until}. נשמח להזכיר לך אז.`,
    remindNoSupport: "בטלפון הזה אי אפשר לקבל תזכורות מהדפדפן. באייפון, צריך קודם להוסיף את \"שכנים\" למסך הבית.",
    remindBlocked: "ההתראות חסומות. אפשר לאפשר אותן בהגדרות של הטלפון או של הדפדפן.",
    remindFailed: "לא הצלחנו לקבוע תזכורת. אפשר לנסות שוב בעוד רגע.",

    // "Not yet": a short conversation with answers written in advance. No free text, nothing leaves the phone.
    stuckQuestion: "מה הכי מקשה עכשיו?",
    tryAgain: "אני מנסה",
    easierTask: "משימה קלה יותר",
    justBeHere: "רק להיות כאן",
    anotherWord: "עוד מילה טובה",
    getHelp: "לעזרה מיידית",
    listen: "🔊 להקשיב",
    stopListening: "⏹ לעצור",

    // After "done", one of these in turn (questions 8 and 12).
    doneTitles: ["יפה!", "הצלחת!", "כל הכבוד!", "איזה יופי שהתגברת!", "וואו!", "זה מעולה!", "להמשיך כך!"],
    doneNote: "החלון שלך זוהר עכשיו אצל כל השכנים.",
    doneNoteLadder: "החלון שלך זוהר עכשיו אצל כל השכנים, והצעד סומן בסולם שלך.",
    again: "עוד משהו קטן?",

    // Kind words between neighbors (questions 12 and 13). Only these, never free text.
    // The order matters: the server knows them by their number in this list (CHEER_KINDS = 6).
    cheers: ["כל הכבוד!", "הצלחת!", "איזה יופי שהתגברת!", "וואו!", "זה מעולה!", "להמשיך כך!"],
    cheerQuestion: "מישהו מהשכנים סיים עכשיו משהו קטן. רוצה לשלוח מילה טובה?",
    cheerLater: "לא עכשיו",
    cheerSent: "נשלח. תודה שעודדת.",
    cheerReceived: (word) => `מישהו מהשכנים שלח לך: ${word}`,

    // A fifth group, only for people with a ladder: their own steps as tasks.
    ladderGroup: "הסולם שלי",
    ladderHint: "הצעדים שלך",
    reachedMark: (text) => `✓ ${text}`,
};

// The draft list of small tasks (questions 5-8). Up to 6 in each group, and "something else" in each.
const GROUPS = [
    { name: "גוף", hint: "מים, מקלחת, מתיחה",
      tasks: ["לשתות כוס מים", "להתקלח", "להתמתח שתי דקות", "לאכול משהו קטן", "להחליף בגדים", "לנשום עמוק חמש פעמים"] },
    { name: "בית", hint: "חלון, מיטה, כלים",
      tasks: ["לפתוח תריס", "לפתוח חלון", "לסדר את המיטה", "לשטוף כמה כלים", "להוציא את הזבל", "להכין כוס תה"] },
    { name: "חוץ", hint: "מרפסת, פינה, מכולת",
      tasks: ["לצאת למרפסת", "לעמוד בכניסה לבניין", "לבדוק את תיבת הדואר", "ללכת עד הפינה", "לקנות דבר אחד במכולת", "לשבת על ספסל"] },
    { name: "קשר", hint: "הודעה, שיחה",
      tasks: ["לענות להודעה אחת", "לשלוח \"מה נשמע\" למישהו", "להתקשר לבן משפחה", "לכתוב לחבר ותיק", "לשלוח תמונה למישהו"] },
    // Only the person's own task.
    { name: TEXTS.otherGroup, hint: TEXTS.otherGroupHint, tasks: [], custom: true },
];

// "Not yet" (waiting for the professional's review). Each answer has its own reply and next steps.
// The next steps: "try" back to the task, "easier" another task, "be" just stay here,
// "more" another kind word, "help" the help page.
const STUCK = [
    // Second review: every reply has a moment of imagining doing it; fear is met with "what's the worst, how likely,
    // and how bad would it really be". Not for "it's very hard": that one goes straight to help.
    { answer: "זה נראה גדול מדי",
      reply: "צעד גדול אפשר לחלק לכמה צעדים קטנים. אפשר לדמיין שעושים רק את החלק הראשון, הכי קטן. ואם עדיין קשה, אפשר לבחור משימה אחרת ולחזור לזו אחר כך.",
      next: ["try", "easier"] },
    { answer: "אין לי כוח",
      reply: "יש ימים כאלה, וזה בסדר. אפשר לנוח רגע ולאגור כוח. בינתיים אפשר לדמיין שעושים את זה, לאט ובנחת, ולנסות כשמרגישים מוכנים.",
      next: ["be", "try"] },
    { answer: "יש לי חשש ממה שיקרה",
      reply: "אפשר לנסות להבין ממה החשש. מה הדבר הכי גרוע שיכול לקרות? כמה סביר שזה באמת יקרה? וגם אם זה יקרה, כמה גרוע זה יהיה באמת? עכשיו אפשר לדמיין שעושים את זה, ושזה עובר בסדר.",
      next: ["try", "more"] },
    { answer: "לא ברור לי מאיפה להתחיל",
      reply: "אפשר להתחיל מהתנועה הראשונה: לקום, או רק להזיז את הרגליים. אפשר לדמיין את התנועה הזאת, ואז את מה שבא אחריה.",
      next: ["try", "more"] },
    { answer: "קשה לי להאמין שזה יעזור",
      reply: "לא צריך להאמין כדי לנסות. אפשר לדמיין איך ירגיש אחרי שעושים את זה, ולנסות פעם אחת.",
      next: ["try", "easier"] },
    { answer: "משהו אחר",
      reply: "אולי יש משהו אחר שמפחיד? אפשר לחשוב מה הדבר הכי גרוע שיכול לקרות: האם זה באמת כל כך גרוע? והאם זה באמת יכול לקרות?",
      next: ["try", "more"] },
    { answer: "קשה לי מאוד, לא רק המשימה",
      reply: "תודה על השיתוף. כדאי לדבר עם מישהו עכשיו. יש אנשים שזמינים בכל שעה ויודעים לעזור.",
      next: ["help"] },
];

// Kind words for "another kind word", one at a time, in turn.
// The replies and the kind words say nothing as "you" (male or female): without niqqud, words like
// "עשית" or "לך" can be read either way, and the voice (tools/make-voice.mjs) once read some of them as female.
const KIND_WORDS = [
    "זה בסדר. אין שעון ואין לחץ.",
    "כבר יש צעד ראשון: להיכנס ולבחור משימה. זה לא מובן מאליו.",
    "לפעמים הכי קשה זה רק להתחיל. מה הצעד הראשון, הכי קטן?",
    "אפשר לעשות רק חלק. גם חצי זה צעד.",
    "אם זה מרגיש כבד, אפשר לספור עד שלוש ולנסות.",
    "אם היום זה לא הולך, אפשר לבחור משימה קלה יותר. זה לא כישלון.",
    "גם אם זה עוד לא קרה, אפשר להמשיך כשמתאים.",
];

const TOKEN_KEY = "neighbors.token"; // the same as in ladder.js
const INTRO_KEY = "neighbors.introSeen";
const REMINDER_KEY = "neighbors.reminder"; // the task a reminder is for: kept on the phone only
// "I'm here" is remembered while the app stays open, so coming back from the ladder or the help page
// doesn't ask again.
const HERE_KEY = "neighbors.here";
const WINDOWS = 30;        // the same as SEATS on the server
const GLOW_MS = 2500;
const PING_MS = 25_000;    // the server lets go of a page silent for 90 seconds
const RECONNECT_MS = 3000;
const CHEER_OFFER_MS = 60_000;   // the server accepts a kind word for 2 minutes after someone finishes
const CHEER_SENT_MS = 2500;
const CHEER_RECEIVED_MS = 8000;

const $ = (id) => document.getElementById(id);

// What the screen shows. step: start, groups, tasks, doing, stuck, reply or done.
const state = {
    step: "start",
    group: null,
    task: null,
    here: 0,      // how many pressed "I'm here", the reader included once they pressed
    busy: 0,      // how many are doing a task right now, the reader included
    seats: [],    // the lit windows
    mySeat: -1,   // the reader's window, once the server gave one
    ladder: [],   // the reader's own ladder steps, if they're signed in (stays on the phone)
    ladderStep: null, // the ladder step being done now, if the task came from the ladder
    reply: null,  // on the reply panel: { text, next }
};

let kindWordIndex = 0;
let doneTitleIndex = 0;
let cheerSeat = -1;        // the window a kind word would go to now
let cheerOfferTimer = null;
let cheerReceivedTimer = null;

let socket = null;
let leaving = false; // the page is being left: don't reconnect
let pingTimer = null;
let reconnectTimer = null;

// --- Building the screen once -------------------------------------------------------------------

const building = $("building");
const windows = [];
for (let i = 0; i < WINDOWS; i++) {
    const w = document.createElement("div");
    w.className = "window";
    building.insertBefore(w, building.querySelector(".door"));
    windows.push(w);
}

$("here-button").textContent = TEXTS.hereButton;
$("here-note").textContent = TEXTS.hereNote;
$("groups-question").textContent = TEXTS.groupsQuestion;
$("just-being").textContent = TEXTS.justBeing;
$("tasks-back").textContent = TEXTS.back;
$("done-button").textContent = TEXTS.doneButton;
$("not-yet-button").textContent = TEXTS.notYetButton;
$("change-task").textContent = TEXTS.changeTask;
$("remind-button").textContent = TEXTS.remindButton;
$("remind-question").textContent = TEXTS.remindQuestion;
$("remind-back").textContent = TEXTS.back;
$("remind-at-label").textContent = TEXTS.remindAtLabel;
$("remind-at-button").textContent = TEXTS.remindAtButton;
$("stuck-question").textContent = TEXTS.stuckQuestion;
$("stuck-back").textContent = TEXTS.back;

STUCK.forEach((item) => {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "choice";
    button.textContent = item.answer;
    button.addEventListener("click", () => {
        showReply(item.reply ?? nextKindWord(), item.next);
    });
    $("stuck-answers").append(button);
});
$("successes-link").textContent = TEXTS.successesLink;
$("feedback-link").textContent = TEXTS.feedbackLink;
$("suggest-button").textContent = TEXTS.suggest;
$("suggest-note").textContent = TEXTS.suggestNote;
$("not-therapy").textContent = TEXTS.notTherapy;
$("cheer-question").textContent = TEXTS.cheerQuestion;
$("cheer-later").textContent = TEXTS.cheerLater;
TEXTS.cheers.forEach((word, kind) => {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "choice";
    button.textContent = word;
    button.addEventListener("click", () => sendCheer(kind));
    $("cheer-options").append(button);
});
$("custom-label").textContent = TEXTS.customLabel;
$("custom-task").placeholder = TEXTS.customPlaceholder;
$("custom-start").textContent = TEXTS.customStart;
$("done-note").textContent = TEXTS.doneNote;
$("again-button").textContent = TEXTS.again;

function groupButton(group, onClick) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "choice group";
    const name = document.createElement("span");
    name.className = "choice-name";
    name.textContent = group.name;
    const hint = document.createElement("span");
    hint.className = "choice-hint";
    hint.textContent = group.hint;
    button.append(name, hint);
    button.addEventListener("click", onClick);
    return button;
}

GROUPS.forEach((group) => {
    $("groups").append(groupButton(group, () => {
        state.group = group;
        state.step = "tasks";
        render();
    }));
});

// The ladder group is added only when there is a ladder to show.
const ladderGroupButton = groupButton({ name: TEXTS.ladderGroup, hint: TEXTS.ladderHint }, () => {
    state.group = { name: TEXTS.ladderGroup, ladder: true };
    state.step = "tasks";
    render();
});

// --- Showing the state ---------------------------------------------------------------------------

function render() {
    // Leaving the reply, by any way: its voice stops with it.
    if (state.step !== "reply") {
        stopVoice();
    }
    const inside = state.step !== "start";

    // The building
    windows.forEach((w) => w.classList.remove("lit", "mine"));
    state.seats.forEach((seat) => windows[seat] && windows[seat].classList.add("lit"));
    if (state.mySeat >= 0) {
        windows[state.mySeat].classList.add("mine");
    }
    building.classList.toggle("compact", inside);

    // The lines at the top
    $("greeting").textContent = inside ? TEXTS.greetingAfter : TEXTS.greetingBefore;
    if (inside) {
        const others = Math.max(state.here - 1, 0);
        $("count").textContent = others === 0 ? TEXTS.firstWindow
            : others === 1 ? TEXTS.oneWithYou
            : TEXTS.manyWithYou(others);
    } else {
        $("count").textContent = state.here === 0 ? TEXTS.nobodyYet
            : state.here === 1 ? TEXTS.oneHere
            : TEXTS.manyHere(state.here);
    }

    // One panel at a time
    $("start-panel").hidden = state.step !== "start";
    $("groups-panel").hidden = state.step !== "groups";
    $("tasks-panel").hidden = state.step !== "tasks";
    $("doing-panel").hidden = state.step !== "doing";
    $("stuck-panel").hidden = state.step !== "stuck";
    $("remind-panel").hidden = state.step !== "remind";
    $("reply-panel").hidden = state.step !== "reply";
    $("done-panel").hidden = state.step !== "done";

    if (state.step === "groups") {
        if (state.ladder.length > 0) {
            $("groups").append(ladderGroupButton);
        } else {
            ladderGroupButton.remove();
        }
    }
    if (state.step === "tasks") {
        renderTasks();
    }
    if (state.step === "done") {
        $("done-note").textContent = state.ladderStep ? TEXTS.doneNoteLadder : TEXTS.doneNote;
    }
    if (state.step === "doing") {
        $("doing-line").textContent = TEXTS.doing(state.task);
    }
}

// --- "Not yet" -----------------------------------------------------------------------------------

function nextKindWord() {
    const word = KIND_WORDS[kindWordIndex % KIND_WORDS.length];
    kindWordIndex++;
    return word;
}

function showReply(text, next) {
    stopVoice();
    state.reply = { text, next };
    state.step = "reply";
    render();
    renderReply();
    $("reply-text").focus();
}

// The replies read aloud (tools/make-voice.mjs): which text has which file. Loaded once; without it, no "listen".
let voiceFiles = {};
fetch("/voice/index.json")
    .then((response) => (response.ok ? response.json() : {}))
    .then((files) => {
        voiceFiles = files;
        if (state.step === "reply") {
            renderReply();
        }
    })
    .catch(() => {
        // No voice: the replies are there to read, as before.
    });

// One voice at a time, and only when the person presses: never by itself (someone may be among other people).
const voice = new Audio();
voice.addEventListener("ended", () => {
    $("reply-listen").textContent = TEXTS.listen;
});

function stopVoice() {
    voice.pause();
    $("reply-listen").textContent = TEXTS.listen;
}

$("reply-listen").addEventListener("click", () => {
    if (!voice.paused) {
        stopVoice();
        return;
    }
    const file = voiceFiles[state.reply?.text];
    if (!file) {
        return;
    }
    voice.src = `/voice/${file}`;
    voice.play().then(() => {
        $("reply-listen").textContent = TEXTS.stopListening;
    }).catch(() => {
        // Couldn't play (no connection and not kept yet): the words are on the screen.
    });
});

function renderReply() {
    $("reply-text").textContent = state.reply.text;
    stopVoice();
    $("reply-listen").hidden = !voiceFiles[state.reply.text];
    const actions = $("reply-actions");
    actions.replaceChildren();
    state.reply.next.forEach((kind, i) => {
        if (kind === "help") {
            const link = document.createElement("a");
            link.className = "here-button smaller link-button";
            link.href = "help.html";
            link.textContent = TEXTS.getHelp;
            actions.append(link);
            return;
        }
        const button = document.createElement("button");
        button.type = "button";
        // The first next step is the main one; the second is quieter.
        button.className = i === 0 ? "here-button smaller" : "secondary-button";
        button.textContent = { try: TEXTS.tryAgain, easier: TEXTS.easierTask, be: TEXTS.justBeHere, more: TEXTS.anotherWord }[kind];
        button.addEventListener("click", () => replyAction(kind));
        actions.append(button);
    });
}

function replyAction(kind) {
    stopVoice();
    if (kind === "try") {
        // Back to the same task. No clock and no pressure.
        state.step = "doing";
        render();
    } else if (kind === "more") {
        showReply(nextKindWord(), ["try", "more"]);
    } else {
        // "easier" and "be": the task is let go; the window stays lit.
        cancelReminder();
        state.step = "groups";
        state.ladderStep = null;
        render();
    }
}

function startTask(task, step, own = false) {
    state.task = task;
    state.ownTask = own; // written by the person: they may offer it to everyone, after it's done
    state.ladderStep = step;
    state.step = "doing";
    // The server only hears "start": the task itself never leaves the phone.
    send("start");
    render();
}

function showCustomForm() {
    $("custom-form").hidden = false;
    $("custom-task").value = "";
    $("custom-task").focus();
    $("custom-form").scrollIntoView({ block: "center" });
}

function renderTasks() {
    $("group-title").textContent = TEXTS.groupTitle(state.group.name);
    const list = $("tasks");
    list.replaceChildren();
    $("custom-form").hidden = true;
    if (state.group.custom) {
        showCustomForm();
        return;
    }
    // From the ladder: the person's own steps, bottom of the ladder first. Otherwise the group's tasks.
    const choices = state.group.ladder
        ? state.ladder.map((step) => ({ label: step.reached ? TEXTS.reachedMark(step.text) : step.text, task: step.text, step }))
        : state.group.tasks.map((task) => ({ label: task, task, step: null }));
    choices.forEach((choice) => {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "choice";
        button.textContent = choice.label;
        button.addEventListener("click", () => startTask(choice.task, choice.step));
        list.append(button);
    });
    // "Something else" in every group but the ladder (the ladder's steps are the person's own already).
    if (!state.group.ladder) {
        const other = document.createElement("button");
        other.type = "button";
        other.className = "choice";
        other.textContent = TEXTS.otherChoice;
        other.addEventListener("click", showCustomForm);
        list.append(other);
    }
}

// --- The ladder, for people who have one ----------------------------------------------------------

function loadToken() {
    try {
        return localStorage.getItem(TOKEN_KEY);
    } catch {
        return null;
    }
}

async function loadLadder() {
    const token = loadToken();
    if (!token) {
        state.ladder = [];
        return;
    }
    try {
        const response = await fetch("/api/ladder", { headers: { Authorization: `Bearer ${token}` } });
        state.ladder = response.ok ? await response.json() : [];
    } catch {
        state.ladder = [];
    }
    render();
}

async function markLadderStepReached(step) {
    const token = loadToken();
    if (!token || step.reached) {
        return;
    }
    try {
        const response = await fetch(`/api/ladder/${step.id}/reached`, {
            method: "POST",
            headers: { Authorization: `Bearer ${token}` },
        });
        if (response.ok) {
            step.reached = true;
        }
    } catch {
        // No connection: the step stays as it was; it can be marked on the ladder page later.
    }
}

// Someone finished something small: their window glows for a moment.
function glow(seat) {
    const w = windows[seat];
    if (!w) {
        return;
    }
    w.classList.add("glow");
    setTimeout(() => w.classList.remove("glow"), GLOW_MS);
}

// --- "Remind me later" ---------------------------------------------------------------------------
// The server keeps only the phone's push address and when to send. The task stays here, in localStorage,
// so that opening the reminder brings the person straight back to it.

function loadReminder() {
    try {
        return JSON.parse(localStorage.getItem(REMINDER_KEY));
    } catch {
        return null;
    }
}

function saveReminder(reminder) {
    try {
        if (reminder) {
            localStorage.setItem(REMINDER_KEY, JSON.stringify(reminder));
        } else {
            localStorage.removeItem(REMINDER_KEY);
        }
    } catch {
        // Not kept: the reminder still comes, it just opens on the building.
    }
}

function pushSupported() {
    return "serviceWorker" in navigator && "PushManager" in window && "Notification" in window;
}

// "HH:mm" in UTC (from the server) as the reader's own clock shows it today.
function localTime(utc) {
    const [hours, minutes] = utc.split(":").map(Number);
    const date = new Date();
    date.setUTCHours(hours, minutes, 0, 0);
    return date.toLocaleTimeString("he-IL", { hour: "2-digit", minute: "2-digit", hour12: false });
}

async function openRemind() {
    state.step = "remind";
    render();
    $("remind-question").focus();
    const choices = $("remind-choices");
    choices.replaceChildren();
    $("remind-note").textContent = TEXTS.remindNote;
    if (!pushSupported()) {
        $("remind-note").textContent = TEXTS.remindNoSupport;
        return;
    }
    if (Notification.permission === "denied") {
        $("remind-note").textContent = TEXTS.remindBlocked;
        return;
    }
    let options;
    try {
        const response = await fetch("/api/reminders/options");
        options = await response.json();
    } catch {
        $("remind-note").textContent = TEXTS.remindFailed;
        return;
    }
    if (options.minutes.length === 0 && !options.earliest) {
        $("remind-note").textContent = TEXTS.remindHours(localTime(options.fromUtc), localTime(options.untilUtc));
        return;
    }
    const addChoice = (label, when) => {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "choice";
        button.textContent = label;
        button.addEventListener("click", () => askForReminder(when, options.publicKey));
        choices.append(button);
    };
    options.minutes.forEach((minutes) => addChoice(TEXTS.remindChoice[minutes], { minutes }));
    // "Today at...": any time the person picks, between the first and last the server can keep (second review).
    const atForm = $("remind-at");
    atForm.hidden = !options.earliest;
    if (options.earliest) {
        const from = clockTime(options.earliest);
        const until = clockTime(options.latest);
        const input = $("remind-at-time");
        input.min = from;
        input.max = until;
        input.value = from;
        $("remind-at-range").textContent = TEXTS.remindAtRange(from, until);
        atForm.onsubmit = (event) => {
            event.preventDefault();
            const at = todayAt(input.value);
            if (!at || at < options.earliest || at > options.latest) {
                $("remind-at-range").textContent = TEXTS.remindAtRange(from, until);
                input.focus();
                return;
            }
            askForReminder({ at }, options.publicKey);
        };
    }
}

// "HH:mm" on the reader's clock, today, as an ISO instant ("2026-11-29T16:05:00.000Z"); null if it isn't a time.
function todayAt(time) {
    const match = /^(\d{2}):(\d{2})$/.exec(time || "");
    if (!match) {
        return null;
    }
    const date = new Date();
    date.setHours(Number(match[1]), Number(match[2]), 0, 0);
    return date.toISOString().replace(".000Z", "Z");
}

// An instant from the server ("2026-11-29T16:00:00Z") as the reader's own clock shows it.
function clockTime(instant) {
    return new Date(instant).toLocaleTimeString("he-IL", { hour: "2-digit", minute: "2-digit", hour12: false });
}

function base64urlToBytes(text) {
    const base64 = text.replace(/-/g, "+").replace(/_/g, "/") + "===".slice((text.length + 3) % 4);
    return Uint8Array.from(atob(base64), (c) => c.charCodeAt(0));
}

// when: { minutes } from now, or { at } a time today the person picked.
async function askForReminder(when, publicKey) {
    try {
        // The phone asks the person here, only because they pressed a button for it.
        const permission = await Notification.requestPermission();
        if (permission !== "granted") {
            $("remind-note").textContent = TEXTS.remindBlocked;
            return;
        }
        const registration = await navigator.serviceWorker.ready;
        const subscription = await registration.pushManager.subscribe({
            userVisibleOnly: true,
            applicationServerKey: base64urlToBytes(publicKey),
        });
        const keys = subscription.toJSON().keys;
        const response = await fetch("/api/reminders", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ endpoint: subscription.endpoint, p256dh: keys.p256dh, auth: keys.auth, ...when }),
        });
        if (!response.ok) {
            throw new Error(`status ${response.status}`);
        }
        const dueAt = when.at ? Date.parse(when.at) : Date.now() + when.minutes * 60_000;
        saveReminder({ endpoint: subscription.endpoint, task: state.task, step: state.ladderStep, dueAt });
        $("remind-status").textContent = when.at ? TEXTS.remindSetAt(clockTime(when.at)) : TEXTS.remindSet[when.minutes];
        $("remind-status").hidden = false;
        state.step = "doing";
        render();
    } catch {
        $("remind-note").textContent = TEXTS.remindFailed;
    }
}

// Done, or the task changed: the reminder isn't needed any more.
function cancelReminder() {
    const reminder = loadReminder();
    saveReminder(null);
    $("remind-status").hidden = true;
    if (reminder && reminder.endpoint) {
        fetch("/api/reminders/cancel", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ endpoint: reminder.endpoint }),
        }).catch(() => {
            // No connection: the reminder may still come; opening it just shows the building.
        });
    }
}

// Opened from the reminder: back to the task it was about. Late or unknown: just the building.
function resumeFromReminder() {
    const fromReminder = new URLSearchParams(location.search).has("reminder");
    if (fromReminder) {
        history.replaceState(null, "", "/");
    }
    const reminder = loadReminder();
    if (!reminder || Date.now() > reminder.dueAt + 60 * 60_000) {
        saveReminder(null);
        return false;
    }
    if (!fromReminder) {
        return false;
    }
    saveReminder(null);
    state.task = reminder.task;
    state.ladderStep = reminder.step;
    state.step = "doing";
    remember(HERE_KEY);
    loadLadder();
    return true;
}

// --- Kind words ----------------------------------------------------------------------------------

// Someone else's window just glowed: offer to send them a kind word.
// Not before "I'm here", and not while the reader is in the middle of "not yet": that's their moment.
function offerCheer(seat) {
    if (seat === state.mySeat || ["start", "stuck", "reply"].includes(state.step)) {
        return;
    }
    cheerSeat = seat;
    $("cheer-question").textContent = TEXTS.cheerQuestion;
    $("cheer-options").hidden = false;
    $("cheer-later").hidden = false;
    $("cheer-card").hidden = false;
    clearTimeout(cheerOfferTimer);
    cheerOfferTimer = setTimeout(hideCheerOffer, CHEER_OFFER_MS);
}

function sendCheer(kind) {
    if (cheerSeat < 0) {
        return;
    }
    send(`cheer ${cheerSeat} ${kind}`);
    cheerSeat = -1;
    $("cheer-question").textContent = TEXTS.cheerSent;
    $("cheer-options").hidden = true;
    $("cheer-later").hidden = true;
    clearTimeout(cheerOfferTimer);
    cheerOfferTimer = setTimeout(hideCheerOffer, CHEER_SENT_MS);
}

function hideCheerOffer() {
    cheerSeat = -1;
    $("cheer-card").hidden = true;
}

// A kind word for the reader. Shown for a few seconds; nobody is told about words they didn't get.
function showCheerReceived(kind) {
    const word = TEXTS.cheers[kind];
    if (!word) {
        return;
    }
    $("cheer-received").textContent = TEXTS.cheerReceived(word);
    $("cheer-received").hidden = false;
    clearTimeout(cheerReceivedTimer);
    cheerReceivedTimer = setTimeout(() => { $("cheer-received").hidden = true; }, CHEER_RECEIVED_MS);
}

// --- Talking to the server -----------------------------------------------------------------------

function send(word) {
    if (socket && socket.readyState === WebSocket.OPEN) {
        socket.send(word);
    }
}

function connect() {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
    const protocol = location.protocol === "https:" ? "wss" : "ws";
    socket = new WebSocket(`${protocol}://${location.host}/ws/presence`);

    socket.onopen = () => {
        // A small "still here" every 25 seconds. Without it the server lets the page go after 90 seconds
        // of silence, so a phone that slept without saying goodbye doesn't leave its window lit.
        clearInterval(pingTimer);
        pingTimer = setInterval(() => send("ping"), PING_MS);
        // After a dropped connection, the reader is still here (and maybe still doing something).
        if (state.step !== "start") {
            send("here");
        }
        if (["doing", "stuck", "reply", "remind"].includes(state.step)) {
            send("start");
        }
    };

    socket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        if (message.type === "presence") {
            state.here = message.here;
            state.busy = message.busy;
            state.seats = message.seats;
            render();
        } else if (message.type === "you") {
            state.mySeat = message.seat;
            render();
        } else if (message.type === "done") {
            glow(message.seat);
            offerCheer(message.seat);
        } else if (message.type === "cheer") {
            showCheerReceived(message.kind);
        } else if (message.type === "tooMany") {
            state.step = "start";
            render();
            $("count").textContent = TEXTS.tooMany;
        }
    };

    // The phone slept or the network changed: try again quietly.
    // The window may change after reconnecting; the server gives a new one.
    socket.onclose = () => {
        clearInterval(pingTimer);
        if (leaving) {
            return;
        }
        state.mySeat = -1;
        $("count").textContent = TEXTS.reconnecting;
        if (!reconnectTimer) {
            reconnectTimer = setTimeout(connect, RECONNECT_MS);
        }
    };
}

// Going to the ladder or the help page: say goodbye properly, so the server turns this window off at once.
// Without it the old connection could stay a little while, and the reader would see a second window
// that is really their own.
window.addEventListener("pagehide", () => {
    leaving = true;
    clearInterval(pingTimer);
    if (socket) {
        socket.close();
    }
});

// Back with the browser's "back" button, from a page the browser kept: connect again.
window.addEventListener("pageshow", (event) => {
    if (event.persisted) {
        leaving = false;
        connect();
    }
});

// Back to the app after the phone slept: reconnect right away instead of waiting.
document.addEventListener("visibilitychange", () => {
    const closed = !socket || socket.readyState === WebSocket.CLOSED || socket.readyState === WebSocket.CLOSING;
    if (document.visibilityState === "visible" && closed) {
        connect();
    }
});

// --- Buttons -------------------------------------------------------------------------------------

$("here-button").addEventListener("click", () => {
    state.step = "groups";
    send("here");
    remember(HERE_KEY);
    render();
    loadLadder();
});

$("custom-form").addEventListener("submit", (event) => {
    event.preventDefault();
    const task = $("custom-task").value.trim();
    if (task) {
        startTask(task, null, true);
    } else {
        $("custom-task").focus();
    }
});

$("tasks-back").addEventListener("click", () => {
    state.step = "groups";
    render();
});

$("remind-button").addEventListener("click", openRemind);

$("remind-back").addEventListener("click", () => {
    state.step = "doing";
    render();
});

$("done-button").addEventListener("click", () => {
    cancelReminder();
    $("done-title").textContent = TEXTS.doneTitles[doneTitleIndex % TEXTS.doneTitles.length];
    doneTitleIndex++;
    state.step = "done";
    send("done");
    // Counted on the phone only, for "my successes" (second review).
    Successes.record(state.group && !state.group.ladder ? state.group.name : "", state.task);
    // A task of their own: offer to send it to everyone. Nothing is sent unless they press.
    $("suggest").hidden = !state.ownTask;
    $("suggest-button").disabled = false;
    $("suggest-status").textContent = "";
    if (state.ladderStep) {
        markLadderStepReached(state.ladderStep);
    }
    render();
});

$("cheer-later").addEventListener("click", hideCheerOffer);

$("suggest-button").addEventListener("click", async () => {
    $("suggest-button").disabled = true;
    try {
        const response = await fetch("/api/suggestions", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ text: state.task }),
        });
        if (!response.ok) {
            throw new Error(`status ${response.status}`);
        }
        $("suggest-status").textContent = TEXTS.suggestSent;
    } catch {
        $("suggest-status").textContent = TEXTS.suggestFailed;
        $("suggest-button").disabled = false;
    }
});

$("not-yet-button").addEventListener("click", () => {
    hideCheerOffer();
    state.step = "stuck";
    render();
    $("stuck-question").focus();
});

$("stuck-back").addEventListener("click", () => {
    state.step = "doing";
    render();
});

$("change-task").addEventListener("click", () => {
    cancelReminder();
    state.step = "groups";
    state.ladderStep = null;
    render();
});

$("again-button").addEventListener("click", () => {
    state.step = "groups";
    state.ladderStep = null;
    render();
});

// --- Starting ------------------------------------------------------------------------------------

// Small notes kept on the phone. Private windows or blocked storage just mean they're forgotten.
function remember(key, storage = sessionStorage) {
    try {
        storage.setItem(key, "1");
    } catch {
        // Not kept: nothing breaks, the question is only asked again.
    }
}

function remembered(key, storage = sessionStorage) {
    try {
        return storage.getItem(key) === "1";
    } catch {
        return false;
    }
}

function startApp() {
    $("intro").hidden = true;
    $("app").hidden = false;
    // Back from the ladder or the help page: still here, straight to the choices.
    if (resumeFromReminder()) {
        // Straight back to the task the reminder was about.
    } else if (remembered(HERE_KEY)) {
        state.step = "groups";
        loadLadder();
    }
    $("greeting").textContent = TEXTS.greetingBefore;
    $("count").textContent = TEXTS.connecting;
    render();
    connect();
}

$("intro-title").textContent = TEXTS.introTitle;
TEXTS.introText.forEach((line) => {
    const p = document.createElement("p");
    p.textContent = line;
    $("intro-text").append(p);
});
$("intro-ok").textContent = TEXTS.introOk;
$("intro-ok").addEventListener("click", () => {
    remember(INTRO_KEY, localStorage);
    startApp();
});

if (remembered(INTRO_KEY, localStorage)) {
    startApp();
} else {
    $("intro").hidden = false;
}
