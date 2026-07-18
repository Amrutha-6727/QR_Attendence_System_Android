/**
 * Reusable UI components
 */
import React from "react";
import { formatCell } from "../../utils/helpers";

export function SectionHeading({ eyebrow, title, description }) {
  return (
    <div className="section-heading">
      <p className="eyebrow">{eyebrow}</p>
      <h2>{title}</h2>
      <p>{description}</p>
    </div>
  );
}

export function Metric({ label, value, tone = "neutral" }) {
  return (
    <div className={`metric-card ${tone}`}>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

export function StatChip({ label, value, suffix = "" }) {
  return (
    <div className="stat-chip">
      <span>{label}</span>
      <strong>
        {value}
        {suffix}
      </strong>
    </div>
  );
}

export function Banner({ tone, children }) {
  return <div className={`banner ${tone}`}>{children}</div>;
}

export function DetailPair({ label, value }) {
  return (
    <div className="detail-pair">
      <dt>{label}</dt>
      <dd>{formatCell(value)}</dd>
    </div>
  );
}

export function TagGroup({ title, items }) {
  return (
    <div className="tag-group">
      <h4>{title}</h4>
      {items.length ? (
        <div className="chip-row">
          {items.map((item) => (
            <span className="chip" key={item}>
              {item}
            </span>
          ))}
        </div>
      ) : (
        <EmptyState text="No skills recorded yet." />
      )}
    </div>
  );
}

export function EmptyState({ text }) {
  return <p className="empty-state">{text}</p>;
}

export function JsonBlock({ value }) {
  return <pre className="json-block">{value}</pre>;
}

export function ResultsTable({ rows, columns }) {
  if (!rows || rows.length === 0) {
    return <EmptyState text="No records found." />;
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {columns.map(([key, label]) => (
              <th key={key}>{label}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={`${index}-${JSON.stringify(row)}`}>
              {columns.map(([key]) => (
                <td key={key}>{formatCell(row?.[key])}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
