/**
 * Face registration — enroll a student's face once for attendance verification
 */
import React, { useEffect, useRef, useState } from "react";
import { api } from "../api";
import {
  captureFrameAsDataUrl,
  detectFaceDescriptor,
  drawFaceOverlay,
  loadFaceModels,
} from "../utils/faceRecognition";

export function FaceRegistration({
  rollNo,
  faceRegistered,
  profilePicture,
  faceRegisteredAt,
  onRegistered,
}) {
  const videoRef = useRef(null);
  const canvasRef = useRef(null);
  const overlayRef = useRef(null);
  const streamRef = useRef(null);

  const [modelsReady, setModelsReady] = useState(false);
  const [cameraActive, setCameraActive] = useState(false);
  const [status, setStatus] = useState("");
  const [error, setError] = useState("");
  const [pendingSample, setPendingSample] = useState(null);
  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState("");

  useEffect(() => {
    let cancelled = false;

    loadFaceModels()
      .then(() => {
        if (!cancelled) setModelsReady(true);
      })
      .catch((err) => {
        if (!cancelled) {
          setError(`Could not load face models: ${err.message}`);
        }
      });

    return () => {
      cancelled = true;
      stopCamera();
    };
  }, []);

  function stopCamera() {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((track) => track.stop());
      streamRef.current = null;
    }

    if (videoRef.current) {
      videoRef.current.srcObject = null;
    }

    setCameraActive(false);
  }

  async function startCamera() {
    setError("");
    setSuccess("");
    setPendingSample(null);

    if (!navigator.mediaDevices?.getUserMedia) {
      setError("Camera access is not available in this browser.");
      return;
    }

    try {
      stopCamera();
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: "user", width: { ideal: 640 }, height: { ideal: 480 } },
        audio: false,
      });

      streamRef.current = stream;
      videoRef.current.srcObject = stream;
      await videoRef.current.play();
      setCameraActive(true);
      setStatus("Look at the camera, then tap Capture Photo.");
    } catch (err) {
      setError(`Camera error: ${err.message}`);
      stopCamera();
    }
  }

  async function capturePhoto() {
    if (!videoRef.current || !canvasRef.current) return;

    setError("");
    setStatus("Detecting face...");

    try {
      const descriptor = await detectFaceDescriptor(videoRef.current);
      if (!descriptor) {
        setError("No face detected. Center your face in the frame and try again.");
        setStatus("Look at the camera, then tap Capture Photo.");
        return;
      }

      const photo = captureFrameAsDataUrl(videoRef.current, canvasRef.current);
      setPendingSample({ descriptor, photo });
      setStatus("Photo captured. Save to finish registration.");
      stopCamera();
    } catch (err) {
      setError(err.message || "Could not capture face photo.");
      setStatus("Look at the camera, then tap Capture Photo.");
    }
  }

  async function saveFaceProfile() {
    if (!rollNo?.trim() || !pendingSample) return;

    setSaving(true);
    setError("");
    setSuccess("");

    try {
      await api.registerFace(rollNo.trim(), {
        faceDescriptor: pendingSample.descriptor,
        profilePicture: pendingSample.photo,
      });

      setSuccess("Face registered and locked. You can now mark attendance.");
      setPendingSample(null);
      onRegistered?.();
    } catch (err) {
      setError(err.message || "Could not save face profile.");
    } finally {
      setSaving(false);
    }
  }

  useEffect(() => {
    if (!cameraActive || !overlayRef.current || !videoRef.current) return undefined;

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
  }, [cameraActive]);

  if (faceRegistered) {
    return (
      <section className="profile-section face-registration-section">
        <div className="profile-section-header">
          <h3>
            <i className="fas fa-user-check" aria-hidden /> Face recognition
          </h3>
          <span className="badge badge-green">
            <i className="fas fa-check-circle" aria-hidden /> Registered & Locked
          </span>
        </div>

        <div className="face-registered-panel">
          {profilePicture && (
            <img
              src={profilePicture}
              alt="Registered face"
              className="face-registered-photo"
            />
          )}
          <p className="face-registration-intro">
            Your face is enrolled and <strong>locked</strong>. You cannot change it yourself —
            this prevents proxy attendance by swapping faces.
          </p>
          {faceRegisteredAt && (
            <p className="face-registered-at">
              Registered on {new Date(faceRegisteredAt).toLocaleString()}
            </p>
          )}
          <p className="face-registered-note">
            <i className="fas fa-lock" aria-hidden /> Need to update your photo? Ask your
            administrator to reset your face registration.
          </p>
        </div>
      </section>
    );
  }

  return (
    <section className="profile-section face-registration-section">
      <div className="profile-section-header">
        <h3>
          <i className="fas fa-user-check" aria-hidden /> Face recognition
        </h3>
        <span className="badge badge-amber">
          <i className="fas fa-exclamation-triangle" aria-hidden /> Required
        </span>
      </div>

      <p className="face-registration-intro">
        Register your face once. It will be locked after saving — only an administrator can
        reset it. This stops friends from replacing your face for proxy attendance.
      </p>

      {!modelsReady && !error && (
        <div className="loading-panel face-registration-loading">
          <div className="spinner" />
          <p>Loading face recognition models...</p>
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          <i className="fas fa-exclamation-circle" aria-hidden /> {error}
        </div>
      )}

      {success && (
        <div className="alert alert-success" role="status">
          <i className="fas fa-check-circle" aria-hidden /> {success}
        </div>
      )}

      {status && <p className="face-registration-status">{status}</p>}

      {pendingSample?.photo && (
        <div className="face-preview-panel">
          <img src={pendingSample.photo} alt="Captured face preview" className="face-registered-photo" />
          <p>Preview — save to confirm registration.</p>
        </div>
      )}

      {!pendingSample && (
        <div className={`camera-box face-camera-box ${cameraActive ? "active" : ""}`}>
          <video ref={videoRef} playsInline muted />
          <canvas ref={overlayRef} className="face-overlay-canvas" />
          <canvas ref={canvasRef} className="hidden-canvas" />
          <div className="camera-status">
            <span className="dot" />
            {cameraActive ? "Live face preview" : "Camera idle"}
          </div>
        </div>
      )}

      <div className="scanner-actions-stack face-registration-actions">
        {!cameraActive && !pendingSample && (
          <button
            type="button"
            className="btn btn-indigo btn-block"
            onClick={startCamera}
            disabled={!modelsReady || saving}
          >
            <i className="fas fa-camera" aria-hidden /> Start Camera
          </button>
        )}

        {cameraActive && (
          <>
            <button type="button" className="btn btn-blue btn-block" onClick={capturePhoto}>
              <i className="fas fa-portrait" aria-hidden /> Capture Photo
            </button>
            <button type="button" className="btn btn-red btn-block" onClick={stopCamera}>
              <i className="fas fa-stop-circle" aria-hidden /> Stop Camera
            </button>
          </>
        )}

        {pendingSample && (
          <>
            <button
              type="button"
              className="btn btn-green btn-block"
              onClick={saveFaceProfile}
              disabled={saving}
            >
              {saving ? (
                <>
                  <i className="fas fa-spinner fa-spin" aria-hidden /> Saving...
                </>
              ) : (
                <>
                  <i className="fas fa-save" aria-hidden /> Save Face Profile
                </>
              )}
            </button>
            <button
              type="button"
              className="btn btn-outline btn-block"
              onClick={() => {
                setPendingSample(null);
                setStatus("Look at the camera, then tap Capture Photo.");
              }}
              disabled={saving}
            >
              <i className="fas fa-redo" aria-hidden /> Retake Photo
            </button>
          </>
        )}
      </div>
    </section>
  );
}
