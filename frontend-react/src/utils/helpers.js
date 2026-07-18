/**
 * Utility helper functions
 */

export function formatCell(value) {
  if (value === null || value === undefined || value === "") return "-";
  if (typeof value === "boolean") return value ? "Yes" : "No";
  if (Array.isArray(value)) return value.join(", ");
  if (typeof value === "object") return JSON.stringify(value);
  return String(value);
}

export const SKILL_CATEGORIES = [
  { key: "programming", label: "Programming" },
  { key: "tools", label: "Tools & frameworks" },
  { key: "domains", label: "Domains" },
  { key: "softSkills", label: "Soft skills" },
];

export function parseSkillInput(value) {
  if (!value || typeof value !== "string") return [];
  return Array.from(
    new Set(
      value
        .split(/[,;\n]+/)
        .map((item) => item.trim())
        .filter(Boolean),
    ),
  );
}

export function skillsListToInput(list) {
  if (!Array.isArray(list) || !list.length) return "";
  return list.join(", ");
}

export function skillsToForm(skills = {}) {
  return SKILL_CATEGORIES.reduce((form, { key }) => {
    form[key] = skillsListToInput(skills[key]);
    return form;
  }, {});
}

export function formToSkills(form) {
  return SKILL_CATEGORIES.reduce((skills, { key }) => {
    skills[key] = parseSkillInput(form[key]);
    return skills;
  }, {});
}

export function collectProfileSkills(profile) {
  if (!profile?.skills) return [];

  const sections = [
    ...(profile.skills.programming || []),
    ...(profile.skills.tools || []),
    ...(profile.skills.domains || []),
    ...(profile.skills.softSkills || []),
  ];

  return Array.from(new Set(sections.filter(Boolean)));
}

export function hasAnySkills(skills) {
  if (!skills) return false;
  return SKILL_CATEGORIES.some(({ key }) => (skills[key] || []).length > 0);
}

export function attendanceRecordsFromDetail(detail) {
  if (!detail) return [];
  const payload = detail.data ?? detail;
  return payload.attendance || payload.attendanceRecords || [];
}

export function dbStateLabel(state) {
  const labels = {
    0: "Disconnected",
    1: "Connected",
    2: "Connecting",
    3: "Disconnecting",
  };

  return labels[state] || String(state);
}

export function formatUptime(seconds) {
  const totalSeconds = Math.max(0, Number(seconds) || 0);
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const roundedSeconds = Math.floor(totalSeconds % 60);

  if (hours > 0) {
    return `${hours}h ${minutes}m`;
  }

  if (minutes > 0) {
    return `${minutes}m ${roundedSeconds}s`;
  }

  return `${roundedSeconds}s`;
}

export function downloadCsv(rows, filename) {
  if (!rows.length) return;

  const keys = Object.keys(rows[0]);
  const csv = [keys.join(",")]
    .concat(
      rows.map((row) =>
        keys.map((key) => JSON.stringify(row[key] ?? "")).join(","),
      ),
    )
    .join("\n");

  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
}

export function extractSessionId(data) {
  try {
    const url = new URL(data);
    const payload = url.searchParams.get("data");
    if (payload) {
      const parsed = JSON.parse(decodeURIComponent(payload));
      return parsed.sessionId || parsed.session_id || "";
    }
  } catch {
    // ignore URL parse errors and fall back to JSON or query parsing
  }

  try {
    const parsed = JSON.parse(data);
    return parsed.sessionId || parsed.session_id || "";
  } catch {
    return data.includes("sessionId=")
      ? new URLSearchParams(data.split("?")[1] || "").get("sessionId") || ""
      : "";
  }
}
