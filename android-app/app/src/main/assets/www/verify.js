/*
   Face Verification & Capture Script (Improved Robustness)
*/

let rollNo = '';
let mode = 'verify';

if (window.AndroidInterface) {
    rollNo = window.AndroidInterface.getRollNo();
    mode = window.AndroidInterface.getMode();
}

const MODEL_PATH = 'https://appassets.androidplatform.net/assets/www/models';

const titleEl = document.getElementById('title');
const statusEl = document.getElementById('status');
const descEl = document.getElementById('desc');
const video = document.getElementById('video');
const overlay = document.getElementById('overlay');
const captureCanvas = document.getElementById('capture');
const actionBtn = document.getElementById('actionBtn');

let modelsLoaded = false;
let cameraStarted = false;

titleEl.innerText = mode === 'capture' ? 'Face Registration' : 'Face Verification';
descEl.innerText = mode === 'capture' ? 'Step 1: Start your camera.' : 'Verify your face to scan QR.';

if (typeof faceapi !== 'undefined') {
    statusEl.innerText = 'AI Library Ready.';
    actionBtn.disabled = false;
    actionBtn.innerText = 'Start Camera';
} else {
    statusEl.innerText = 'Error: AI Library not found.';
    statusEl.className = 'error';
}

async function loadModels() {
  if (modelsLoaded) return;
  statusEl.innerText = 'Loading AI models...';
  try {
    await faceapi.nets.tinyFaceDetector.loadFromUri(MODEL_PATH);
    await faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_PATH);
    await faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_PATH);
    modelsLoaded = true;
  } catch (e) {
    statusEl.innerText = 'Error loading models.';
    console.error(e);
  }
}

async function startCamera() {
  descEl.innerText = 'Initializing camera...';
  try {
    const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'user', width: { ideal: 640 }, height: { ideal: 480 } },
        audio: false
    });
    video.srcObject = stream;

    video.onloadedmetadata = () => {
        cameraStarted = true;
        descEl.innerText = 'Ensure your face is clear and well-lit.';
        actionBtn.innerText = mode === 'capture' ? 'Capture & Register' : 'Capture & Verify';
        actionBtn.disabled = false;
        startLiveTracking();
    };

    await video.play();
  } catch (e) {
    statusEl.innerText = 'Camera access denied.';
    console.error(e);
  }
}

async function startLiveTracking() {
    if (!cameraStarted || !modelsLoaded) return;

    const displaySize = { width: video.offsetWidth, height: video.offsetHeight };
    faceapi.matchDimensions(overlay, displaySize);

    setInterval(async () => {
        // Use a larger inputSize (320) for better detection of slightly further faces
        const detections = await faceapi.detectAllFaces(video, new faceapi.TinyFaceDetectorOptions({ inputSize: 320, scoreThreshold: 0.3 }));
        const resizedDetections = faceapi.resizeResults(detections, displaySize);

        const ctx = overlay.getContext('2d');
        ctx.clearRect(0, 0, overlay.width, overlay.height);

        if (resizedDetections.length > 0) {
            // Draw custom thicker box
            resizedDetections.forEach(det => {
                const box = det.box;
                ctx.strokeStyle = '#4F46E5';
                ctx.lineWidth = 4;
                // Draw a slightly larger visual box as requested
                ctx.strokeRect(box.x - 10, box.y - 10, box.width + 20, box.height + 20);
            });

            if (statusEl.className !== 'success') {
                statusEl.innerText = 'Face detected. Ready to capture.';
                statusEl.className = '';
                actionBtn.disabled = false;
            }
        } else {
            if (statusEl.className !== 'success') {
                statusEl.innerText = 'Searching for face...';
            }
        }
    }, 200);
}

function capture() {
  captureCanvas.width = video.videoWidth;
  captureCanvas.height = video.videoHeight;
  const ctx = captureCanvas.getContext('2d');
  ctx.drawImage(video, 0, 0);
  return captureCanvas.toDataURL('image/jpeg', 0.85);
}

async function processFace() {
  actionBtn.disabled = true;
  statusEl.innerText = 'Analyzing capture...';

  // Try detection up to 3 times for robustness
  let detection = null;
  for(let i=0; i<3; i++) {
      detection = await faceapi.detectSingleFace(video, new faceapi.TinyFaceDetectorOptions({ inputSize: 416, scoreThreshold: 0.3 }))
        .withFaceLandmarks()
        .withFaceDescriptor();
      if (detection) break;
      await new Promise(r => setTimeout(r, 200)); // wait 200ms between attempts
  }

  if (!detection) {
    statusEl.innerText = 'Capture failed. Stay still and look at the camera.';
    statusEl.className = 'error';
    actionBtn.disabled = false;
    return;
  }

  const descriptor = Array.from(detection.descriptor);
  const photo = capture();

  if (window.AndroidInterface) {
      statusEl.innerText = 'Face Captured ✓';
      statusEl.className = 'success';
      window.AndroidInterface.onFaceVerified(JSON.stringify(descriptor), photo);
  }
}

actionBtn.addEventListener('click', async () => {
  if (!cameraStarted) {
      actionBtn.disabled = true;
      await loadModels();
      await startCamera();
  } else {
      await processFace();
  }
});
