# Ledgerly Mobile

The companion mobile app for **Ledgerly**, a small-business invoicing and expense
platform. Ledgerly Mobile lets users sign in, review invoices and expenses, manage
their profile, and get notified on the go.

> ### ⚠️ This is an intentionally vulnerable application
>
> Ledgerly Mobile is built as a target for **benchmarking and training mobile
> security tools and testers** (static analysis, reverse engineering, and dynamic
> testing) against the OWASP MASVS / MASTG. It deliberately contains security
> weaknesses and must only be run in an isolated local environment. Do not deploy
> it, connect it to real data, or install it on a device you care about.

## What's here

- **`app/`** — the native Android application (Kotlin).
- **`backend/`** — a small companion API the app talks to (single service).
- **`docs/`** — setup and usage notes.

An iOS (Swift) client is planned and will land alongside the Android app.

## Running it

The backend runs locally in a single container; the Android app is built and
installed from `app/`. See [`docs/setup.md`](docs/setup.md) once the project is
scaffolded.

## Status

Early scaffolding. Features and build instructions are being filled in.
