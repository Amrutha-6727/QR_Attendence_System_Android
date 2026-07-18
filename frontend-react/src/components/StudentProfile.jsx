/**
 * Student profile — academic and personal details for logged-in roll number
 */
import React, { useCallback, useEffect, useState } from "react";
import { api } from "../api";
import { DetailPair, StatChip, EmptyState } from "./ui";
import { SkillsSection } from "./SkillsSection";
import { FaceRegistration } from "./FaceRegistration";

const EMPTY_PERSONAL_FORM = {
  fullName: "",
  email: "",
  contactNumber: "",
  dob: "",
  gender: "",
  address: "",
  linkedin: "",
  github: "",
};

function personalToForm(personal = {}) {
  return {
    fullName: personal.fullName || "",
    email: personal.email || "",
    contactNumber: personal.contactNumber || "",
    dob: personal.dob || "",
    gender: personal.gender || "",
    address: personal.address || "",
    linkedin: personal.linkedin || "",
    github: personal.github || "",
  };
}

export function StudentProfile({ rollNo }) {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [profile, setProfile] = useState(null);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState("");
  const [saveSuccess, setSaveSuccess] = useState("");
  const [form, setForm] = useState(EMPTY_PERSONAL_FORM);

  const loadProfile = useCallback(async () => {
    if (!rollNo?.trim()) {
      setError("Roll number is not set.");
      setLoading(false);
      return;
    }

    setLoading(true);
    setError("");
    try {
      const response = await api.studentProfile(rollNo.trim());
      setProfile(response?.data || null);
      if (!response?.data) {
        setError("Profile not found for this roll number.");
      }
    } catch (err) {
      setProfile(null);
      setError(err.message || "Could not load profile.");
    } finally {
      setLoading(false);
    }
  }, [rollNo]);

  useEffect(() => {
    loadProfile();
  }, [loadProfile]);

  function openEditModal() {
    setForm(personalToForm(profile?.personalInfo));
    setSaveError("");
    setSaveSuccess("");
    setEditing(true);
  }

  function closeEditModal() {
    if (saving) return;
    setEditing(false);
    setSaveError("");
  }

  function handleFormChange(event) {
    const { name, value } = event.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSavePersonal(event) {
    event.preventDefault();
    if (!rollNo?.trim()) return;

    setSaving(true);
    setSaveError("");
    setSaveSuccess("");

    try {
      const response = await api.updateStudentProfile(rollNo.trim(), form);
      const updated = response?.data || null;
      if (updated) {
        setProfile(updated);
      } else {
        await loadProfile();
      }
      setSaveSuccess("Personal information updated successfully.");
      setEditing(false);
    } catch (err) {
      setSaveError(err.message || "Could not save profile.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return (
      <div className="loading-panel">
        <div className="spinner" />
        <p>Loading your profile...</p>
      </div>
    );
  }

  if (error || !profile) {
    return (
      <div className="student-profile-panel">
        <h2>
          <i className="fas fa-id-card" aria-hidden /> My Profile
        </h2>
        {error && <div className="alert alert-danger">{error}</div>}
        <EmptyState text="Ask your administrator to register your student profile." />
        <button type="button" className="btn btn-blue" onClick={loadProfile}>
          <i className="fas fa-sync-alt" aria-hidden /> Retry
        </button>
      </div>
    );
  }

  const personal = profile.personalInfo || {};
  const academic = profile.academicInfo || {};
  const skills = profile.skills || {};
  const faceRegistered = Boolean(personal.faceDescriptor?.length);

  return (
    <div className="student-profile-panel">
      <div className="profile-head-row">
        <div>
          <p className="profile-roll">{profile.universityRollNo}</p>
          <h2>{personal.fullName || "Student profile"}</h2>
          <p className="profile-subtitle">
            {academic.department || "Department not set"}
            {academic.section ? ` · Section ${academic.section}` : ""}
          </p>
        </div>
        <button type="button" className="btn btn-outline btn-sm" onClick={loadProfile}>
          <i className="fas fa-sync-alt" aria-hidden /> Refresh
        </button>
      </div>

      {saveSuccess && !editing && (
        <div className="alert alert-success" role="status">
          {saveSuccess}
        </div>
      )}

      <div className="profile-stat-row">
        <StatChip
          label="Attendance"
          value={academic.attendancePercentage ?? "—"}
          suffix={academic.attendancePercentage != null ? "%" : ""}
        />
        <StatChip label="CGPA" value={academic.cgpa ?? "—"} />
        <StatChip label="Section" value={academic.section ?? "—"} />
      </div>

      <section className="profile-section">
        <div className="profile-section-header">
          <h3>
            <i className="fas fa-user" aria-hidden /> Personal information
          </h3>
          <button type="button" className="btn btn-outline btn-sm" onClick={openEditModal}>
            <i className="fas fa-edit" aria-hidden /> Edit
          </button>
        </div>
        <dl className="profile-detail-grid">
          <DetailPair label="Full name" value={personal.fullName} />
          <DetailPair label="Email" value={personal.email} />
          <DetailPair label="Contact" value={personal.contactNumber} />
          <DetailPair label="Date of birth" value={personal.dob} />
          <DetailPair label="Gender" value={personal.gender} />
          <DetailPair label="Address" value={personal.address} />
          <DetailPair label="LinkedIn" value={personal.linkedin} />
          <DetailPair label="GitHub" value={personal.github} />
        </dl>
      </section>

      <section className="profile-section">
        <h3>
          <i className="fas fa-graduation-cap" aria-hidden /> Academic information
        </h3>
        <dl className="profile-detail-grid">
          <DetailPair label="University" value={academic.universityName} />
          <DetailPair label="Class roll no" value={academic.classRollNo} />
          <DetailPair label="Registration no" value={academic.regNo} />
          <DetailPair label="Department" value={academic.department} />
          <DetailPair label="Academic year" value={academic.academicYear} />
          <DetailPair label="Course duration" value={academic.courseDuration} />
          <DetailPair label="Admission year" value={academic.admissionYear} />
          <DetailPair label="Graduation year" value={academic.gradYear} />
          <DetailPair label="Advisor" value={academic.advisor} />
        </dl>
      </section>

      <FaceRegistration
        rollNo={rollNo}
        faceRegistered={faceRegistered}
        profilePicture={personal.profilePicture}
        faceRegisteredAt={personal.faceRegisteredAt}
        onRegistered={loadProfile}
      />

      <section className="profile-section profile-section-skills">
        <SkillsSection
          rollNo={rollNo}
          skills={skills}
          onUpdated={(updated) => {
            if (updated) {
              setProfile(updated);
              setSaveSuccess("Skills updated successfully.");
            }
          }}
        />
      </section>

      {editing && (
        <div
          className="modal-overlay"
          role="dialog"
          aria-modal="true"
          aria-labelledby="edit-personal-title"
          onClick={closeEditModal}
        >
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-card-header">
              <h3 id="edit-personal-title">Edit personal information</h3>
              <button
                type="button"
                className="modal-close"
                onClick={closeEditModal}
                aria-label="Close"
                disabled={saving}
              >
                <i className="fas fa-times" aria-hidden />
              </button>
            </div>

            {saveError && <div className="alert alert-danger">{saveError}</div>}

            <form onSubmit={handleSavePersonal}>
              <div className="modal-form-grid">
                <label className="field">
                  <span>Full name</span>
                  <input
                    type="text"
                    name="fullName"
                    value={form.fullName}
                    onChange={handleFormChange}
                    required
                  />
                </label>
                <label className="field">
                  <span>Email</span>
                  <input
                    type="email"
                    name="email"
                    value={form.email}
                    onChange={handleFormChange}
                  />
                </label>
                <label className="field">
                  <span>Contact</span>
                  <input
                    type="tel"
                    name="contactNumber"
                    value={form.contactNumber}
                    onChange={handleFormChange}
                  />
                </label>
                <label className="field">
                  <span>Date of birth</span>
                  <input
                    type="date"
                    name="dob"
                    value={form.dob}
                    onChange={handleFormChange}
                  />
                </label>
                <label className="field">
                  <span>Gender</span>
                  <select name="gender" value={form.gender} onChange={handleFormChange}>
                    <option value="">Select</option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                  </select>
                </label>
                <label className="field field-full">
                  <span>Address</span>
                  <textarea
                    name="address"
                    rows={3}
                    value={form.address}
                    onChange={handleFormChange}
                  />
                </label>
                <label className="field">
                  <span>LinkedIn</span>
                  <input
                    type="url"
                    name="linkedin"
                    value={form.linkedin}
                    onChange={handleFormChange}
                    placeholder="https://linkedin.com/in/..."
                  />
                </label>
                <label className="field">
                  <span>GitHub</span>
                  <input
                    type="url"
                    name="github"
                    value={form.github}
                    onChange={handleFormChange}
                    placeholder="https://github.com/..."
                  />
                </label>
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={closeEditModal}
                  disabled={saving}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-blue" disabled={saving}>
                  {saving ? (
                    <>
                      <i className="fas fa-spinner fa-spin" aria-hidden /> Saving...
                    </>
                  ) : (
                    <>
                      <i className="fas fa-save" aria-hidden /> Save changes
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
