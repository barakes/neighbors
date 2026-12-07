// The feedback page: a rating of 1-5 and a few words, both optional (but not both empty).

const TEXTS = {
    back: "חזרה לבניין",
    title: "מה דעתך על \"שכנים\"?",
    ratingQuestion: "כמה \"שכנים\" עוזרת לך?",
    ratings: ["בכלל לא", "קצת", "בינוני", "די הרבה", "מאוד"],
    missingLabel: "מה חסר לך כאן? (לא חובה)",
    notReadNow: "ההודעות נקראות רק מדי פעם, ולא על ידי איש מקצוע. אם קשה לך עכשיו, יש מי שעונה מיד:",
    helpInline: "קווי עזרה שזמינים עכשיו",
    private: "נשלח בלי שם ובלי שום פרט מזהה. כדאי לא לכתוב כאן פרטים אישיים.",
    send: "לשלוח",
    empty: "אפשר לבחור כמה זה עוזר, או לכתוב כמה מילים.",
    sent: "תודה! קראנו כל מילה, ונשתמש בזה כדי לשפר את \"שכנים\".",
    tooMany: "שלחת כבר כמה הודעות לאחרונה. אפשר לשלוח עוד בהמשך.",
    failed: "לא הצלחנו לשלוח עכשיו. אפשר לנסות שוב בעוד רגע.",
};

const $ = (id) => document.getElementById(id);

$("back-link").textContent = TEXTS.back;
$("title").textContent = TEXTS.title;
$("rating-question").textContent = TEXTS.ratingQuestion;
$("missing-label").textContent = TEXTS.missingLabel;
$("not-read-now").textContent = TEXTS.notReadNow;
$("help-inline").textContent = TEXTS.helpInline;
$("private").textContent = TEXTS.private;
$("send").textContent = TEXTS.send;

let rating = null;
const choices = TEXTS.ratings.map((label, i) => {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "choice";
    button.setAttribute("aria-pressed", "false");
    button.textContent = label;
    // Pressing the chosen one again takes the rating back.
    button.addEventListener("click", () => {
        rating = rating === i + 1 ? null : i + 1;
        choices.forEach((b, k) => b.setAttribute("aria-pressed", String(rating === k + 1)));
    });
    $("rating-choices").append(button);
    return button;
});

$("form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const missing = $("missing").value.trim();
    if (rating === null && !missing) {
        $("status").textContent = TEXTS.empty;
        return;
    }
    $("send").disabled = true;
    try {
        const response = await fetch("/api/feedback", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ rating, missing: missing || null }),
        });
        if (response.status === 429) {
            $("status").textContent = TEXTS.tooMany;
            return;
        }
        if (!response.ok) {
            throw new Error(`status ${response.status}`);
        }
        $("status").textContent = TEXTS.sent;
        $("missing").value = "";
        rating = null;
        choices.forEach((b) => b.setAttribute("aria-pressed", "false"));
    } catch {
        $("status").textContent = TEXTS.failed;
    } finally {
        $("send").disabled = false;
    }
});
