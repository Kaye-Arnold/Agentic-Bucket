'use client';

import { useEffect, useState } from 'react';

type ReleaseAsset = {
  name: string;
  size: number;
  browser_download_url: string;
};

type ReleasePayload = {
  tag_name: string;
  html_url: string;
  published_at: string;
  assets: ReleaseAsset[];
};

const RELEASE_API =
  'https://api.github.com/repos/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases/latest';
const RELEASES_PAGE =
  'https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability/releases';

function formatSize(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes <= 0) return 'Size unavailable';
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export function ReleaseDownload() {
  const [release, setRelease] = useState<ReleasePayload | null>(null);
  const [apk, setApk] = useState<ReleaseAsset | null>(null);
  const [error, setError] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const controller = new AbortController();
    async function loadLatest() {
      try {
        const response = await fetch(RELEASE_API, {
          headers: { Accept: 'application/vnd.github+json' },
          cache: 'no-store',
          signal: controller.signal,
        });
        if (!response.ok) throw new Error(`GitHub responded ${response.status}`);
        const data = (await response.json()) as ReleasePayload;
        const androidAsset = data.assets?.find((asset) => asset.name.toLowerCase().endsWith('.apk'));
        if (!androidAsset) throw new Error('Latest release does not contain an APK asset.');
        setRelease(data);
        setApk(androidAsset);
      } catch (reason) {
        if (reason instanceof Error && reason.name === 'AbortError') return;
        setError(true);
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    void loadLatest();
    return () => controller.abort();
  }, []);

  return (
    <section className="download-panel" id="download" aria-labelledby="download-title">
      <div className="download-panel__topline">
        <span className="status-dot" aria-hidden="true" />
        <span>ANDROID RELEASE</span>
      </div>
      <h2 id="download-title">Get Cadence.</h2>
      {loading ? (
        <p className="download-meta" aria-live="polite">Checking the latest release…</p>
      ) : release && apk ? (
        <>
          <div className="release-facts">
            <div><span>VERSION</span><strong>{release.tag_name}</strong></div>
            <div><span>APK SIZE</span><strong>{formatSize(apk.size)}</strong></div>
          </div>
          <a className="button button--primary button--full" href={apk.browser_download_url}>
            Download APK <span aria-hidden="true">↓</span>
          </a>
          <p className="download-meta">Published {new Date(release.published_at).toLocaleDateString()}</p>
          <a className="text-link" href={release.html_url} target="_blank" rel="noreferrer">View release notes</a>
        </>
      ) : (
        <>
          <p className="download-meta" role="status">
            {error ? 'The latest APK could not be verified right now.' : 'No APK is attached to the latest release yet.'}
          </p>
          <a className="button button--secondary button--full" href={RELEASES_PAGE} target="_blank" rel="noreferrer">
            Open GitHub releases <span aria-hidden="true">↗</span>
          </a>
        </>
      )}
      <p className="download-footnote">Free · Local data · No account required</p>
    </section>
  );
}
