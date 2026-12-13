import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, errorMessage } from '../api.js';
import { formatTotal, pretty } from '../format.js';

/** Board view: one column per value of an enum field. Dragging a card to another column saves the change. */
export default function Kanban({ entity }) {
  const { board } = entity;
  const stages = entity.fields.find(f => f.name === board.field).values;
  const amountField = entity.fields.find(f => f.name === board.amount);
  const [cards, setCards] = useState([]);
  const [error, setError] = useState('');
  const [dragging, setDragging] = useState(null);
  const [over, setOver] = useState(null);

  const load = useCallback(() => {
    api.list(entity.path, { size: 1000 }).then(r => setCards(r.content)).catch(async e => setError(await errorMessage(e)));
  }, [entity.path]);

  useEffect(load, [load]);

  async function drop(stage) {
    const card = cards.find(c => c.id === dragging);
    setDragging(null);
    setOver(null);
    if (!card || card[board.field] === stage) return;
    const previous = cards;
    setCards(cs => cs.map(c => (c.id === card.id ? { ...c, [board.field]: stage } : c)));
    try {
      const saved = await api.update(entity.path, card.id, { ...card, [board.field]: stage });
      setCards(cs => cs.map(c => (c.id === card.id ? saved : c)));
      setError('');
    } catch (e) {
      setCards(previous);
      setError(await errorMessage(e));
    }
  }

  const total = rows => rows.reduce((sum, c) => sum + (Number(c[board.amount]) || 0), 0);

  return (
    <>
      <header className="page-head">
        <div>
          <h1>{entity.label} board</h1>
          <p className="muted">Drag a card to another column to change its {board.field}.</p>
        </div>
        <div className="actions"><Link className="btn" to={`/${entity.path}`}>Table view</Link></div>
      </header>
      {error && <div className="alert" onClick={() => setError('')}>{error}</div>}
      <div className="board">
        {stages.map(stage => {
          const rows = cards.filter(c => c[board.field] === stage);
          return (
            <section
              key={stage}
              className={`board-col ${over === stage ? 'over' : ''}`}
              aria-label={pretty(stage)}
              onDragOver={e => { e.preventDefault(); setOver(stage); }}
              onDragLeave={() => setOver(o => (o === stage ? null : o))}
              onDrop={e => { e.preventDefault(); drop(stage); }}
            >
              <h3>{pretty(stage)} <span>{rows.length}</span></h3>
              {amountField && <p className="muted board-total">{formatTotal(total(rows))}</p>}
              {rows.map(card => (
                <article key={card.id} className="board-card" draggable onDragStart={e => { e.dataTransfer?.setData('text/plain', card.id); setDragging(card.id); }} onDragEnd={() => { setDragging(null); setOver(null); }}>
                  <strong>{card[board.title]}</strong>
                  {board.subtitle && <span className="muted">{card[board.subtitle] || '—'}</span>}
                  {amountField && <b>{formatTotal(card[board.amount])}</b>}
                </article>
              ))}
            </section>
          );
        })}
      </div>
    </>
  );
}
