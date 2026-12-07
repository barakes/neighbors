// Voice samples, to choose the voice that reads the "not yet" replies aloud.
// Only the free voices: on ElevenLabs' free plan, the API can use only the "premade" voices
// (a voice from the library answers 402). This lists them, and reads one calm sentence with the calmer ones.
//
// Run (the key only in this PowerShell window, never in a file):
//   $env:ELEVENLABS_API_KEY = "..."
//   node tools/voice-samples.mjs
// Then listen to the files in voice-samples/ (not uploaded to GitHub).
// The key needs the permissions "Text to Speech" and "Voices: Read".

import { mkdir, writeFile } from "node:fs/promises";

const KEY = process.env.ELEVENLABS_API_KEY;
if (!KEY) {
    console.error('No key. In PowerShell: $env:ELEVENLABS_API_KEY = "..."');
    process.exit(1);
}

// One of the replies, as it will be heard: quiet, slow, warm.
const SENTENCE = "יש ימים כאלה, וזה בסדר. אפשר לנוח רגע ולאגור כוח.";
// The calmer premade voices, by name (their descriptions on ElevenLabs: soft, warm, mature, steady).
const CALM = ["Sarah", "Matilda", "Lily", "Alice", "Laura", "Brian", "George", "Daniel", "Bill"];
const OUT = "voice-samples";

const response = await fetch("https://api.elevenlabs.io/v1/voices", { headers: { "xi-api-key": KEY } });
if (!response.ok) {
    console.error(`Listing the voices failed: ${response.status} ${await response.text()}`);
    process.exit(1);
}
const { voices } = await response.json();
const free = voices.filter((v) => v.category === "premade");
console.log(`Free voices on this account: ${free.length}`);
for (const v of free) {
    console.log(`  ${v.name.padEnd(10)} ${v.voice_id}  ${v.labels?.gender ?? ""} ${v.labels?.description ?? v.labels?.descriptive ?? ""}`);
}

const chosen = free.filter((v) => CALM.some((name) => v.name.startsWith(name)));
console.log(`\nMaking a sample with ${chosen.length} of them (about ${chosen.length * SENTENCE.length} characters)...`);
await mkdir(OUT, { recursive: true });
for (const v of chosen) {
    const tts = await fetch(`https://api.elevenlabs.io/v1/text-to-speech/${v.voice_id}?output_format=mp3_44100_128`, {
        method: "POST",
        headers: { "xi-api-key": KEY, "Content-Type": "application/json", Accept: "audio/mpeg" },
        body: JSON.stringify({
            text: SENTENCE,
            model_id: "eleven_v3",
            // Steadier and calmer than the default: these are words for a hard moment.
            voice_settings: { stability: 0.7, similarity_boost: 0.75, style: 0 },
        }),
    });
    if (!tts.ok) {
        console.log(`  ✗ ${v.name}: ${tts.status} ${(await tts.text()).slice(0, 120)}`);
        continue;
    }
    const file = `${OUT}/${v.labels?.gender === "male" ? "m" : "f"}-${v.name.split(" ")[0].toLowerCase()}.mp3`;
    await writeFile(file, Buffer.from(await tts.arrayBuffer()));
    console.log(`  ✓ ${file}`);
}
console.log(`\nDone. Listen in the ${OUT} folder, and tell me which name sounds right.`);
