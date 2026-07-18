/**
 * AdminDashboard — white card layout matching admin-dashboard.html
 */
import React, { useEffect, useMemo, useState } from "react";
import { api, resolveApiAssetUrl } from "../api";
import { ResultsTable, EmptyState } from "./ui";
import {
  attendanceRecordsFromDetail,
  downloadCsv,
} from "../utils/helpers";
import { AdminFaceManagement } from "./AdminFaceManagement";

const ADMIN_TOKEN = "Hello@123";

const DASHBOARD_TABS = {
  qrCode: "qr-code",
  percentage: "percentage",
  studentSearch: "student-search",
  addStudent: "add-student",
  faceManagement: "face-management",
  byDate: "by-date",
  location: "location",
};

const TAB_ITEMS = [
  { id: DASHBOARD_TABS.qrCode, label: "Admin QR Code" },
  { id: DASHBOARD_TABS.percentage, label: "Filter by Percentage" },
  { id: DASHBOARD_TABS.studentSearch, label: "Search Student" },
  { id: DASHBOARD_TABS.addStudent, label: "Add Student" },
  { id: DASHBOARD_TABS.faceManagement, label: "Face Management" },
  { id: DASHBOARD_TABS.byDate, label: "View by Date" },
  { id: DASHBOARD_TABS.location, label: "College Location" },
];

/** Backend sends expiresIn in milliseconds (default 90000 = 90s). */
function QrExpiryLabel({ expiresInMs }) {
  const [remainingMs, setRemainingMs] = useState(expiresInMs);

  useEffect(() => {
    setRemainingMs(expiresInMs);
    if (!expiresInMs || expiresInMs <= 0) return undefined;

    const interval = setInterval(() => {
      setRemainingMs((prev) => {
        if (prev <= 1000) {
          clearInterval(interval);
          return 0;
        }
        return prev - 1000;
      });
    }, 1000);

    return () => clearInterval(interval);
  }, [expiresInMs]);

  if (!expiresInMs) return <>—</>;

  const minutes = Math.floor(remainingMs / 60000);
  const seconds = Math.floor((remainingMs % 60000) / 1000);
  if (remainingMs <= 0) return <>Expired</>;
  return (
    <>
      {minutes}m {seconds}s
    </>
  );
}

export function AdminDashboard({
  adminToken,
  onRequireLogin,
  onLogout,
}) {
  const [qrResult, setQrResult] = useState(null);
  const [qrLoading, setQrLoading] = useState(false);
  const [qrError, setQrError] = useState("");

  const [sessionId, setSessionId] = useState("");
  const [sessionValidation, setSessionValidation] = useState(null);
  const [sessionLoading, setSessionLoading] = useState(false);

  const [rangeMin, setRangeMin] = useState("0");
  const [rangeMax, setRangeMax] = useState("100");
  const [rangeLoading, setRangeLoading] = useState(false);
  const [rangeError, setRangeError] = useState("");
  const [rangeRows, setRangeRows] = useState([]);

  const [attendanceRollNo, setAttendanceRollNo] = useState("");
  const [attendanceLoading, setAttendanceLoading] = useState(false);
  const [attendanceError, setAttendanceError] = useState("");
  const [attendanceDetail, setAttendanceDetail] = useState(null);
  const [faceStatus, setFaceStatus] = useState(null);
  const [faceResetLoading, setFaceResetLoading] = useState(false);
  const [faceResetMessage, setFaceResetMessage] = useState("");

  const [addRollNo, setAddRollNo] = useState("");
  const [addName, setAddName] = useState("");
  const [addSection, setAddSection] = useState("");
  const [addClassRollNo, setAddClassRollNo] = useState("");
  const [addEmail, setAddEmail] = useState("");
  const [addDepartment, setAddDepartment] = useState("");
  const [addStudentLoading, setAddStudentLoading] = useState(false);
  const [addStudentError, setAddStudentError] = useState("");
  const [addStudentSuccess, setAddStudentSuccess] = useState("");

  const [date, setDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [dateLoading, setDateLoading] = useState(false);
  const [dateError, setDateError] = useState("");
  const [dateRows, setDateRows] = useState([]);
  const [activeTab, setActiveTab] = useState(DASHBOARD_TABS.qrCode);
  const [summaryDate, setSummaryDate] = useState(null);

  const [collegeLat, setCollegeLat] = useState("");
  const [collegeLng, setCollegeLng] = useState("");
  const [maxDistanceMeters, setMaxDistanceMeters] = useState("");
  const [locationLoading, setLocationLoading] = useState(false);
  const [locationSaving, setLocationSaving] = useState(false);
  const [locationError, setLocationError] = useState("");
  const [locationSuccess, setLocationSuccess] = useState("");

  useEffect(() => {
    if (adminToken !== ADMIN_TOKEN) {
      onRequireLogin();
    }
  }, [adminToken, onRequireLogin]);

  useEffect(() => {
    if (adminToken === ADMIN_TOKEN) {
      setActiveTab(DASHBOARD_TABS.qrCode);
    }
  }, [adminToken]);

  useEffect(() => {
    if (adminToken !== ADMIN_TOKEN || activeTab !== DASHBOARD_TABS.location) {
      return;
    }

    let cancelled = false;

    async function loadLocationSettings() {
      setLocationLoading(true);
      setLocationError("");
      setLocationSuccess("");
      try {
        const response = await api.getLocationSettings();
        const data = response?.data;
        if (!cancelled && data) {
          setCollegeLat(String(data.latitude ?? ""));
          setCollegeLng(String(data.longitude ?? ""));
          setMaxDistanceMeters(String(data.maxDistanceMeters ?? ""));
        }
      } catch (error) {
        if (!cancelled) {
          setLocationError(error.message || "Could not load location settings.");
        }
      } finally {
        if (!cancelled) {
          setLocationLoading(false);
        }
      }
    }

    loadLocationSettings();
    return () => {
      cancelled = true;
    };
  }, [adminToken, activeTab]);

  async function generateQr() {
    setQrLoading(true);
    setQrError("");
    try {
      const response = await api.generateQr();
      if (response?.status !== "success" || !response?.qrImage) {
        throw new Error(response?.message || "Invalid response from server");
      }
      setQrResult(response);
      setSessionId(response?.sessionId || "");
      setSessionValidation(null);
    } catch (error) {
      setQrResult(null);
      setQrError(error.message);
    } finally {
      setQrLoading(false);
    }
  }

  async function validateSession() {
    if (!sessionId.trim()) {
      setSessionValidation({
        valid: false,
        message: "Enter a session ID first.",
      });
      return;
    }

    setSessionLoading(true);
    try {
      const response = await api.validateSession(sessionId.trim());
      setSessionValidation(response);
    } catch (error) {
      setSessionValidation({ valid: false, message: error.message });
    } finally {
      setSessionLoading(false);
    }
  }

  async function loadRange() {
    setRangeLoading(true);
    setRangeError("");
    try {
      const response = await api.studentsByRange(rangeMin, rangeMax);
      setRangeRows(response?.data || []);
    } catch (error) {
      setRangeRows([]);
      setRangeError(error.message);
    } finally {
      setRangeLoading(false);
    }
  }

  async function loadStudentAttendance() {
    if (!attendanceRollNo.trim()) {
      setAttendanceError("Enter a roll number first.");
      return;
    }

    setAttendanceLoading(true);
    setAttendanceError("");
    setFaceResetMessage("");
    try {
      const [attendanceResponse, faceResponse] = await Promise.all([
        api.studentAttendance(attendanceRollNo.trim()),
        api.faceStatus(attendanceRollNo.trim()).catch(() => null),
      ]);
      setAttendanceDetail(attendanceResponse?.data ?? null);
      setFaceStatus(faceResponse?.data ?? null);
    } catch (error) {
      setAttendanceDetail(null);
      setFaceStatus(null);
      setAttendanceError(error.message);
    } finally {
      setAttendanceLoading(false);
    }
  }

  async function resetStudentFace() {
    if (!attendanceRollNo.trim()) return;

    const confirmed = window.confirm(
      `Reset face registration for ${attendanceRollNo.trim()}? The student will need to register again.`,
    );
    if (!confirmed) return;

    setFaceResetLoading(true);
    setFaceResetMessage("");
    setAttendanceError("");
    try {
      const response = await api.resetStudentFace(attendanceRollNo.trim());
      setFaceStatus(response?.data ?? { faceRegistered: false });
      setFaceResetMessage(response?.message || "Face registration reset.");
    } catch (error) {
      console.error("Reset student face failed", error);
      setAttendanceError(
        error?.data?.message || error?.message || "Could not reset face registration.",
      );
    } finally {
      setFaceResetLoading(false);
    }
  }

  async function createStudent() {
    const rollNo = addRollNo.trim();
    const name = addName.trim();
    if (!rollNo || !name) {
      setAddStudentError("Roll number and student name are required.");
      setAddStudentSuccess("");
      return;
    }

    setAddStudentLoading(true);
    setAddStudentError("");
    setAddStudentSuccess("");

    try {
      const payload = {
        rollNo,
        name,
        section: addSection.trim(),
        classRollNo: addClassRollNo.trim(),
        email: addEmail.trim(),
        department: addDepartment.trim(),
      };
      const response = await api.createStudent(payload);
      setAddStudentSuccess(response?.message || "Student added successfully.");
      setAddRollNo("");
      setAddName("");
      setAddSection("");
      setAddClassRollNo("");
      setAddEmail("");
      setAddDepartment("");
    } catch (error) {
      console.error("Create student failed", error);
      setAddStudentError(
        error?.data?.message || error?.message || "Could not create student.",
      );
    } finally {
      setAddStudentLoading(false);
    }
  }

  async function saveLocationSettings() {
    const latitude = Number(collegeLat);
    const longitude = Number(collegeLng);
    const maxDistance = Number(maxDistanceMeters);

    if (
      collegeLat.trim() === "" ||
      collegeLng.trim() === "" ||
      maxDistanceMeters.trim() === ""
    ) {
      setLocationError("Please fill in latitude, longitude, and maximum distance.");
      setLocationSuccess("");
      return;
    }

    if (Number.isNaN(latitude) || Number.isNaN(longitude) || Number.isNaN(maxDistance)) {
      setLocationError("All values must be valid numbers.");
      setLocationSuccess("");
      return;
    }

    setLocationSaving(true);
    setLocationError("");
    setLocationSuccess("");
    try {
      const response = await api.updateLocationSettings({
        latitude,
        longitude,
        maxDistanceMeters: maxDistance,
      });
      const data = response?.data;
      if (data) {
        setCollegeLat(String(data.latitude ?? latitude));
        setCollegeLng(String(data.longitude ?? longitude));
        setMaxDistanceMeters(String(data.maxDistanceMeters ?? maxDistance));
      }
      setLocationSuccess(
        response?.message || "College location settings saved.",
      );
    } catch (error) {
      setLocationError(error.message || "Could not save location settings.");
    } finally {
      setLocationSaving(false);
    }
  }

  async function loadDateRows() {
    setDateLoading(true);
    setDateError("");
    try {
      const response = await api.attendanceByDate(date);
      setDateRows(response?.data || []);
      setSummaryDate(date);
    } catch (error) {
      setDateRows([]);
      setDateError(error.message);
    } finally {
      setDateLoading(false);
    }
  }

  const attendanceRecords = useMemo(
    () => attendanceRecordsFromDetail(attendanceDetail),
    [attendanceDetail],
  );

  const attendanceSummary = useMemo(() => {
    const detail = attendanceDetail?.data ?? attendanceDetail;
    if (detail?.attendancePercentage == null && attendanceRecords.length) {
      const present = attendanceRecords.filter(
        (r) => (r.status || "").toLowerCase() === "present",
      ).length;
      const total = attendanceRecords.length;
      const pct = total ? Math.round((present / total) * 100) : 0;
      return `Attendance: ${pct}% (${present}/${total})`;
    }
    if (detail?.attendancePercentage != null) {
      const present = detail.presentDays ?? "—";
      const total = detail.totalClasses ?? "—";
      return `Attendance: ${detail.attendancePercentage}% (${present}/${total})`;
    }
    return null;
  }, [attendanceDetail, attendanceRecords]);

  if (adminToken !== ADMIN_TOKEN) {
    return (
      <div className="auth-page">
        <div className="auth-card">
          <div className="auth-card-header">
            <h1>Admin login required</h1>
            <p>Sign in to access the dashboard.</p>
          </div>
          <button
            type="button"
            className="btn btn-indigo btn-block"
            onClick={onRequireLogin}
          >
            Go to login
          </button>
        </div>
      </div>
    );
  }

  return (
    <section className="admin-dashboard">
      <div className="dashboard-card">
        <div className="dashboard-header">
          <h1>Admin Attendance Dashboard</h1>
          <button type="button" className="btn btn-gray" onClick={onLogout}>
            <i className="fas fa-sign-out-alt" aria-hidden /> Logout
          </button>
        </div>

        <nav className="dashboard-tabs" aria-label="Admin dashboard sections">
          {TAB_ITEMS.map((tab) => (
            <button
              key={tab.id}
              type="button"
              className={`dashboard-tab ${activeTab === tab.id ? "active" : ""}`}
              onClick={() => setActiveTab(tab.id)}
              aria-selected={activeTab === tab.id}
              role="tab"
            >
              {tab.label}
            </button>
          ))}
        </nav>

        {activeTab === DASHBOARD_TABS.qrCode && (
          <div
            className="dashboard-tab-panel dashboard-section qr-tab-panel"
            role="tabpanel"
          >
            <h2>Admin QR Generator</h2>
            <p
              style={{
                color: "var(--gray-500)",
                marginTop: 0,
                fontSize: "0.9rem",
              }}
            >
              Generate a classroom QR code for students to scan. Display this on
              the projector during class.
            </p>

            <div className="qr-generator-inner">
              {qrResult?.qrImage ? (
                <div className="qr-image-wrap">
                  <img
                    src={`${resolveApiAssetUrl(qrResult.qrImage)}?t=${qrResult.sessionId || Date.now()}`}
                    alt="Generated QR code"
                    onError={() =>
                      setQrError(
                        "QR image could not be loaded. Check that the backend is running.",
                      )
                    }
                  />
                </div>
              ) : (
                <div className="qr-placeholder">
                  Generate a QR code to display in class
                </div>
              )}
              {qrError && <div className="alert alert-danger">{qrError}</div>}
              {qrResult && (
                <div className="qr-meta">
                  Session ID: <span className="mono">{qrResult.sessionId}</span>
                  <br />
                  Expires in:{" "}
                  <QrExpiryLabel
                    expiresInMs={Number(qrResult.expiresIn) || 0}
                  />
                </div>
              )}
              <button
                type="button"
                className="btn btn-blue btn-block"
                onClick={generateQr}
                disabled={qrLoading}
              >
                <i className="fas fa-qrcode" aria-hidden />{" "}
                {qrLoading ? "Generating..." : "Generate QR Code"}
              </button>
              <div className="search-row" style={{ marginTop: 16 }}>
                <input
                  type="text"
                  value={sessionId}
                  onChange={(e) => setSessionId(e.target.value)}
                  placeholder="Session ID to validate"
                />
                <button
                  type="button"
                  className="btn btn-blue"
                  onClick={validateSession}
                  disabled={sessionLoading}
                >
                  {sessionLoading ? "..." : "Validate"}
                </button>
              </div>
              {sessionValidation && (
                <p
                  className={
                    sessionValidation.valid
                      ? "validation-msg success"
                      : "validation-msg error"
                  }
                >
                  {sessionValidation.message ||
                    (sessionValidation.valid
                      ? "Valid session"
                      : "Invalid session")}
                </p>
              )}
            </div>
          </div>
        )}

        {activeTab === DASHBOARD_TABS.percentage && (
          <div className="dashboard-tab-panel dashboard-section" role="tabpanel">
            <h2>Filter Students by Attendance Percentage</h2>
            <div className="search-row">
              <input
                type="number"
                className="range-input"
                min="0"
                max="100"
                value={rangeMin}
                onChange={(e) => setRangeMin(e.target.value)}
                placeholder="Min %"
              />
              <span>to</span>
              <input
                type="number"
                className="range-input"
                min="0"
                max="100"
                value={rangeMax}
                onChange={(e) => setRangeMax(e.target.value)}
                placeholder="Max %"
              />
              <button
                type="button"
                className="btn btn-blue"
                onClick={loadRange}
                disabled={rangeLoading}
              >
                {rangeLoading ? "Searching..." : "Search"}
              </button>
            </div>
            {rangeError && (
              <div className="alert alert-danger">{rangeError}</div>
            )}
            {rangeRows.length > 0 && (
              <div className="section-head-row">
                <span className="badge-pill">{rangeRows.length} students</span>
                <button
                  type="button"
                  className="btn btn-green"
                  onClick={() => downloadCsv(rangeRows, "attendance-range.csv")}
                >
                  Download CSV
                </button>
              </div>
            )}
            <ResultsTable
              rows={rangeRows}
              columns={[
                ["universityRollNo", "Roll No"],
                ["name", "Name"],
                ["section", "Section"],
                ["attendancePercentage", "Attendance %"],
                ["presentDays", "Present/Total"],
              ]}
            />
            {!rangeLoading && rangeRows.length === 0 && !rangeError && (
              <EmptyState text="Set a percentage range and click Search." />
            )}
          </div>
        )}

        {activeTab === DASHBOARD_TABS.studentSearch && (
          <div className="dashboard-tab-panel dashboard-section" role="tabpanel">
            <h2>Search Student Attendance</h2>
            <div className="search-row">
              <input
                type="text"
                value={attendanceRollNo}
                onChange={(e) => setAttendanceRollNo(e.target.value)}
                placeholder="Enter University Roll No"
                onKeyDown={(e) => e.key === "Enter" && loadStudentAttendance()}
              />
              <button
                type="button"
                className="btn btn-blue"
                onClick={loadStudentAttendance}
                disabled={attendanceLoading}
              >
                {attendanceLoading ? "Searching..." : "Search"}
              </button>
            </div>
            {attendanceError && (
              <div className="alert alert-danger">{attendanceError}</div>
            )}

            {faceResetMessage && (
              <div className="alert alert-success">{faceResetMessage}</div>
            )}

            {attendanceDetail ? (
              <>
                <div className="section-head-row">
                  <h2 style={{ margin: 0 }}>Student Attendance Records</h2>
                  {attendanceSummary && (
                    <span className="badge-pill">{attendanceSummary}</span>
                  )}
                </div>

                {faceStatus && (
                  <div className="admin-face-status-panel">
                    <p>
                      <strong>Face registration:</strong>{" "}
                      {faceStatus.faceRegistered ? (
                        <span className="badge badge-green">Registered & locked</span>
                      ) : (
                        <span className="badge badge-amber">Not registered</span>
                      )}
                    </p>
                    {faceStatus.faceRegistered && (
                      <button
                        type="button"
                        className="btn btn-red btn-sm"
                        onClick={resetStudentFace}
                        disabled={faceResetLoading}
                      >
                        {faceResetLoading ? "Resetting..." : "Reset face registration"}
                      </button>
                    )}
                  </div>
                )}

                <ResultsTable
                  rows={attendanceRecords}
                  columns={[
                    ["date", "Date"],
                    ["time", "Time"],
                    ["status", "Status"],
                    ["distanceFromClass", "Distance"],
                  ]}
                />
              </>
            ) : (
              !attendanceLoading &&
              !attendanceError && (
                <EmptyState text="Enter a roll number and click Search." />
              )
            )}
          </div>
        )}

        {activeTab === DASHBOARD_TABS.addStudent && (
          <div className="dashboard-tab-panel dashboard-section" role="tabpanel">
            <h2>Add New Student</h2>
            <p style={{ color: "var(--gray-500)", marginTop: 0, fontSize: "0.9rem" }}>
              Create a new student account and profile. Fill the required fields and click Save.
            </p>
            <div className="modal-form-grid" style={{ maxWidth: 560 }}>
              <label className="field">
                <span>University Roll No *</span>
                <input
                  type="text"
                  value={addRollNo}
                  onChange={(e) => setAddRollNo(e.target.value)}
                  placeholder="e.g. CSE-006"
                />
              </label>
              <label className="field">
                <span>Student Name *</span>
                <input
                  type="text"
                  value={addName}
                  onChange={(e) => setAddName(e.target.value)}
                  placeholder="Full name"
                />
              </label>
              <label className="field">
                <span>Section</span>
                <input
                  type="text"
                  value={addSection}
                  onChange={(e) => setAddSection(e.target.value)}
                  placeholder="e.g. A"
                />
              </label>
              <label className="field">
                <span>Class Roll No</span>
                <input
                  type="text"
                  value={addClassRollNo}
                  onChange={(e) => setAddClassRollNo(e.target.value)}
                  placeholder="e.g. 6"
                />
              </label>
              <label className="field field-full">
                <span>Email</span>
                <input
                  type="email"
                  value={addEmail}
                  onChange={(e) => setAddEmail(e.target.value)}
                  placeholder="student@example.com"
                />
              </label>
              <label className="field field-full">
                <span>Department</span>
                <input
                  type="text"
                  value={addDepartment}
                  onChange={(e) => setAddDepartment(e.target.value)}
                  placeholder="e.g. Computer Science"
                />
              </label>
            </div>
            {addStudentError && (
              <div className="alert alert-danger">{addStudentError}</div>
            )}
            {addStudentSuccess && (
              <div className="alert alert-success">{addStudentSuccess}</div>
            )}
            <button
              type="button"
              className="btn btn-blue"
              onClick={createStudent}
              disabled={addStudentLoading}
            >
              {addStudentLoading ? "Saving..." : "Save Student"}
            </button>
          </div>
        )}

        {activeTab === DASHBOARD_TABS.faceManagement && <AdminFaceManagement />}

        {activeTab === DASHBOARD_TABS.byDate && (
          <div className="dashboard-tab-panel dashboard-section" role="tabpanel">
            <h2>View Attendance by Date</h2>
            <p style={{ color: "var(--gray-500)", marginTop: 0, fontSize: "0.9rem" }}>
              Pick a date and load records. Results appear below.
            </p>
            <div className="search-row">
              <input
                type="date"
                value={date}
                onChange={(e) => {
                  setDate(e.target.value);
                  setSummaryDate(null);
                  setDateRows([]);
                  setDateError("");
                }}
              />
              <button
                type="button"
                className="btn btn-blue"
                onClick={loadDateRows}
                disabled={dateLoading}
              >
                {dateLoading ? "Loading..." : "View Attendance"}
              </button>
            </div>
            {dateError && <div className="alert alert-danger">{dateError}</div>}

            {summaryDate && !dateLoading && !dateError && (
              <>
                <div className="section-head-row" style={{ marginTop: 20 }}>
                  <h2 style={{ margin: 0 }}>
                    Attendance for {summaryDate}
                  </h2>
                  {dateRows.length > 0 && (
                    <span className="badge-pill green">
                      {dateRows.length} students present
                    </span>
                  )}
                </div>

                {dateRows.length > 0 ? (
                  <>
                    <ResultsTable
                      rows={dateRows}
                      columns={[
                        ["universityRollNo", "Roll No"],
                        ["name", "Name"],
                        ["section", "Section"],
                        ["time", "Time"],
                        ["distance", "Distance"],
                      ]}
                    />
                    <button
                      type="button"
                      className="btn btn-green"
                      style={{ marginTop: 12 }}
                      onClick={() =>
                        downloadCsv(
                          dateRows,
                          `attendance-${summaryDate || date}.csv`,
                        )
                      }
                    >
                      Download CSV
                    </button>
                  </>
                ) : (
                  <EmptyState text="No attendance records for this date." />
                )}
              </>
            )}

            {!summaryDate && !dateLoading && !dateError && (
              <EmptyState text="Select a date and click View Attendance." />
            )}
          </div>
        )}

        {activeTab === DASHBOARD_TABS.location && (
          <div className="dashboard-tab-panel dashboard-section" role="tabpanel">
            <h2>College Location Settings</h2>
            <p style={{ color: "var(--gray-500)", marginTop: 0, fontSize: "0.9rem" }}>
              Set the college coordinates and the maximum distance (in meters) a
              student can be from campus to be marked present when scanning the QR
              code. Get coordinates from Google Maps (right-click the building).
            </p>

            {locationLoading ? (
              <EmptyState text="Loading current settings..." />
            ) : (
              <div className="modal-form-grid" style={{ maxWidth: 520 }}>
                <label className="field">
                  <span>Latitude</span>
                  <input
                    type="number"
                    step="any"
                    value={collegeLat}
                    onChange={(e) => setCollegeLat(e.target.value)}
                    placeholder="e.g. 18.589128"
                  />
                </label>
                <label className="field">
                  <span>Longitude</span>
                  <input
                    type="number"
                    step="any"
                    value={collegeLng}
                    onChange={(e) => setCollegeLng(e.target.value)}
                    placeholder="e.g. 73.705676"
                  />
                </label>
                <label className="field field-full">
                  <span>Maximum distance (meters)</span>
                  <input
                    type="number"
                    min="1"
                    step="1"
                    value={maxDistanceMeters}
                    onChange={(e) => setMaxDistanceMeters(e.target.value)}
                    placeholder="e.g. 100"
                  />
                </label>
              </div>
            )}

            {locationError && (
              <div className="alert alert-danger" style={{ marginTop: 12 }}>
                {locationError}
              </div>
            )}
            {locationSuccess && (
              <div className="alert alert-success" style={{ marginTop: 12 }}>
                {locationSuccess}
              </div>
            )}

            {!locationLoading && (
              <button
                type="button"
                className="btn btn-blue"
                style={{ marginTop: 16 }}
                onClick={saveLocationSettings}
                disabled={locationSaving}
              >
                {locationSaving ? "Saving..." : "Save settings"}
              </button>
            )}
          </div>
        )}
      </div>
    </section>
  );
}
