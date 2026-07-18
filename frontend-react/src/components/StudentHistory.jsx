/**
 * Student attendance history — records for the logged-in roll number
 */
import React, { useCallback, useEffect, useState } from "react";
import { api } from "../api";
import { ResultsTable, EmptyState } from "./ui";

function formatDistance(value) {
  if (value == null || value === "") return "—";
  const num = Number(value);
  if (Number.isNaN(num)) return String(value);
  return `${num.toFixed(2)} m`;
}

function mapRecords(data) {
  const records = data?.attendanceRecords || [];
  return records.map((row) => ({
    date: row.date,
    time: row.time,
    status: row.status,
    distance: formatDistance(row.distanceFromClass ?? row.distance),
  }));
}

export function StudentHistory({ rollNo, refreshKey = 0 }) {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [summary, setSummary] = useState(null);
  const [rows, setRows] = useState([]);

  const loadHistory = useCallback(async () => {
    if (!rollNo?.trim()) {
      setError("Roll number is not set.");
      setLoading(false);
      return;
    }

    setLoading(true);
    setError("");
    try {
      const response = await api.studentAttendance(rollNo.trim());
      const data = response?.data;
      setSummary({
        percentage: data?.attendancePercentage ?? 0,
        present: data?.presentDays ?? 0,
        total: data?.totalClasses ?? 0,
      });
      setRows(mapRecords(data));
    } catch (err) {
      setSummary(null);
      setRows([]);
      setError(err.message || "Could not load attendance history.");
    } finally {
      setLoading(false);
    }
  }, [rollNo]);

  useEffect(() => {
    loadHistory();
  }, [loadHistory, refreshKey]);

  if (loading) {
    return (
      <div className="loading-panel">
        <div className="spinner" />
        <p>Loading your attendance history...</p>
      </div>
    );
  }

  return (
    <div className="student-history-panel">
      <h2>
        <i className="fas fa-history" aria-hidden /> My Attendance History
      </h2>
      <p className="history-hint">
        All sessions recorded for roll number <strong>{rollNo}</strong>.
      </p>

      {error && <div className="alert alert-danger">{error}</div>}

      {summary && !error && (
        <div className="history-summary-row">
          <span className="badge-pill">
            Attendance: {summary.percentage}% ({summary.present}/{summary.total})
          </span>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={loadHistory}
          >
            <i className="fas fa-sync-alt" aria-hidden /> Refresh
          </button>
        </div>
      )}

      {!error && rows.length > 0 ? (
        <ResultsTable
          rows={rows}
          columns={[
            ["date", "Date"],
            ["time", "Time"],
            ["status", "Status"],
            ["distance", "Distance"],
          ]}
        />
      ) : (
        !error && (
          <EmptyState text="No attendance records yet. Scan the classroom QR to mark your first session." />
        )
      )}
    </div>
  );
}
