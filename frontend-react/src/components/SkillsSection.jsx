/**
 * Student skills — categorized chips with edit modal
 */
import React, { useState } from "react";
import { api } from "../api";
import { EmptyState } from "./ui";
import {
  SKILL_CATEGORIES,
  formToSkills,
  hasAnySkills,
  skillsToForm,
} from "../utils/helpers";

function SkillChips({ items }) {
  if (!items?.length) {
    return <p className="skills-empty-inline">None added</p>;
  }

  return (
    <div className="chip-row">
      {items.map((item) => (
        <span className="chip" key={item}>
          {item}
        </span>
      ))}
    </div>
  );
}

export function SkillsSection({ rollNo, skills, onUpdated }) {
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState("");
  const [form, setForm] = useState(() => skillsToForm(skills));

  function openEdit() {
    setForm(skillsToForm(skills));
    setSaveError("");
    setEditing(true);
  }

  function closeEdit() {
    if (saving) return;
    setEditing(false);
    setSaveError("");
  }

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSave(event) {
    event.preventDefault();
    if (!rollNo?.trim()) return;

    setSaving(true);
    setSaveError("");

    try {
      const response = await api.updateStudentProfile(rollNo.trim(), {
        skills: formToSkills(form),
      });
      onUpdated?.(response?.data);
      setEditing(false);
    } catch (err) {
      setSaveError(err.message || "Could not save skills.");
    } finally {
      setSaving(false);
    }
  }

  const showCategories = hasAnySkills(skills);

  return (
    <>
      <div className="profile-section-header">
        <h3>
          <i className="fas fa-lightbulb" aria-hidden /> Skills
        </h3>
        <button type="button" className="btn btn-outline btn-sm" onClick={openEdit}>
          <i className="fas fa-edit" aria-hidden /> Edit
        </button>
      </div>

      {showCategories ? (
        <div className="skills-categories">
          {SKILL_CATEGORIES.map(({ key, label }) => {
            const items = skills?.[key] || [];
            if (!items.length) return null;

            return (
              <div className="skill-category" key={key}>
                <h4>{label}</h4>
                <SkillChips items={items} />
              </div>
            );
          })}
        </div>
      ) : (
        <EmptyState text="No skills recorded yet. Click Edit to add your skills." />
      )}

      {editing && (
        <div
          className="modal-overlay"
          role="dialog"
          aria-modal="true"
          aria-labelledby="edit-skills-title"
          onClick={closeEdit}
        >
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-card-header">
              <h3 id="edit-skills-title">Edit skills</h3>
              <button
                type="button"
                className="modal-close"
                onClick={closeEdit}
                aria-label="Close"
                disabled={saving}
              >
                <i className="fas fa-times" aria-hidden />
              </button>
            </div>

            <p className="skills-edit-hint">
              Enter skills separated by commas (e.g. Java, Spring Boot, Teamwork).
            </p>

            {saveError && <div className="alert alert-danger">{saveError}</div>}

            <form onSubmit={handleSave}>
              <div className="skills-edit-form">
                {SKILL_CATEGORIES.map(({ key, label }) => (
                  <label className="field" key={key}>
                    <span>{label}</span>
                    <textarea
                      name={key}
                      rows={2}
                      value={form[key]}
                      onChange={handleChange}
                      placeholder="e.g. Java, JavaScript"
                    />
                  </label>
                ))}
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={closeEdit}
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
                      <i className="fas fa-save" aria-hidden /> Save skills
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
