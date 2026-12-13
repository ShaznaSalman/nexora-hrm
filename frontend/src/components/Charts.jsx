import { formatTotal, pretty } from '../format.js';

const COLORS = ['var(--accent)', '#f59e0b', '#10b981', '#ef4444', '#8b5cf6', '#64748b', '#ec4899', '#14b8a6'];
const nice = label => (/^[A-Z_]+$/.test(label) ? pretty(label) : label);

function fmt(chart, v) {
  return chart.money ? formatTotal(v) : Number.isInteger(v) ? String(v) : formatTotal(v);
}

/** Horizontal bars: best for comparing categories with long names. */
function Bars({ chart }) {
  const max = Math.max(1, ...chart.data.map(d => d.value));
  return (
    <div className="chart-bars">
      {chart.data.map(d => (
        <div key={d.label} className="bar-row">
          <span title={nice(d.label)}>{nice(d.label)}</span>
          <div className="bar"><div style={{ width: `${(d.value / max) * 100}%` }} /></div>
          <b>{fmt(chart, d.value)}</b>
        </div>
      ))}
    </div>
  );
}

/** Vertical columns: best for values over time. */
function Columns({ chart }) {
  const max = Math.max(1, ...chart.data.map(d => d.value));
  return (
    <div className="chart-columns" role="list">
      {chart.data.map(d => (
        <div key={d.label} className="column" role="listitem" title={`${nice(d.label)}: ${fmt(chart, d.value)}`}>
          <b>{fmt(chart, d.value)}</b>
          <div className="column-track"><div style={{ height: `${(d.value / max) * 100}%` }} /></div>
          <span>{nice(d.label)}</span>
        </div>
      ))}
    </div>
  );
}

/** Donut: parts of a whole, with the numbers listed beside it. */
function Donut({ chart }) {
  const total = chart.data.reduce((sum, d) => sum + d.value, 0);
  let offset = 25; // start at 12 o'clock
  return (
    <div className="chart-donut">
      <svg viewBox="0 0 42 42" role="img" aria-label={`${chart.title}: ${chart.data.map(d => `${nice(d.label)} ${fmt(chart, d.value)}`).join(', ')}`}>
        <circle cx="21" cy="21" r="15.9155" fill="none" stroke="#e2e8f0" strokeWidth="6" />
        {total > 0 && chart.data.map((d, i) => {
          const pct = (d.value / total) * 100;
          const circle = (
            <circle key={d.label} cx="21" cy="21" r="15.9155" fill="none" stroke={COLORS[i % COLORS.length]} strokeWidth="6"
              strokeDasharray={`${pct} ${100 - pct}`} strokeDashoffset={offset} />
          );
          offset -= pct;
          return circle;
        })}
        <text x="21" y="22.5" textAnchor="middle" className="donut-total">{fmt(chart, total)}</text>
      </svg>
      <ul>
        {chart.data.map((d, i) => (
          <li key={d.label}>
            <i style={{ background: COLORS[i % COLORS.length] }} />
            <span>{nice(d.label)}</span>
            <b>{fmt(chart, d.value)}</b>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default function Chart({ chart }) {
  const empty = chart.data.length === 0 || chart.data.every(d => d.value === 0);
  const Kind = { bars: Bars, columns: Columns, donut: Donut }[chart.type] || Bars;
  return (
    <div className="card chart-card">
      <h3>{chart.title}</h3>
      {empty ? <p className="muted">Nothing to show yet.</p> : <Kind chart={chart} />}
    </div>
  );
}
