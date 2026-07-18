const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

async function request(path, options = {}) {
  let response;

  try {
    response = await fetch(`${API_BASE}${path}`, {
      headers: {
        "Content-Type": "application/json",
        ...(options.headers || {}),
      },
      ...options,
    });
  } catch (error) {
    throw new Error(
      error?.message ? `Network error: ${error.message}` : "Network error",
    );
  }

  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (!response.ok) {
    const error = new Error(data?.message || data?.error || "Request failed");
    error.status = response.status;
    error.data = data;
    throw error;
  }

  return data;
}

export const api = {
  health: () => request("/health"),
  generateQr: () => request("/api/generate-qr"),
  validateSession: (sessionId) =>
    request("/api/validate-session", {
      method: "POST",
      body: JSON.stringify({ sessionId }),
    }),
  markAttendance: (payload) =>
    request("/api/attendance", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  attendanceByDate: (date) =>
    request(`/api/attendance/by-date?date=${encodeURIComponent(date)}`),
  attendanceDates: () => request("/api/attendance/dates"),
  studentsByRange: (min, max) =>
    request(`/api/students/by-attendance-range?min=${min}&max=${max}`),
  studentAttendance: (rollNo) =>
    request(`/api/students/${encodeURIComponent(rollNo)}/attendance`),
  studentProfile: (rollNo) =>
    request(`/api/students/profile?rollNo=${encodeURIComponent(rollNo)}`),
  updateStudentProfile: (rollNo, payload) =>
    request("/api/students/profile", {
      method: "PUT",
      body: JSON.stringify({ rollNo, ...payload }),
    }),
  createStudent: (payload) =>
    request("/api/admin/students", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  registerFace: (rollNo, payload) =>
    request("/api/students/face", {
      method: "PUT",
      body: JSON.stringify({ rollNo, ...payload }),
    }),
  faceStatus: (rollNo) =>
    request(`/api/students/face-status?rollNo=${encodeURIComponent(rollNo)}`),
  resetStudentFace: (rollNo) =>
    request(`/api/admin/students/${encodeURIComponent(rollNo)}/face-reset`, {
      method: "PUT",
    }),
  debugDistance: (lat, lng) =>
    request("/api/debug-distance", {
      method: "POST",
      body: JSON.stringify({ lat, lng }),
    }),
  getLocationSettings: () => request("/api/admin/location-settings"),
  updateLocationSettings: (payload) =>
    request("/api/admin/location-settings", {
      method: "PUT",
      body: JSON.stringify(payload),
    }),
};

export function getApiBase() {
  return API_BASE;
}

/** Backend returns QR paths like /qrcodes/qr_123.png — resolve against the API host. */
export function resolveApiAssetUrl(path) {
  if (!path) return "";
  if (
    path.startsWith("http://") ||
    path.startsWith("https://") ||
    path.startsWith("data:")
  ) {
    return path;
  }
  const base = API_BASE.replace(/\/$/, "");
  const normalized = path.startsWith("/") ? path : `/${path}`;
  return `${base}${normalized}`;
}
