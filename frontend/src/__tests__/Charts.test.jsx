import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import Chart from '../components/Charts.jsx';

const data = [{ label: 'IN_PROGRESS', value: 30 }, { label: 'Done', value: 10 }];

describe('Chart', () => {
  it('draws bars with readable labels and values', () => {
    render(<Chart chart={{ title: 'Tickets by status', type: 'bars', money: false, data }} />);
    expect(screen.getByText('Tickets by status')).toBeInTheDocument();
    expect(screen.getByText('In progress')).toBeInTheDocument();
    expect(screen.getByText('30')).toBeInTheDocument();
  });

  it('formats money values', () => {
    render(<Chart chart={{ title: 'Sales by month', type: 'columns', money: true, data: [{ label: '2024-12', value: 2520 }] }} />);
    expect(screen.getAllByText('2,520.00').length).toBeGreaterThan(0);
    expect(screen.getByText('2024-12')).toBeInTheDocument();
  });

  it('describes a donut for screen readers and lists its parts', () => {
    render(<Chart chart={{ title: 'Stock by category', type: 'donut', money: false, data }} />);
    expect(screen.getByRole('img')).toHaveAccessibleName(/In progress 30, Done 10/);
    expect(screen.getAllByText('Done').length).toBeGreaterThan(0);
    expect(screen.getByText('40')).toBeInTheDocument(); // total in the middle
  });

  it('says so when there is nothing to show', () => {
    render(<Chart chart={{ title: 'Empty', type: 'donut', money: false, data: [] }} />);
    expect(screen.getByText('Nothing to show yet.')).toBeInTheDocument();
  });
});
