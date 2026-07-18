/**
 * StudentScanner — QR scan, face verification, and mark attendance
 */
import React, { useEffect, useRef, useState } from "react";
import jsQR from "jsqr";
import { api } from "../api";
import { extractSessionId } from "../utils/helpers";
import {
  averageDescriptors,
  captureFrameAsDataUrl,
  compareDescriptors,
  detectFaceDescriptor,
  drawFaceOverlay,
  loadFaceModels,
} from "../utils/faceRecognition";

const PHASE = {
  QR: "qr",
  FACE: "face",
};

function useDeviceFingerprint() {
  const [fingerprint, setFingerprint] = useState("");

  useEffect(() => {
    const stored = window.localStorage.getItem("deviceFingerprint");
    if (stored) {
      setFingerprint(stored);
      return;
    }

    const generated =
      window.crypto?.randomUUID?.() ||
      `device-${Date.now()}-${Math.random().toString(16).slice(2)}`;

    window.localStorage.setItem("deviceFingerprint", generated);
    setFingerprint(generated);
  }, []);

  return fingerprint;
}

function formatTime(timestamp) {
  if (!timestamp) return new Date().toLocaleTimeString();
  const parsed = new Date(timestamp);
  return Number.isNaN(parsed.getTime())
    ? String(timestamp)
    : parsed.toLocaleTimeString();
}

export function StudentScanner({
  embedded = false,
  onLogout,
  onAttendanceMarked,
  onViewHistory,
}) {
  const [rollNo] = useState(
    () => window.localStorage.getItem("studentRollNo") || "",
  );
  const [phase, setPhase] = useState(PHASE.FACE);
  const [status, setStatus] = useState("Ready to verify face");
  const [error, setError] = useState("");
  const [scanning, setScanning] = useState(false);
  const [loading, setLoading] = useState(false);
  const [markResult, setMarkResult] = useState(null);
  const [libReady] = useState(() => typeof jsQR === "function");
  const [faceModelsReady, setFaceModelsReady] = useState(false);
  const [faceRegistered, setFaceRegistered] = useState(null);
  const [faceDescriptor, setFaceDescriptor] = useState(null);
  const [attendancePhoto, setAttendancePhoto] = useState(null);
  const [faceVerified, setFaceVerified] = useState(false);
  const [pendingSessionId, setPendingSessionId] = useState("");

  const videoRef = useRef(null);
  const canvasRef = useRef(null);
  const overlayRef = useRef(null);
  const streamRef = useRef(null);
  const intervalRef = useRef(null);
  const fingerprint = useDeviceFingerprint();

  useEffect(() => {
    loadFaceModels()
      .then(() => setFaceModelsReady(true))
      .catch(() => setFaceModelsReady(false));

    if (rollNo.trim()) {
      api
        .faceStatus(rollNo.trim())
        .then((response) => setFaceRegistered(Boolean(response?.data?.faceRegistered)))
        .catch(() => setFaceRegistered(false));
    }

    return () => stopCamera();
  }, [rollNo]);

  useEffect(() => {
    if (phase !== PHASE.FACE || !scanning || !overlayRef.current || !videoRef.current) {
      return undefined;
    }

    let active = true;
    const tick = async () => {
      if (!active || !overlayRef.current || !videoRef.current) return;
      await drawFaceOverlay(overlayRef.current, videoRef.current);
      if (active) window.requestAnimationFrame(tick);
    };

    const frameId = window.requestAnimationFrame(tick);
    return () => {
      active = false;
      window.cancelAnimationFrame(frameId);
    };
  }, [phase, scanning]);

  function stopCamera() {
    clearInterval(intervalRef.current);
    intervalRef.current = null;

    if (streamRef.current) {
      streamRef.current.getTracks().forEach((track) => track.stop());
      streamRef.current = null;
    }

    if (videoRef.current) {
      videoRef.current.srcObject = null;
    }

    setScanning(false);
    setStatus("Camera idle");
  }

  async function startQrScanner() {
    if (!rollNo.trim()) {
      setError("Enter your roll number on the student login page first.");
      return;
    }

    if (faceRegistered === false) {
      setError("Register your face in the My Profile tab before marking attendance.");
      return;
    }

    if (!faceVerified || !faceDescriptor || !attendancePhoto) {
      setError("Verify your face first before scanning the QR code.");
      return;
    }

    if (!navigator.mediaDevices?.getUserMedia) {
      setError("Camera access is not available in this browser.");
      return;
    }

    setPhase(PHASE.QR);
    setError("");
    setPendingSessionId("");
    setStatus("Starting camera...");

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: { ideal: "environment" } },
        audio: false,
      });

      streamRef.current = stream;
      videoRef.current.srcObject = stream;
      await videoRef.current.play();
      setScanning(true);
      setStatus("Scanning for QR codes...");

      clearInterval(intervalRef.current);
      intervalRef.current = setInterval(scanQrFrame, 300);
    } catch (exception) {
      setError(`Camera error: ${exception.message}`);
      setStatus("Camera idle");
      stopCamera();
    }
  }

  async function scanQrFrame() {
    if (!videoRef.current || !canvasRef.current) return;
    if (videoRef.current.readyState !== videoRef.current.HAVE_ENOUGH_DATA) return;
    if (!videoRef.current.videoWidth || !videoRef.current.videoHeight) return;

    const canvas = canvasRef.current;
    const context = canvas?.getContext?.("2d");
    if (!context) return;

    canvas.width = videoRef.current.videoWidth;
    canvas.height = videoRef.current.videoHeight;
    context.drawImage(videoRef.current, 0, 0, canvas.width, canvas.height);

    const imageData = context.getImageData(0, 0, canvas.width, canvas.height);
    const code = jsQR(imageData.data, imageData.width, imageData.height, {
      inversionAttempts: "dontInvert",
    });

    if (code?.data) {
      await handleQrData(code.data);
    }
  }

  async function handleQrData(data) {
    clearInterval(intervalRef.current);
    intervalRef.current = null;

    const sessionId = extractSessionId(data);
    if (!sessionId) {
      setError("QR code does not contain a session ID.");
      setScanning(false);
      return;
    }

    stopCamera();
    setPendingSessionId(sessionId);
    setError("");
    setStatus("QR scanned. Marking attendance...");
    await markAttendanceWithVerifiedFace(sessionId);
  }

  async function startFaceVerification() {
    if (!rollNo.trim()) {
      setError("Enter your roll number on the student login page first.");
      return;
    }

    if (faceRegistered === false) {
      setError("Register your face in the My Profile tab before marking attendance.");
      return;
    }

    if (!faceModelsReady) {
      setError("Face recognition models are still loading. Please wait and try again.");
      return;
    }

    if (!navigator.mediaDevices?.getUserMedia) {
      setError("Camera access is not available in this browser.");
      return;
    }

    setPhase(PHASE.FACE);
    setError("");
    setStatus("Starting front camera for face verification...");
    setPendingSessionId("");
    setMarkResult(null);

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: "user", width: { ideal: 640 }, height: { ideal: 480 } },
        audio: false,
      });

      streamRef.current = stream;
      videoRef.current.srcObject = stream;
      await videoRef.current.play();
      setScanning(true);
      setStatus("Look at the camera, then tap Verify Face");
    } catch (exception) {
      setError(`Camera error: ${exception.message}`);
      setStatus("Camera idle");
      stopCamera();
    }
  }

  function areDescriptorsStable(descriptors, maxDistance = 0.35) {
    for (let i = 0; i < descriptors.length; i += 1) {
      for (let j = i + 1; j < descriptors.length; j += 1) {
        if (compareDescriptors(descriptors[i], descriptors[j]) > maxDistance) {
          return false;
        }
      }
    }
    return true;
  }

  async function collectStableFaceDescriptor(sampleCount = 3, sampleDelay = 250) {
    const descriptors = [];

    for (let i = 0; i < sampleCount; i += 1) {
      if (!videoRef.current) break;
      const descriptor = await detectFaceDescriptor(videoRef.current);
      if (descriptor) descriptors.push(descriptor);
      await new Promise((resolve) => setTimeout(resolve, sampleDelay));
    }

    if (descriptors.length !== sampleCount) {
      return null;
    }

    if (!areDescriptorsStable(descriptors)) {
      return null;
    }

    return averageDescriptors(descriptors);
  }

  async function verifyFace() {
    if (!videoRef.current || !canvasRef.current) return;

    setLoading(true);
    setError("");
    setStatus("Detecting face and verifying identity...");

    try {
      const detectedFaceDescriptor = await collectStableFaceDescriptor();
      if (!detectedFaceDescriptor) {
        throw new Error(
          "Could not obtain a stable face descriptor. Hold still, ensure good lighting, and try again.",
        );
      }

      const capturedPhoto = captureFrameAsDataUrl(videoRef.current, canvasRef.current);
      if (!capturedPhoto) {
        throw new Error("Could not capture the face image. Try again.");
      }

      setFaceDescriptor(detectedFaceDescriptor);
      setAttendancePhoto(capturedPhoto);
      setFaceVerified(true);
      setStatus("Face recognized. Open the QR scanner to continue.");
      stopCamera();
    } catch (exception) {
      setError(exception.message || "Face verification failed. Try again.");
      setStatus("Look at the camera, then tap Verify Face");
    } finally {
      setLoading(false);
    }
  }

  async function markAttendanceWithVerifiedFace(sessionId) {
    if (!faceDescriptor || !attendancePhoto || !sessionId) {
      setError("Face verification data is missing. Verify your face first.");
      return;
    }

    setLoading(true);
    setError("");
    setStatus("Requesting location and marking attendance...");

    try {
      const location = await new Promise((resolve, reject) => {
        navigator.geolocation.getCurrentPosition(resolve, reject, {
          enableHighAccuracy: true,
          timeout: 10000,
        });
      });

      const response = await api.markAttendance({
        universityRollNo: rollNo.trim(),
        sessionId,
        latitude: location.coords.latitude,
        longitude: location.coords.longitude,
        deviceFingerprint: fingerprint,
        attendancePhoto,
        faceDescriptor,
      });

      if (response?.status === "error") {
        throw new Error(response.message || "Could not mark attendance.");
      }

      setMarkResult({
        ...(response?.data || {}),
        message: response?.message,
        status: response?.data?.status,
        faceVerified: response?.data?.faceVerified,
        faceMatchScore: response?.data?.faceMatchScore,
      });
      setError("");
      onAttendanceMarked?.();
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
      setFaceVerified(false);
      setFaceDescriptor(null);
      setAttendancePhoto(null);
      setPendingSessionId("");
    }
  }

  function handleLogout() {
    stopCamera();
    window.localStorage.removeItem("studentRollNo");
    onLogout?.();
  }

  function scanAgain() {
    setMarkResult(null);
    setPendingSessionId("");
    setFaceVerified(false);
    setFaceDescriptor(null);
    setAttendancePhoto(null);
    setPhase(PHASE.FACE);
    setError("");
    setStatus("Ready to verify face");
  }

  function cancelFaceVerification() {
    stopCamera();
    setPendingSessionId("");
    setFaceVerified(false);
    setFaceDescriptor(null);
    setAttendancePhoto(null);
    setPhase(PHASE.FACE);
    setError("");
    setStatus("Ready to verify face");
  }

  const statusClass =
    (markResult?.status || "").toLowerCase() === "present"
      ? "status-present"
      : "status-absent";

  const scanContent = (
    <>
      {loading && (
        <div className="loading-panel">
          <div className="spinner" />
          <p>Verifying face and marking attendance...</p>
        </div>
      )}

      {!loading && markResult && (
        <div className="success-panel">
          <div className="success-icon">
            <i className="fas fa-check-circle" aria-hidden />
          </div>
          <h3>Attendance Marked!</h3>
          <p style={{ color: "var(--gray-600)", marginBottom: 0 }}>
            Your attendance has been recorded with face verification.
          </p>

          <div className="result-details">
            <p>
              <strong>Roll No:</strong>{" "}
              <span className="value">
                {markResult.universityRollNo || rollNo}
              </span>
            </p>
            <p>
              <strong>Time:</strong>{" "}
              <span className="value">{formatTime(markResult.timestamp)}</span>
            </p>
            <p>
              <strong>Status:</strong>{" "}
              <span className={statusClass}>{markResult.status || "—"}</span>
            </p>
            {markResult.faceVerified && (
              <p>
                <strong>Face verified:</strong>{" "}
                <span className="status-present">Yes</span>
                {markResult.faceMatchScore != null && (
                  <span className="face-match-score">
                    {" "}
                    (score: {markResult.faceMatchScore})
                  </span>
                )}
              </p>
            )}
            {markResult.message && (
              <p style={{ color: "var(--gray-500)", fontStyle: "italic" }}>
                {markResult.message}
              </p>
            )}
            <p>
              <strong>Distance from Class:</strong>{" "}
              <span className="value">
                {markResult.distance != null
                  ? `${markResult.distance} meters`
                  : "—"}
              </span>
            </p>
          </div>

          <div className="scanner-actions-stack">
            <button
              type="button"
              className="btn btn-indigo btn-block"
              onClick={scanAgain}
            >
              <i className="fas fa-redo" aria-hidden /> Scan Again
            </button>
            {onViewHistory && (
              <button
                type="button"
                className="btn btn-blue btn-block"
                onClick={onViewHistory}
              >
                <i className="fas fa-history" aria-hidden /> View My History
              </button>
            )}
            {!embedded && (
              <button
                type="button"
                className="btn btn-gray btn-block"
                onClick={handleLogout}
              >
                <i className="fas fa-sign-out-alt" aria-hidden /> Change User
              </button>
            )}
          </div>
        </div>
      )}

      {!loading && !markResult && (
        <>
          <h2>
            <i
              className={`fas ${phase === PHASE.FACE ? "fa-user-check" : "fa-camera"}`}
              aria-hidden
            />
            {phase === PHASE.FACE
              ? "Verify Your Face"
              : "Point Camera at QR Code"}
          </h2>

          {!embedded && phase === PHASE.QR && (
            <div className="scanner-badges" style={{ marginBottom: 12 }}>
              <span className="badge badge-gray">
                <i className="fas fa-cog" aria-hidden />
                {libReady ? (
                  <>
                    <i
                      className="fas fa-check-circle"
                      style={{ color: "#16a34a" }}
                    />{" "}
                    QR Library Ready
                  </>
                ) : (
                  "Loading QR Library..."
                )}
              </span>
              {faceRegistered != null && (
                <span
                  className={`badge ${faceRegistered ? "badge-green" : "badge-amber"}`}
                >
                  <i className="fas fa-user-check" aria-hidden />
                  {faceRegistered ? "Face Registered" : "Face Not Registered"}
                </span>
              )}
            </div>
          )}

          {faceRegistered === false && (
            <div className="alert alert-warning" role="alert">
              <i className="fas fa-exclamation-triangle" aria-hidden /> Register
              your face in the <strong>My Profile</strong> tab before scanning.
            </div>
          )}
          {!faceVerified && faceRegistered !== false && (
            <div className="alert alert-info" role="alert">
              <i className="fas fa-info-circle" aria-hidden /> Verify your face first,
              then scan the classroom QR code.
            </div>
          )}

          {error && (
            <div className="alert alert-danger" role="alert">
              <i className="fas fa-exclamation-circle" aria-hidden /> {error}
            </div>
          )}

          {phase === PHASE.FACE && faceVerified && (
            <div className="alert alert-success face-session-banner" role="status">
              <i className="fas fa-user-check" aria-hidden /> Face verified.
              Open the QR scanner to continue.
            </div>
          )}

          <div className={`camera-box ${scanning ? "active" : ""}`}>
            <video ref={videoRef} playsInline muted />
            {phase === PHASE.FACE && (
              <canvas ref={overlayRef} className="face-overlay-canvas" />
            )}
            <canvas ref={canvasRef} className="hidden-canvas" />
            <div className="camera-status">
              <span className="dot" />
              {status}
            </div>
          </div>

          <div className="scanner-actions-stack">
            {phase === PHASE.QR && !scanning && (
              <button
                type="button"
                className="btn btn-indigo btn-block"
                onClick={startQrScanner}
                disabled={faceRegistered === false || !faceVerified}
              >
                <i className="fas fa-camera" aria-hidden /> Start Scanner
              </button>
            )}

            {phase === PHASE.QR && scanning && (
              <button
                type="button"
                className="btn btn-red btn-block"
                onClick={stopCamera}
              >
                <i className="fas fa-stop-circle" aria-hidden /> Stop Scanner
              </button>
            )}

            {phase === PHASE.FACE && !scanning && !faceVerified && (
              <button
                type="button"
                className="btn btn-indigo btn-block"
                onClick={startFaceVerification}
                disabled={faceRegistered === false || !faceModelsReady}
              >
                <i className="fas fa-user-check" aria-hidden /> Verify Face
              </button>
            )}

            {phase === PHASE.FACE && !scanning && faceVerified && (
              <>
                <button
                  type="button"
                  className="btn btn-indigo btn-block"
                  onClick={startQrScanner}
                >
                  <i className="fas fa-qrcode" aria-hidden /> Open QR Scanner
                </button>
                <button
                  type="button"
                  className="btn btn-outline btn-block"
                  onClick={cancelFaceVerification}
                >
                  <i className="fas fa-redo" aria-hidden /> Re-verify Face
                </button>
              </>
            )}

            {phase === PHASE.FACE && scanning && (
              <>
                <button
                  type="button"
                  className="btn btn-green btn-block"
                  onClick={verifyFace}
                  disabled={!faceModelsReady}
                >
                  <i className="fas fa-user-check" aria-hidden /> Verify Face
                </button>
                <button
                  type="button"
                  className="btn btn-outline btn-block"
                  onClick={cancelFaceVerification}
                >
                  <i className="fas fa-times" aria-hidden /> Cancel
                </button>
              </>
            )}
          </div>
        </>
      )}
    </>
  );

  if (embedded) {
    return <div className="student-scan-embedded">{scanContent}</div>;
  }

  return (
    <div className="scanner-page">
      <div className="scanner-top">
        <button
          type="button"
          className="btn btn-red logout-floating"
          onClick={handleLogout}
        >
          <i className="fas fa-sign-out-alt" aria-hidden /> Logout
        </button>

        <h1>
          <i className="fas fa-qrcode" aria-hidden />
          Student Attendance Scanner
        </h1>
        <p>Scan QR code and verify your face to mark attendance</p>

        <div className="scanner-badges">
          <span className="badge badge-gray">
            <i className="fas fa-cog" aria-hidden />
            {libReady ? (
              <>
                <i className="fas fa-check-circle" style={{ color: "#16a34a" }} />{" "}
                QR Library Ready
              </>
            ) : (
              "Loading QR Library..."
            )}
          </span>
          {rollNo && (
            <span className="badge badge-indigo">
              <i className="fas fa-user" aria-hidden />
              Logged in as: <strong>{rollNo}</strong>
            </span>
          )}
        </div>
      </div>

      <div className="scanner-card">{scanContent}</div>

      <div className="info-panel">
        <h3>
          <i className="fas fa-info-circle" aria-hidden /> How it Works
        </h3>
        <ol>
          <li>Register your face once in the My Profile tab</li>
          <li>Click &quot;Start Scanner&quot; to scan the classroom QR code</li>
          <li>Allow camera and location permissions when prompted</li>
          <li>Verify your face using the front camera</li>
          <li>System checks location, face match, and records attendance</li>
        </ol>
      </div>
    </div>
  );
}
