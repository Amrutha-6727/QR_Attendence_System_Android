import * as faceapi from "@vladmandic/face-api";

let modelsLoaded = false;
let loadingPromise = null;

const MODEL_URL = "/models";

/** Lower distance = better match. face-api.js default threshold is ~0.6 */
export const FACE_MATCH_THRESHOLD = 0.6;

export async function loadFaceModels() {
  if (modelsLoaded) return;
  if (loadingPromise) return loadingPromise;

  loadingPromise = (async () => {
    await Promise.all([
      faceapi.nets.ssdMobilenetv1.loadFromUri(MODEL_URL),
      faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
      faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL),
    ]);
    modelsLoaded = true;
  })();

  return loadingPromise;
}

export async function detectFaceDescriptor(source) {
  await loadFaceModels();

  const detection = await faceapi
    .detectSingleFace(source)
    .withFaceLandmarks()
    .withFaceDescriptor();

  if (!detection) return null;
  return Array.from(detection.descriptor);
}

export function compareDescriptors(descriptorA, descriptorB) {
  const a = new Float32Array(descriptorA);
  const b = new Float32Array(descriptorB);
  return faceapi.euclideanDistance(a, b);
}

export function averageDescriptors(descriptors) {
  if (!descriptors?.length) return null;

  const length = descriptors[0].length;
  const totals = new Array(length).fill(0);

  for (const descriptor of descriptors) {
    for (let i = 0; i < length; i += 1) {
      totals[i] += descriptor[i];
    }
  }

  return totals.map((value) => value / descriptors.length);
}

export function isFaceMatch(distance, threshold = FACE_MATCH_THRESHOLD) {
  return distance <= threshold;
}

export function captureFrameAsDataUrl(video, canvas) {
  if (!canvas || !video) return null;
  const context = canvas.getContext?.("2d");
  if (!context || !video.videoWidth || !video.videoHeight) return null;

  canvas.width = video.videoWidth;
  canvas.height = video.videoHeight;
  context.drawImage(video, 0, 0);
  return canvas.toDataURL("image/jpeg", 0.85);
}

export async function drawFaceOverlay(canvas, video) {
  if (!canvas || !video) return false;
  await loadFaceModels();

  const context = canvas.getContext("2d");
  canvas.width = video.videoWidth;
  canvas.height = video.videoHeight;
  context.clearRect(0, 0, canvas.width, canvas.height);

  const detection = await faceapi
    .detectSingleFace(video)
    .withFaceLandmarks();

  if (!detection) return false;

  const resized = faceapi.resizeResults(detection, {
    width: video.videoWidth,
    height: video.videoHeight,
  });

  faceapi.draw.drawDetections(canvas, resized);
  faceapi.draw.drawFaceLandmarks(canvas, resized);
  return true;
}
