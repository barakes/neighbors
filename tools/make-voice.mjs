// The voice of the "not yet" replies: every reply and every kind word, read aloud once, by Lily
// (chosen from the free voices with voice-samples.mjs), and kept with the site's files.
// The texts are read from app.js (STUCK and KIND_WORDS), so a reply whose wording changes simply has no voice
// until this runs again; the page shows "listen" only for texts that have one (voice/index.json).
//
// Run (the key only in this PowerShell window, never in a file):
//   $env:ELEVENLABS_API_KEY = "..."
//   node tools/make-voice.mjs          only what's missing
//   node tools/make-voice.mjs --dry    only list what would be made
//   node tools/make-voice.mjs --force  everything again (after changing the voice or its settings)

import { createHash } from "node:crypto";
import { existsSync } from "node:fs";
import { mkdir, readdir, readFile, unlink, writeFile } from "node:fs/promises";

const VOICE_NAME = "Lily";
const MODEL = "eleven_v3";
// Steady and calm: these are words for a hard moment.
const SETTINGS = { stability: 0.7, similarity_boost: 0.75, style: 0 };
const APP = "src/main/resources/static/app.js";
const OUT = "src/main/resources/static/voice";

const dry = process.argv.includes("--dry");
const force = process.argv.includes("--force");

// The two lists, taken out of app.js as written (array literals of plain strings and objects).
const app = await readFile(APP, "utf8");
const literal = (name) => {
    const match = new RegExp(`const ${name} = (\\[[\\s\\S]*?\\n\\]);`).exec(app);
    if (!match) {
        throw new Error(`${name} wasn't found in app.js`);
    }
    return Function(`"use strict"; return (${match[1]});`)();
};
const texts = [
    ...literal("STUCK").map((s) => s.reply).filter(Boolean),
    ...literal("KIND_WORDS"),
];

// A file per text, named by the text itself: new wording, new file.
const fileOf = (text) => `v-${createHash("sha1").update(text).digest("hex").slice(0, 12)}.mp3`;
const todo = texts.filter((t) => force || !existsSync(`${OUT}/${fileOf(t)}`));
console.log(`${texts.length} texts, ${todo.length} to record (${todo.reduce((n, t) => n + t.length, 0)} characters).`);
for (const t of todo) {
    console.log(`  ${fileOf(t)}  ${t}`);
}
if (dry) {
    process.exit(0);
}

await mkdir(OUT, { recursive: true });
if (todo.length > 0) {
    const KEY = process.env.ELEVENLABS_API_KEY;
    if (!KEY) {
        console.error('No key. In PowerShell: $env:ELEVENLABS_API_KEY = "..."');
        process.exit(1);
    }
    const list = await fetch("https://api.elevenlabs.io/v1/voices", { headers: { "xi-api-key": KEY } });
    const voice = (await list.json()).voices?.find((v) => v.category === "premade" && v.name.startsWith(VOICE_NAME));
    if (!voice) {
        console.error(`The voice ${VOICE_NAME} wasn't found among the free voices.`);
        process.exit(1);
    }
    for (const t of todo) {
        const response = await fetch(`https://api.elevenlabs.io/v1/text-to-speech/${voice.voice_id}?output_format=mp3_44100_128`, {
            method: "POST",
            headers: { "xi-api-key": KEY, "Content-Type": "application/json", Accept: "audio/mpeg" },
            body: JSON.stringify({ text: t, model_id: MODEL, voice_settings: SETTINGS }),
        });
        if (!response.ok) {
            console.error(`  ✗ ${t}\n    ${response.status} ${(await response.text()).slice(0, 160)}`);
            process.exit(1);
        }
        await writeFile(`${OUT}/${fileOf(t)}`, Buffer.from(await response.arrayBuffer()));
        console.log(`  ✓ ${fileOf(t)}`);
    }
}

// Recordings of texts that are no longer in app.js (their wording changed): gone, so nothing old is ever heard.
const keep = new Set(texts.map(fileOf));
for (const name of await readdir(OUT)) {
    if (/^v-[0-9a-f]{12}\.mp3$/.test(name) && !keep.has(name)) {
        await unlink(`${OUT}/${name}`);
        console.log(`  - ${name} (its text changed)`);
    }
}

// The page's list: which text has which file. Only texts whose file is here.
const index = Object.fromEntries(texts.filter((t) => existsSync(`${OUT}/${fileOf(t)}`)).map((t) => [t, fileOf(t)]));
await writeFile(`${OUT}/index.json`, JSON.stringify(index, null, 2) + "\n");
console.log(`voice/index.json: ${Object.keys(index).length} texts with a voice.`);
