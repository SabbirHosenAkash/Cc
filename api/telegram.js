// Vercel serverless function. Secrets are configured in Vercel Project Settings > Environment Variables.
const MAX_BODY = 7 * 1024 * 1024;
module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const token = process.env.TELEGRAM_BOT_TOKEN;
  const chatId = process.env.TELEGRAM_CHAT_ID;
  if (!token || !chatId) return res.status(503).json({ error: "Telegram backend is not configured yet. Add TELEGRAM_BOT_TOKEN and TELEGRAM_CHAT_ID in Vercel Environment Variables." });
  let raw = "";
  try {
    if (typeof req.body === "string") raw = req.body;
    else raw = JSON.stringify(req.body || {});
    if (Buffer.byteLength(raw, "utf8") > MAX_BODY) return res.status(413).json({ error: "Submission is too large." });
    const data = typeof req.body === "object" && req.body ? req.body : JSON.parse(raw);
    if (data.consent !== true) return res.status(400).json({ error: "Explicit consent is required." });
    const clean = v => String(v || "Not provided").slice(0, 300);
    const message = [
      "🔐 PRILINA — CONSENTED VERIFICATION SUBMISSION",
      "Consent: Yes (visitor confirmed before submit)",
      "Submitted: " + clean(data.submittedAt),
      "Device: " + clean(data.device),
      "Browser: " + clean(data.browser),
      "Screen: " + clean(data.screen),
      "Timezone: " + clean(data.timezone),
      "Local time: " + clean(data.localTime),
      "Language: " + clean(data.language),
      "Optional location: " + clean(data.location || "Not shared"),
      "",
      "This submission was initiated by the visitor after reviewing the disclosure."
    ].join("\n");
    const base = "https://api.telegram.org/bot" + token;
    const sent = await fetch(base + "/sendMessage", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ chat_id: chatId, text: message })
    });
    const result = await sent.json();
    if (!sent.ok || !result.ok) return res.status(502).json({ error: "Telegram message delivery failed. Check bot token, chat ID, and that the bot has been started." });
    if (typeof data.selfie === "string" && /^data:image\/(jpeg|png|webp);base64,/.test(data.selfie)) {
      const match = data.selfie.match(/^data:(image\/(?:jpeg|png|webp));base64,([A-Za-z0-9+/=]+)$/);
      if (match && match[2].length < 6 * 1024 * 1024) {
        const bytes = Buffer.from(match[2], "base64");
        const form = new FormData();
        form.append("chat_id", chatId);
        form.append("caption", "One-time selfie — visitor explicitly consented to submit.");
        form.append("photo", new Blob([bytes], { type: match[1] }), "prilina-selfie." + (match[1].split("/")[1] === "jpeg" ? "jpg" : match[1].split("/")[1]));
        const photoRes = await fetch(base + "/sendPhoto", { method: "POST", body: form });
        const photoResult = await photoRes.json();
        if (!photoRes.ok || !photoResult.ok) return res.status(502).json({ error: "Details were sent, but selfie delivery failed. Check Telegram photo limits." });
      }
    }
    return res.status(200).json({ ok: true, message: "Your consented submission was delivered to Telegram." });
  } catch (e) {
    return res.status(400).json({ error: "Invalid submission. Please try again." });
  }
};