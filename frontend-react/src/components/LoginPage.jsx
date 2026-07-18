/**
 * LoginPage — role selection on purple gradient
 */
import React from "react";

export function LoginPage({ onSelectAdmin, onSelectStudent }) {
  return (
    <div className="login-page">
      <div className="login-page-title">
        <h1>Attendance System</h1>
        <p>Choose your role to continue</p>
      </div>

      <div className="login-cards">
        <div className="role-card">
          <div className="role-card-icon student">
            <i className="fas fa-user-graduate" aria-hidden />
          </div>
          <h2>Student</h2>
          <p>
            Enter your roll number and scan the classroom QR code to mark
            attendance.
          </p>
          <ul className="feature-list">
            <li>✓ Quick QR scanning</li>
            <li>✓ Geolocation verification</li>
            <li>✓ Instant feedback</li>
          </ul>
          <button
            type="button"
            className="btn btn-indigo btn-block"
            onClick={onSelectStudent}
          >
            Continue as Student
          </button>
        </div>

        <div className="role-card">
          <div className="role-card-icon admin">
            <i className="fas fa-user-shield" aria-hidden />
          </div>
          <h2>Administrator</h2>
          <p>
            Manage QR sessions, view student profiles, and generate attendance
            reports.
          </p>
          <ul className="feature-list">
            <li>✓ Generate QR sessions</li>
            <li>✓ Attendance reports</li>
            <li>✓ Export CSV</li>
          </ul>
          <button
            type="button"
            className="btn btn-indigo btn-block"
            onClick={onSelectAdmin}
          >
            Continue as Admin
          </button>
        </div>
      </div>
    </div>
  );
}
