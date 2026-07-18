/**
 * StudentLogin — centered card on purple gradient
 */
import React, { useState } from "react";

export function StudentLogin({ onContinue, onBack, onLogout }) {
  const [rollNo, setRollNo] = useState(
    () => window.localStorage.getItem("studentRollNo") || "",
  );

  function submit(event) {
    event.preventDefault();
    const value = rollNo.trim();
    if (!value) return;
    window.localStorage.setItem("studentRollNo", value);
    onContinue(value);
  }

  function handleLogout() {
    window.localStorage.removeItem("studentRollNo");
    setRollNo("");
    onLogout();
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-card-header">
          <i className="fas fa-user-circle auth-icon" aria-hidden />
          <h1>Student Login</h1>
          <p>Enter your details to mark attendance</p>
        </div>

        <form onSubmit={submit}>
          <label className="field">
            <span>
              <i className="fas fa-id-card" aria-hidden /> University Roll Number
            </span>
            <input
              type="text"
              value={rollNo}
              onChange={(event) => setRollNo(event.target.value)}
              placeholder="e.g., CSE-001"
              required
            />
          </label>

          <div className="auth-actions">
            <button className="btn btn-indigo btn-block" type="submit">
              <i className="fas fa-arrow-right" aria-hidden /> Continue to Scanner
            </button>
            <button className="btn btn-outline btn-block" type="button" onClick={onBack}>
              Back
            </button>
           
          </div>
        </form>

        <div className="auth-note">
          <i className="fas fa-info-circle" aria-hidden />{" "}
          <strong>Note:</strong> Use your university roll number (e.g. CSE-001).
          Test students: CS001, CS002, CS003.
        </div>
      </div>
    </div>
  );
}
