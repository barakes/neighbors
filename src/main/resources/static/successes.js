// The successes page: each task done in the last week, how many times, and on which days.
// The words may still change after the professional's review: they're all here, in TEXTS.

const TEXTS = {
    back: "חזרה לבניין",
    title: "ההצלחות שלי",
    intro: "כמה פעמים עשית כל משימה בשבוע האחרון. כשמשימה חוזרת כל יום, היא נעשית חלק ממך.",
    empty: "עוד אין כאן משימות. כל משימה שמסמנים בה \"עשיתי\" תופיע כאן.",
    private: "ההצלחות נשמרות רק בטלפון הזה. אף אחד אחר לא רואה אותן.",
    times: (n) => (n === 1 ? "פעם אחת השבוע" : `${n} פעמים השבוע`),
    // Every day of the week at least once, twice, three times (second review). Said without "you", for anyone.
    levels: ["", "בדרך הנכונה", "מתחזקים מיום ליום", "זה הופך להיות הרגל"],
    dayNames: ["א׳", "ב׳", "ג׳", "ד׳", "ה׳", "ו׳", "ש׳"],
    dayLabel: (name, n) => (n === 0 ? `יום ${name}` : n === 1 ? `יום ${name}: פעם אחת` : `יום ${name}: ${n} פעמים`),
    otherGroup: "משימות שלי",
};

const $ = (id) => document.getElementById(id);

$("back-link").textContent = TEXTS.back;
$("title").textContent = TEXTS.title;
$("intro").textContent = TEXTS.intro;
$("private").textContent = TEXTS.private;

function render() {
    const week = Successes.week();
    const list = $("list");
    list.replaceChildren();
    if (week.length === 0) {
        const p = document.createElement("p");
        p.className = "empty";
        p.textContent = TEXTS.empty;
        list.append(p);
        return;
    }
    const groups = [...new Set(week.map((t) => t.group))];
    const now = Date.now();
    for (const group of groups) {
        const section = document.createElement("section");
        section.className = "success-group";
        const h2 = document.createElement("h2");
        h2.textContent = group || TEXTS.otherGroup;
        section.append(h2);
        // The tasks done most this week first.
        for (const t of week.filter((x) => x.group === group).sort((a, b) => b.total - a.total)) {
            const card = document.createElement("article");
            card.className = "success";
            const name = document.createElement("h3");
            name.textContent = t.task; // the person's own words: always text, never markup
            const count = document.createElement("p");
            count.className = "count";
            count.textContent = TEXTS.times(t.total);
            const days = document.createElement("ol");
            days.className = "days";
            t.days.forEach((n, i) => {
                const li = document.createElement("li");
                const dayName = TEXTS.dayNames[new Date(Successes.dayStart(6 - i, now)).getDay()];
                li.className = n === 0 ? "day" : "day done";
                li.setAttribute("aria-label", TEXTS.dayLabel(dayName, n));
                const mark = document.createElement("span");
                mark.className = "mark";
                mark.textContent = n > 1 ? String(n) : "";
                const label = document.createElement("span");
                label.className = "day-name";
                label.textContent = dayName;
                li.append(mark, label);
                days.append(li);
            });
            card.append(name, count, days);
            const level = Successes.level(t.days);
            if (level > 0) {
                const praise = document.createElement("p");
                praise.className = `level level-${level}`;
                praise.textContent = TEXTS.levels[level];
                card.append(praise);
            }
            section.append(card);
        }
        list.append(section);
    }
}

render();
