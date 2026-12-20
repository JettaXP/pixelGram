# Banners worker

A Cloudflare Worker behind @pixelGramCI_bot. pixelGram sends the bot a JPEG with `/banner` in the caption, or `/remove`.
The worker checks the file and commits `Banners/<userId>.jpg` and `Banners/index.json` in one commit marked `[skip ci]`.
`/badge <custom emoji id or 0> <emoji> <text>` from a user listed in `BADGE_OWNERS` writes their custom badge to `Banners/badges.tsv`; `/badge` alone removes it.
The build workflow also ignores `Banners/**`, so banner commits never start a build.

## Android diagnostics

The Android debug menu sends a text document to @pixelGramCI_bot with a one-time receipt in its caption. The worker sends the document to the first user in `OWNERS`, or to the private chat set in `LOG_CHAT_ID`. The recipient must start the bot first. The bot confirms the receipt only after Telegram accepts the delivery. Reports stay in Telegram and are never committed to GitHub.

Deploy the updated `banners.js` to the existing `pixelgram-banners` worker with its current bindings and webhook. Run `node --test logs.test.mjs` from this directory to test with simulated Telegram requests.

## Setup

1. Create a fine-grained GitHub token with **Contents: Read and write** for this repository only.
2. Install Wrangler and deploy from this folder:
   ```
   npm install -g wrangler
   wrangler login
   wrangler deploy
   wrangler secret put BOT_TOKEN
   wrangler secret put GITHUB_TOKEN
   wrangler secret put WEBHOOK_SECRET
   ```
   `WEBHOOK_SECRET` is any random string you make up.
3. Point the bot at the worker:
   ```
   curl "https://api.telegram.org/bot<BOT_TOKEN>/setWebhook" \
     -d url=https://pixelgram-banners.<your-subdomain>.workers.dev \
     -d secret_token=<WEBHOOK_SECRET> \
     -d allowed_updates='["message"]'
   ```

To block someone, add their user ID to `BANNED` in `wrangler.toml` (comma separated) and deploy again.
Clients read banners from `raw.githubusercontent.com`, so the repository has to be public.
