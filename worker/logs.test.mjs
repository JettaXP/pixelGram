import assert from "node:assert/strict";
import test from "node:test";
import worker from "./banners.js";

const receipt = "a".repeat(32);
const env = { BOT_TOKEN: "test", WEBHOOK_SECRET: "test", OWNERS: "100" };

async function submit(t, id, options = {}) {
  const calls = [];
  t.mock.method(globalThis, "fetch", async (url, init) => {
    const method = url.split("/").at(-1);
    calls.push({ method, ...JSON.parse(init.body) });
    return Response.json({ ok: method !== "sendDocument" || !options.fail });
  });
  const message = {
    from: { id },
    chat: { id, type: "private" },
    caption: (options.command || "/logs") + " " + receipt,
    document: { file_id: "file", file_name: "pixelgram-" + receipt + ".txt", file_size: options.size || 256 },
  };
  const request = new Request("https://example.test", {
    method: "POST",
    headers: { "X-Telegram-Bot-Api-Secret-Token": options.secret || "test" },
    body: JSON.stringify({ message }),
  });
  const response = await worker.fetch(request, env);
  return { calls, status: response.status };
}

test("forwards a document to the owner before acknowledging the sender", async t => {
  const { calls } = await submit(t, 11);
  assert.equal(calls.length, 2);
  assert.equal(calls[0].method, "sendDocument");
  assert.equal(calls[0].chat_id, "100");
  assert.equal(calls[0].document, "file");
  assert.equal(calls[0].protect_content, true);
  assert.equal(calls[1].chat_id, 11);
  assert.equal(calls[1].text, "/logs_ok " + receipt);
});

test("reports a rejected delivery for crash reports", async t => {
  const { calls } = await submit(t, 12, { command: "/crash", fail: true });
  assert.match(calls[0].caption, /Crash/);
  assert.equal(calls[1].text, "/logs_failed " + receipt);
});

test("refuses oversized reports", async t => {
  const { calls } = await submit(t, 13, { size: 262145 });
  assert.equal(calls.length, 1);
  assert.equal(calls[0].text, "/logs_failed " + receipt);
});

test("requires the existing webhook secret", async t => {
  const { status, calls } = await submit(t, 14, { secret: "wrong" });
  assert.equal(status, 403);
  assert.equal(calls.length, 0);
});
