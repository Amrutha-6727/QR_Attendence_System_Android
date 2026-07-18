/**
 * HomePage — entry hub with quick navigation
 */
import React from "react";
import { getApiBase } from "../api";

const pages = {
  login: "login",
  adminDashboard: "admin-dashboard",
};

export function HomePage({ onNavigate, systemStatus, adminToken }) {
  const cards = [
    {
      title: "Student login",
      text: "Enter roll number and scan the classroom QR code.",
      action: () => onNavigate(pages.login),
    },
    {
      title: "Admin login",
      text: "Manage QR sessions, reports, and student records.",
      action: () => onNavigate(pages.login),
    },
    {
      title: "Admin dashboard",
      text: adminToken
        ? "You are signed in — open the dashboard."
        : "Sign in as admin first.",
      action: () =>
        onNavigate(adminToken ? pages.adminDashboard : pages.login),
    },
  ];

  return (
    <section className="home-shell">
      <div className="home-panel">
        <p className="eyebrow" style={{ color: "var(--gray-500)" }}>
          QR attendance
        </p>
        <h2>Fast QR capture and attendance control</h2>
        <p>
          Connect to the Spring Boot backend, scan classroom QR codes, and
          review attendance from one place.
        </p>

        <div className="home-actions">
          <button
            type="button"
            className="btn btn-indigo"
            onClick={() => onNavigate(pages.login)}
          >
            Get started
          </button>
        </div>

        <div className="metric-row">
          <div className="metric-card">
            <span>Backend</span>
            <strong>{getApiBase()}</strong>
          </div>
          <div className="metric-card">
            <span>Status</span>
            <strong>{systemStatus.message}</strong>
          </div>
        </div>
      </div>

      <div className="home-panel">
        <h2 style={{ fontSize: "1.25rem" }}>Quick links</h2>
        {cards.map((card) => (
          <button
            key={card.title}
            type="button"
            className="feature-card-btn"
            onClick={card.action}
          >
            <h3>{card.title}</h3>
            <p>{card.text}</p>
          </button>
        ))}
      </div>
    </section>
  );
}
