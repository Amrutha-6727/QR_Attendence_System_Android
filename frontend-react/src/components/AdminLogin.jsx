/**
 * AdminLogin — centered card on purple gradient (matches original login.html)
 */
import React, { useState } from "react";

const ADMIN_TOKEN = "Hello@123";

export function AdminLogin({ onSuccess, onBack }) {
  const [token, setToken] = useState(
    () => window.localStorage.getItem("adminToken") || "",
  );
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  function submit(event) {
    event.preventDefault();
    const value = (token.trim() || ADMIN_TOKEN);
    setLoading(true);
    setError("");

    setTimeout(() => {
      if (value === ADMIN_TOKEN) {
        window.localStorage.setItem("adminToken", value);
        onSuccess(value);
      } else {
        setError("Invalid password. Please try again.");
        setLoading(false);
      }
    }, 400);
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-card-header">
          <i className="fas fa-user-shield auth-icon" aria-hidden />
          <h1>Admin Login</h1>
          <p>Enter your credentials to access the dashboard</p>
        </div>

        <form onSubmit={submit}>
          <label className="field">
            <span>Password</span>
            <div className="input-wrap">
              <input
                type="password"
                value={token}
                onChange={(event) => setToken(event.target.value)}
                placeholder="Enter your password"
                autoComplete="current-password"
              />
              <i className="fas fa-lock input-icon" aria-hidden />
            </div>
          </label>

          {error && (
            <div className="alert alert-danger" role="alert">
              <i className="fas fa-exclamation-circle" aria-hidden /> {error}
            </div>
          )}

          <div className="auth-actions">
            <button
              className="btn btn-indigo btn-block"
              type="submit"
              disabled={loading}
            >
              {loading ? (
                <>
                  <i className="fas fa-spinner fa-spin" aria-hidden />{" "}
                  Authenticating...
                </>
              ) : (
                <>
                  <i className="fas fa-sign-in-alt" aria-hidden /> View Dashboard
                </>
              )}
            </button>
            <button
              className="btn btn-outline btn-block"
              type="button"
              onClick={onBack}
            >
              Back to role selection
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
