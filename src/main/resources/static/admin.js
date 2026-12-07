// The developer's page: read the suggestions and feedback, and delete what was handled.

const $ = (id) => document.getElementById(id);
const KEY = "neighbors.admin";
const RATINGS = ["", "בכלל לא", "קצת", "בינוני", "די הרבה", "מאוד"];

function token() {
    try {
        return sessionStorage.getItem(KEY) || "";
    } catch {
        return "";
    }
}

async function call(method, path) {
    const response = await fetch(path, { method, headers: { Authorization: `Bearer ${token()}` } });
    if (response.status === 401) {
        throw new Error("הסיסמה לא נכונה.");
    }
    if (response.status === 429) {
        throw new Error("יותר מדי ניסיונות. אפשר לנסות שוב בעוד רבע שעה.");
    }
    if (response.status === 404) {
        throw new Error("אין עמוד מנהל: ADMIN_TOKEN לא מוגדר בשרת.");
    }
    if (!response.ok) {
        throw new Error(`שגיאה ${response.status}`);
    }
    return response.status === 204 ? null : response.json();
}

const when = (at) => new Date(at).toLocaleString("he-IL", { dateStyle: "short", timeStyle: "short" });

function item(text, meta, onDelete) {
    const li = document.createElement("li");
    const p = document.createElement("p");
    p.className = "text";
    p.textContent = text; // what people wrote: always text, never markup
    const small = document.createElement("p");
    small.className = "note";
    small.textContent = meta;
    const del = document.createElement("button");
    del.type = "button";
    del.className = "back-button";
    del.textContent = "טופל: למחוק";
    del.addEventListener("click", async () => {
        del.disabled = true;
        try {
            await onDelete();
            li.remove();
        } catch (e) {
            small.textContent = e.message;
            del.disabled = false;
        }
    });
    li.append(p, small, del);
    return li;
}

async function load() {
    const inbox = await call("GET", "/api/admin/inbox");
    $("login").hidden = true;
    $("inbox").hidden = false;
    $("suggestions").replaceChildren(
        ...inbox.suggestions.map((s) => item(s.text, when(s.at), () => call("DELETE", `/api/admin/suggestions/${s.id}`))),
    );
    const rated = inbox.feedback.filter((f) => f.rating);
    $("average").textContent = rated.length
        ? `ממוצע: ${(rated.reduce((sum, f) => sum + f.rating, 0) / rated.length).toFixed(1)} מתוך 5 (${rated.length} דירוגים)`
        : "עוד אין דירוגים.";
    $("feedback").replaceChildren(
        ...inbox.feedback.map((f) =>
            item(f.missing || "(בלי מילים)", `${f.rating ? `${f.rating}: ${RATINGS[f.rating]} · ` : ""}${when(f.at)}`,
                () => call("DELETE", `/api/admin/feedback/${f.id}`))),
    );
}

$("login").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        sessionStorage.setItem(KEY, $("token").value.trim());
    } catch {
        // Not kept: asked again next time.
    }
    $("token").value = "";
    try {
        await load();
    } catch (e) {
        $("login-status").textContent = e.message;
    }
});

if (token()) {
    load().catch((e) => {
        $("login-status").textContent = e.message;
    });
}
