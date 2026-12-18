# Prilina Trust Verification Portal

A responsive static front-end prototype for a consent-based Prilina Advanced identity verification flow.

## Files
- `index.html` — complete single-file site (HTML, CSS and JavaScript).

## Current behaviour
- One-time selfie capture after explicit camera permission and a button click.
- Browser-visible platform, browser, screen, timezone, local time and language.
- Optional geolocation permission.
- Review screen and explicit consent checkbox.
- No data is uploaded or sent to Telegram or any other service.

## Production requirements
This is a prototype, not a production identity-verification service. Before launch, add an authenticated HTTPS backend, a clear privacy notice, retention/deletion policy, access controls and a reputable identity/liveness provider. IP addresses are visible to the server, not exposed by a reliable browser API. Battery percentage is not collected. Never use background camera capture, recurring snapshots, hidden location collection, or expose Telegram bot tokens in client-side code.

## Deploy
GitHub Pages can host this static prototype. Camera and geolocation require HTTPS (GitHub Pages provides HTTPS).
