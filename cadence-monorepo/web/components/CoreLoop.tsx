'use client';

import { useState } from 'react';

const stages = [
  { number: '01', title: 'Plan', detail: 'Put one meaningful task on the day. Choose a time and keep the plan on your phone.', action: 'A task is saved locally.' },
  { number: '02', title: 'Prompt', detail: 'Cadence schedules a reminder. Exact-alarm access improves precision; the fallback is intentionally described as inexact.', action: 'A local reminder is scheduled.' },
  { number: '03', title: 'Act', detail: 'Start, complete, snooze for ten minutes, reschedule, or skip. Push-to-talk is optional.', action: 'You choose the next state.' },
  { number: '04', title: 'Report', detail: 'Your task list reflects what happened without streak penalties, shame, or hidden scoring.', action: 'Room updates the task state.' },
  { number: '05', title: 'Reflect', detail: 'A deterministic evening summary helps you notice progress and carry unfinished work forward.', action: 'A private daily review is ready.' },
];

export function CoreLoop() {
  const [selected, setSelected] = useState(0);
  const current = stages[selected];

  return (
    <div className="loop-showcase">
      <div className="loop-list" role="tablist" aria-label="Cadence daily loop">
        {stages.map((stage, index) => (
          <button
            className={`loop-step ${selected === index ? 'is-selected' : ''}`}
            key={stage.number}
            type="button"
            role="tab"
            aria-selected={selected === index}
            aria-controls="loop-panel"
            onClick={() => setSelected(index)}
          >
            <span className="loop-step__number">{stage.number}</span>
            <span>{stage.title}</span>
            <span className="loop-step__arrow" aria-hidden="true">↗</span>
          </button>
        ))}
      </div>
      <div className="loop-detail" id="loop-panel" role="tabpanel" aria-live="polite">
        <span className="eyebrow">THE DAILY LOOP / {current.number}</span>
        <h3>{current.title}</h3>
        <p>{current.detail}</p>
        <div className="loop-result"><span className="result-mark">✓</span>{current.action}</div>
        <div className="loop-progress" aria-label={`Step ${selected + 1} of 5`}>
          {stages.map((stage, index) => <span key={stage.number} className={index <= selected ? 'is-filled' : ''} />)}
        </div>
      </div>
    </div>
  );
}
