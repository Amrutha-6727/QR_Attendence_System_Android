/**
 * Student dashboard — QR scanner + personal attendance history
 */
import React, { useState } from "react";
import { StudentScanner } from "./StudentScanner";
import { StudentHistory } from "./StudentHistory";
import { StudentProfile } from "./StudentProfile";

const STUDENT_TABS = {
  scan: "scan",
  history: "history",
  profile: "profile",
};

const TAB_ITEMS = [
  { id: STUDENT_TABS.scan, label: "Scan QR", icon: "fa-qrcode" },
  { id: STUDENT_TABS.history, label: "My History", icon: "fa-history" },
  { id: STUDENT_TABS.profile, label: "My Profile", icon: "fa-id-card" },
];

export function StudentDashboard({ onLogout }) {
  const rollNo =
    typeof window !== "undefined"
      ? window.localStorage.getItem("studentRollNo") || ""
      : "";
  const [activeTab, setActiveTab] = useState(STUDENT_TABS.scan);
  const [historyRefreshKey, setHistoryRefreshKey] = useState(0);

  function handleAttendanceMarked() {
    setHistoryRefreshKey((k) => k + 1);
  }

  function handleLogout() {
    onLogout();
  }

  return (
    <div className="scanner-page student-dashboard">
      <div className="scanner-top">
        <button
          type="button"
          className="btn btn-red logout-floating"
          onClick={handleLogout}
        >
          <i className="fas fa-sign-out-alt" aria-hidden /> Logout
        </button>

        <h1>
          <i className="fas fa-user-graduate" aria-hidden />
          Student Dashboard
        </h1>
        <p>Mark attendance, view history, and manage your profile</p>

        {rollNo && (
          <div className="scanner-badges">
            <span className="badge badge-indigo">
              <i className="fas fa-user" aria-hidden />
              Logged in as: <strong>{rollNo}</strong>
            </span>
          </div>
        )}
      </div>

      <div className="scanner-card student-dashboard-card">
        <nav className="dashboard-tabs student-dashboard-tabs" aria-label="Student sections">
          {TAB_ITEMS.map((tab) => (
            <button
              key={tab.id}
              type="button"
              className={`dashboard-tab ${activeTab === tab.id ? "active" : ""}`}
              onClick={() => setActiveTab(tab.id)}
              aria-selected={activeTab === tab.id}
              role="tab"
            >
              <i className={`fas ${tab.icon}`} aria-hidden /> {tab.label}
            </button>
          ))}
        </nav>

        {activeTab === STUDENT_TABS.scan && (
          <div className="dashboard-tab-panel" role="tabpanel">
            <StudentScanner
              embedded
              onLogout={handleLogout}
              onAttendanceMarked={handleAttendanceMarked}
              onViewHistory={() => setActiveTab(STUDENT_TABS.history)}
            />
          </div>
        )}

        {activeTab === STUDENT_TABS.history && (
          <div className="dashboard-tab-panel" role="tabpanel">
            <StudentHistory rollNo={rollNo} refreshKey={historyRefreshKey} />
          </div>
        )}

        {activeTab === STUDENT_TABS.profile && (
          <div className="dashboard-tab-panel" role="tabpanel">
            <StudentProfile rollNo={rollNo} />
          </div>
        )}
      </div>
    </div>
  );
}
