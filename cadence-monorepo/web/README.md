# Cadence release and product site

Next.js 15 App Router site for the Cadence Android application.

## Commands

```bash
npm install
npm run dev
npm run lint
npm run typecheck
npm run build
```

For Vercel, import the monorepo and set the project Root Directory to `web`. No environment variables, database, or server-side API proxy are required. `ReleaseDownload` fetches the public GitHub Releases latest endpoint in the browser, picks the first `.apk` asset, and displays its exact byte size converted to MB plus the release tag. A safe Releases-page fallback is shown until an APK is attached.

Fonts are fetched and self-hosted by `next/font` during the build; browser page views do not make a live Google Fonts request.
