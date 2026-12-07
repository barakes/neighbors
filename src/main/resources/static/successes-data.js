// "My successes" (second review, instead of the ladder): every task marked "done", counted over the last week.
// Kept only on this phone: what someone did never leaves it, and needs no account.
// Shared by the home screen (which records) and the successes page (which shows).

const Successes = (() => {
    const KEY = "neighbors.successes";
    const KEEP_DAYS = 60;
    const KEEP_MOST = 3000;
    const DAY_MS = 24 * 60 * 60_000;

    function load() {
        try {
            const list = JSON.parse(localStorage.getItem(KEY) || "[]");
            return Array.isArray(list) ? list : [];
        } catch {
            return [];
        }
    }

    function save(list) {
        try {
            localStorage.setItem(KEY, JSON.stringify(list));
        } catch {
            // Not kept (private window, full storage): the success still happened, it just isn't counted.
        }
    }

    /** Remembers one "done": the task's words, its group, and when. */
    function record(group, task, now = Date.now()) {
        if (!task) {
            return;
        }
        const from = now - KEEP_DAYS * DAY_MS;
        const list = load().filter((s) => s.at >= from);
        list.push({ group: group || "", task, at: now });
        save(list.slice(-KEEP_MOST));
    }

    /** The start of a day on this phone's clock, `daysAgo` days back (0 is today). */
    function dayStart(daysAgo, now = Date.now()) {
        const d = new Date(now);
        d.setHours(0, 0, 0, 0);
        d.setDate(d.getDate() - daysAgo);
        return d.getTime();
    }

    /**
     * The last 7 days, task by task: how many times on each day (oldest first, today last), and the week's total.
     * Grouped as the tasks' groups are, in the order they first appear.
     */
    function week(list = load(), now = Date.now()) {
        const starts = Array.from({ length: 7 }, (_, i) => dayStart(6 - i, now));
        const end = dayStart(-1, now);
        const tasks = new Map();
        for (const s of list) {
            if (s.at < starts[0] || s.at >= end) {
                continue;
            }
            const key = `${s.group}\u0000${s.task}`;
            if (!tasks.has(key)) {
                tasks.set(key, { group: s.group, task: s.task, days: [0, 0, 0, 0, 0, 0, 0], total: 0 });
            }
            const t = tasks.get(key);
            let day = 6;
            while (day > 0 && s.at < starts[day]) {
                day--;
            }
            t.days[day]++;
            t.total++;
        }
        return [...tasks.values()];
    }

    /**
     * The professional's words for a week: every day at least once, twice, three times.
     * 0 when not every day had it: then nothing is said about it, only the count.
     */
    function level(days) {
        return Math.min(3, Math.min(...days));
    }

    return { record, week, level, dayStart };
})();
