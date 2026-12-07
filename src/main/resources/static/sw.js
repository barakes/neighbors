// The service worker: keeps a copy of the app on the phone.
// Most important: the help page opens even with no internet at all.
//
// Change VERSION whenever any of the files below change, so phones replace their old copy.
const VERSION = "small-steps-v18";

const FILES = [
    "/",
    "/index.html",
    "/style.css",
    "/app.js",
    "/help.html",
    "/help.css",
    "/ladder.html",
    "/ladder.css",
    "/ladder.js",
    "/successes.html",
    "/successes.css",
    "/successes.js",
    "/successes-data.js",
    "/feedback.html",
    "/feedback.css",
    "/feedback.js",
    "/sw-register.js",
    "/manifest.json",
    "/icons/icon-192.png",
    "/icons/icon-512.png",
    "/icons/icon-180.png",
];

// First visit: save every file, and the replies' voice (its list is in voice/index.json), so it plays offline too.
self.addEventListener("install", (event) => {
    event.waitUntil(caches.open(VERSION).then(async (cache) => {
        await cache.addAll(FILES);
        try {
            const response = await fetch("/voice/index.json", { cache: "no-cache" });
            const files = Object.values(await response.json()).map((file) => `/voice/${file}`);
            await cache.addAll(["/voice/index.json", ...files]);
        } catch {
            // No voice yet: the app works without it, and the next version will try again.
        }
    }));
    self.skipWaiting();
});

// A new version took over: delete the copies the old one saved.
self.addEventListener("activate", (event) => {
    event.waitUntil(
        caches.keys().then((names) =>
            Promise.all(names.filter((name) => name !== VERSION).map((name) => caches.delete(name)))
        )
    );
    self.clients.claim();
});

// --- "Remind me later" ---
// The words of the reminder live here. On a locked screen anyone may see them, so they never say what
// the task is, or anything about why someone uses the app.
const REMINDER = {
    title: "שכנים",
    body: "כמו שסיכמנו, אנחנו מזכירים: המשימה שבחרת מחכה לך. ואם עכשיו לא מתאים, גם זה בסדר.",
};

self.addEventListener("push", (event) => {
    event.waitUntil(self.registration.showNotification(REMINDER.title, {
        body: REMINDER.body,
        icon: "/icons/icon-192.png",
        badge: "/icons/icon-192.png",
        lang: "he",
        dir: "rtl",
        tag: "task-reminder",
    }));
});

// Opening the reminder: back to the app, at the task it was about.
self.addEventListener("notificationclick", (event) => {
    event.notification.close();
    event.waitUntil(
        self.clients.matchAll({ type: "window", includeUncontrolled: true }).then((windows) => {
            const open = windows.find((client) => new URL(client.url).origin === location.origin);
            if (open) {
                return open.navigate("/?reminder=1").then((client) => (client || open).focus());
            }
            return self.clients.openWindow("/?reminder=1");
        })
    );
});

// Every request: try the internet first, so people always see the newest version.
// No internet (or the server is asleep and doesn't answer): use the saved copy.
self.addEventListener("fetch", (event) => {
    const request = event.request;
    const url = new URL(request.url);
    // Only the app's own pages and files. Never the API: someone's ladder must not be kept
    // in a copy that another person on the same phone could open.
    if (request.method !== "GET" || url.origin !== location.origin || url.pathname.startsWith("/api/")) {
        return;
    }
    event.respondWith(
        // "no-cache": always ask the server, never take the browser's own stored copy without asking.
        // Otherwise, after an update, the browser could hand over an old page together with a new script,
        // and the page would break until a hard refresh. (The URL, not the request: a page request
        // can't be copied with new options.)
        fetch(request.url, { cache: "no-cache", credentials: "same-origin" })
            .then((response) => {
                const copy = response.clone();
                caches.open(VERSION).then((cache) => cache.put(request, copy));
                return response;
            })
            .catch(() => caches.match(request, { ignoreSearch: true }))
    );
});
