import { CoreLoop } from '@/components/CoreLoop';
import { ReleaseDownload } from '@/components/ReleaseDownload';

const setupSteps = [
  {
    number: '01',
    title: 'Install the APK',
    copy: 'Download the APK from the latest GitHub Release. Open it on your TECNO POP 7 and allow your browser or file manager to install unknown apps when Android asks.',
  },
  {
    number: '02',
    title: 'Allow notifications',
    copy: 'Open Settings → Apps → Cadence → Notifications and allow notifications. Android 13 and newer also show a runtime permission prompt inside the app.',
  },
  {
    number: '03',
    title: 'Allow alarms & reminders',
    copy: 'In Cadence, open Reminder & device setup → Open alarm access. Enable “Allow setting alarms and reminders” when the system offers it. Without this access, Cadence schedules an inexact fallback; delivery can be delayed.',
  },
  {
    number: '04',
    title: 'Review HiOS background limits',
    copy: 'Open Battery settings from Cadence setup. On HiOS, inspect battery optimization, Auto-start / App launch, and DuraSpeed background controls. Allow Cadence to run in the background where those controls exist. HiOS labels and paths can differ by software build.',
  },
  {
    number: '05',
    title: 'Review Do Not Disturb',
    copy: 'Optional: grant Notification Policy Access from Cadence setup so the app can detect DND and suppress speech. Cadence never changes your DND policy. Without this access, reminders fall back to silent notifications.',
  },
  {
    number: '06',
    title: 'Choose your voice mode',
    copy: 'Tap Speak and grant microphone permission only when requested. Cadence uses Android’s on-device speech recognizer only when the device reports it is available. Missing offline speech models or a recognition error returns control to the text field.',
  },
];

export default function HomePage() {
  return (
    <main>
      <nav className="site-nav shell" aria-label="Main navigation">
        <a className="wordmark" href="#top" aria-label="Cadence home">CADENCE<span>•</span></a>
        <div className="site-nav__links">
          <a href="#loop">The loop</a>
          <a href="#device-setup">Device setup</a>
          <a href="#download">Download</a>
        </div>
        <a className="nav-cta" href="#download">Get the APK <span aria-hidden="true">↓</span></a>
      </nav>

      <section className="hero shell" id="top">
        <div className="hero-copy">
          <div className="eyebrow"><span className="eyebrow-line" /> DAILY ACCOUNTABILITY, WITHOUT THE NOISE</div>
          <h1>MAKE<br /><span>TODAY</span><br />COUNT.</h1>
          <p className="hero-lede">A voice-first daily companion that keeps your plan, prompts, and progress on your phone. No account. No hosted database. No shame-based streaks.</p>
          <div className="hero-actions">
            <a className="button button--primary" href="#download">Get Cadence <span aria-hidden="true">↓</span></a>
            <a className="button button--text" href="#loop">Explore the loop <span aria-hidden="true">↘</span></a>
          </div>
          <div className="hero-specs">
            <span><b>01</b> OFFLINE-FIRST</span>
            <span><b>02</b> YOUR DEVICE, YOUR DATA</span>
            <span><b>03</b> FLEXIBLE BY DESIGN</span>
          </div>
        </div>
        <div className="hero-visual" aria-label="Illustration of a daily task card">
          <div className="visual-orbit orbit-one" />
          <div className="visual-orbit orbit-two" />
          <div className="phone-frame">
            <div className="phone-status"><span>9:41</span><span>••• ▰</span></div>
            <div className="phone-content">
              <span className="phone-kicker">YOUR NEXT MOVE</span>
              <h2>Make space<br />to focus.</h2>
              <div className="phone-task">
                <span className="phone-task__dot" />
                <div><strong>Read 10 pages</strong><small>Today · 10:30 AM</small></div>
                <span className="phone-check">✓</span>
              </div>
              <div className="phone-progress"><span /></div>
              <div className="phone-actions"><span>START</span><span>DONE</span><span>SNOOZE</span></div>
              <div className="phone-mic"><span>●</span> PRESS TO SPEAK</div>
            </div>
          </div>
          <div className="floating-note note-top"><span>✓</span> LOCAL BY DEFAULT</div>
          <div className="floating-note note-bottom">ONE STEP AT A TIME <span>↗</span></div>
        </div>
      </section>

      <section className="manifesto">
        <div className="shell manifesto-inner">
          <span className="eyebrow">THE CADENCE PRINCIPLE</span>
          <p>Consistency is built by <em>returning</em>, not by never falling behind.</p>
          <span className="manifesto-mark">C.</span>
        </div>
      </section>

      <section className="section shell" id="loop">
        <div className="section-heading">
          <span className="eyebrow">A SIMPLE SYSTEM / FIVE PARTS</span>
          <h2>THE DAILY<br /><span>RHYTHM.</span></h2>
          <p>One connected loop turns intention into action, then gives you a calm moment to review what happened.</p>
        </div>
        <CoreLoop />
      </section>

      <section className="privacy-band">
        <div className="shell privacy-grid">
          <div><span className="eyebrow">DESIGNED TO WORK OFFLINE</span><h2>YOUR DAY.<br />YOUR DEVICE.</h2></div>
          <div className="privacy-copy">
            <p>Tasks live in a local Room database. Briefings are generated deterministically on the phone. Reminders use Android AlarmManager. Cadence does not require an account, cloud sync, AI endpoint, or mobile data for its core loop.</p>
            <div className="privacy-tags"><span>ROOM / SQLITE</span><span>LOCAL ALARMS</span><span>ON-DEVICE SPEECH WHEN AVAILABLE</span></div>
          </div>
        </div>
      </section>

      <section className="section shell setup-section" id="device-setup">
        <div className="section-heading">
          <span className="eyebrow">FIRST-RUN CHECKLIST / TECNO POP 7</span>
          <h2>SET UP YOUR<br /><span>REMINDERS.</span></h2>
          <p>These Android and HiOS settings help Cadence deliver prompts. The exact menu labels can vary by region and firmware version.</p>
        </div>
        <div className="setup-list">
          {setupSteps.map((step) => (
            <article className="setup-row" key={step.number}>
              <span className="setup-number">{step.number}</span>
              <h3>{step.title}</h3>
              <p>{step.copy}</p>
            </article>
          ))}
        </div>
        <p className="setup-warning">Important: Android can delay inexact alarms, and HiOS may restrict background activity. A settings checklist is not proof of delivery. Complete the seven-day on-device verification before relying on Cadence for critical reminders.</p>
      </section>

      <section className="download-section">
        <div className="shell download-grid">
          <div className="download-copy">
            <span className="eyebrow">NO SUBSCRIPTION / NO SIGN-UP</span>
            <h2>START<br /><span>WITH TODAY.</span></h2>
            <p>Install the Android app, schedule one meaningful task, and begin the loop. The download panel checks the project's latest GitHub Release for the APK and its exact file size.</p>
            <p className="device-note">Target validation device: TECNO POP 7 · BF6 · Android 12 · HiOS V11.0.0</p>
          </div>
          <ReleaseDownload />
        </div>
      </section>

      <footer className="site-footer shell">
        <a className="wordmark" href="#top">CADENCE<span>•</span></a>
        <p>Built for the next step, not a perfect streak.</p>
        <a href="https://github.com/Kaye-Arnold/Cadence-Voice-First-Daily-Accountability" target="_blank" rel="noreferrer">Source on GitHub ↗</a>
      </footer>
    </main>
  );
}
