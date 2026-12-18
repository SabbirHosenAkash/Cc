# Prilina Trust Verification Portal

Responsive consent-based identity-verification prototype with a secure Telegram delivery backend.

## Project structure
- `index.html` — responsive portal UI, one-time selfie capture, browser-visible device context, optional location, review + explicit consent.
- `api/telegram.js` — Vercel serverless endpoint. Reads Telegram credentials only from server-side environment variables.
- `.env.example` — names of required secrets (no real credentials).
- `vercel.json` — Vercel deployment configuration.
- `.github/workflows/pages.yml` — GitHub Pages static preview deployment.

## Data handling
Nothing is sent on page entry or permission grant. A visitor must capture a single selfie, optionally choose location, review the listed fields, tick the consent checkbox, and press Confirm and submit. The backend then sends the reviewed device context, optional location and the one-time selfie to the configured Telegram chat. No background capture, recurring snapshots, silent tracking, battery harvesting, or browser-side token is used. IP addresses are visible to the server infrastructure and are not added to the Telegram message by this function.

## Configure Telegram securely (Vercel)
1. Open https://vercel.com/ and import `SabbirHosenAkash/Cc` from GitHub.
2. In the Vercel project, open **Settings → Environment Variables**.
3. Add:
   - `TELEGRAM_BOT_TOKEN` = your current bot token
   - `TELEGRAM_CHAT_ID` = the destination chat ID
4. Save the variables and redeploy the project.
5. In Telegram, open your bot and press **Start**. Obtain the destination chat ID using a trusted Telegram bot-management method; do not put it in public source code.
6. Test with your own information first. Revoke/rotate the token after testing if it was shared or exposed.

**Important:** Never add a bot token to `index.html`, JavaScript, GitHub Actions files, or a public repository. If a token has been pasted into a chat or public code, rotate it and use a fresh token in Vercel Environment Variables.

## Hosting
- GitHub Pages: static preview only. The UI loads, but `/api/telegram` is not provided by GitHub Pages, so Telegram delivery is not active there.
- Vercel: serves the same site and the `/api/telegram` function from one origin; required for live Telegram submission.

## Production checklist
This is not a certified identity-verification service. Before collecting real visitors' identity data, publish a privacy notice naming the controller and purpose, lawful basis/consent, retention period, deletion/contact route, security controls, and intended Telegram recipient. Restrict access to the Telegram chat and delete test submissions. Consider a dedicated encrypted identity-verification provider instead of using a personal Telegram chat for sensitive identity records.
