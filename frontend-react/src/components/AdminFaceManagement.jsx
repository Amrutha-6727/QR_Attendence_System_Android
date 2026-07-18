/**
 * Admin — search students and reset locked face registration
 */
import React, { useState } from "react";
import { api } from "../api";
import { EmptyState } from "./ui";

export function AdminFaceManagement() {
  const [rollNo, setRollNo] = useState("");
  const [loading, setLoading] = useState(false);
  const [resetting, setResetting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [profile, setProfile] = useState(null);
  const [faceStatus, setFaceStatus] = useState(null);

  async function loadStudentFace() {
    const value = rollNo.trim();
    if (!value) {
      setError("Enter a university roll number.");
      return;
    }

    setLoading(true);
    setError("");
    setSuccess("");
    setProfile(null);
    setFaceStatus(null);

    try {
      const [profileResponse, statusResponse] = await Promise.all([
        api.studentProfile(value),
        api.faceStatus(value),
      ]);

      setProfile(profileResponse?.data ?? null);
      setFaceStatus(statusResponse?.data ?? null);

      if (!profileResponse?.data) {
        setError("Student profile not found for this roll number.");
      }
    } catch (err) {
      setError(err.message || "Could not load student face details.");
    } finally {
      setLoading(false);
    }
  }

  async function handleResetFace() {
    const value = rollNo.trim();
    if (!value) return;

    const studentName = profile?.personalInfo?.fullName || value;
    const confirmed = window.confirm(
      `Reset face registration for ${studentName} (${value})?\n\nThe student will need to register their face again before marking attendance.`,
    );
    if (!confirmed) return;

    setResetting(true);
    setError("");
    setSuccess("");

    try {
      const response = await api.resetStudentFace(value);
      setSuccess(response?.message || "Face registration reset successfully.");
      setFaceStatus({ ...(faceStatus || {}), faceRegistered: false });
      setProfile((prev) =>
        prev
          ? {
              ...prev,
              personalInfo: {
                ...(prev.personalInfo || {}),
                faceDescriptor: null,
                faceRegisteredAt: null,
                profilePicture: null,
              },
            }
          : null,
      );
    } catch (err) {
      console.error("Reset face registration failed", err);
      setError(
        err?.data?.message || err?.message || "Could not reset face registration.",
      );
    } finally {
      setResetting(false);
    }
  }

  const personal = profile?.personalInfo || {};
  const isRegistered = Boolean(faceStatus?.faceRegistered);

  return (
    <div className="dashboard-tab-panel dashboard-section admin-face-management" role="tabpanel">
      <h2>
        <i className="fas fa-user-check" aria-hidden /> Face Management
      </h2>
      <p className="section-lead">
        Look up a student and reset their enrolled face if they need to re-register
        (e.g. after a proxy attempt or camera issue).
      </p>

      <div className="search-row">
        <input
          type="text"
          value={rollNo}
          onChange={(e) => setRollNo(e.target.value)}
          placeholder="Enter University Roll No (e.g. CSE-001)"
          onKeyDown={(e) => e.key === "Enter" && loadStudentFace()}
        />
        <button
          type="button"
          className="btn btn-blue"
          onClick={loadStudentFace}
          disabled={loading}
        >
          {loading ? "Loading..." : "Look Up Student"}
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {profile && (
        <div className="admin-face-card">
          <div className="admin-face-card-header">
            <div>
              <p className="admin-face-roll">{profile.universityRollNo}</p>
              <h3>{personal.fullName || "Student"}</h3>
              <p className="admin-face-meta">
                {profile.academicInfo?.department || "Department not set"}
                {profile.academicInfo?.section
                  ? ` · Section ${profile.academicInfo.section}`
                  : ""}
              </p>
            </div>
            {isRegistered ? (
              <span className="badge badge-green">
                <i className="fas fa-lock" aria-hidden /> Face registered & locked
              </span>
            ) : (
              <span className="badge badge-amber">
                <i className="fas fa-exclamation-triangle" aria-hidden /> Not registered
              </span>
            )}
          </div>

          <div className="admin-face-card-body">
            {personal.profilePicture ? (
              <img
                src={personal.profilePicture}
                alt={`Registered face for ${personal.fullName || profile.universityRollNo}`}
                className="admin-face-photo"
              />
            ) : (
              <div className="admin-face-photo-placeholder">
                <i className="fas fa-user" aria-hidden />
                <span>No photo on file</span>
              </div>
            )}

            <div className="admin-face-details">
              <dl className="admin-face-detail-list">
                <div>
                  <dt>Registration status</dt>
                  <dd>{isRegistered ? "Enrolled and locked" : "Not enrolled yet"}</dd>
                </div>
                {personal.faceRegisteredAt && (
                  <div>
                    <dt>Registered on</dt>
                    <dd>{new Date(personal.faceRegisteredAt).toLocaleString()}</dd>
                  </div>
                )}
                <div>
                  <dt>Email</dt>
                  <dd>{personal.email || "—"}</dd>
                </div>
              </dl>

              {isRegistered ? (
                <button
                  type="button"
                  className="btn btn-red"
                  onClick={handleResetFace}
                  disabled={resetting}
                >
                  {resetting ? (
                    <>
                      <i className="fas fa-spinner fa-spin" aria-hidden /> Resetting...
                    </>
                  ) : (
                    <>
                      <i className="fas fa-unlock" aria-hidden /> Reset Face Registration
                    </>
                  )}
                </button>
              ) : (
                <p className="admin-face-hint">
                  This student has not registered a face yet. Nothing to reset.
                </p>
              )}
            </div>
          </div>
        </div>
      )}

      {!loading && !profile && !error && (
        <EmptyState text="Enter a roll number and click Look Up Student." />
      )}
    </div>
  );
}
