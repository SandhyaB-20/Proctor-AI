// proctor.js

let stream;
let currentResultId = null; // Should be set when exam starts

async function startProctoring(resultId) {
    currentResultId = resultId;
    try {
        stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false });
        const videoElement = document.getElementById('webcam');
        if (videoElement) {
            videoElement.srcObject = stream;
        }
    } catch (err) {
        alert("Webcam access is required to take this exam. Please allow access and refresh.");
        window.location.href = '/dashboard.html';
    }

    // Anti-cheating listeners
    document.addEventListener("visibilitychange", handleVisibilityChange);
    window.addEventListener("blur", handleWindowBlur);
}

function stopProctoring() {
    if (stream) {
        stream.getTracks().forEach(track => track.stop());
    }
    document.removeEventListener("visibilitychange", handleVisibilityChange);
    window.removeEventListener("blur", handleWindowBlur);
}

function handleVisibilityChange() {
    if (document.hidden) {
        terminateAndLogout("TAB_SWITCH");
    }
}

function handleWindowBlur() {
    // Only warn on blur, or also terminate? User said "switches to any other website", which implies blur or tab switch.
    // "User navigating to another website" -> Tab switch or Window focus loss.
    // Let's be strict.
    terminateAndLogout("FOCUS_LOSS");
}

async function terminateAndLogout(reason) {
    if (!currentResultId) return;

    // Log violation
    try {
        const response = await logViolation(reason);
        const data = await response.json();
        const strikes = data.strikes;

        if (strikes === 1) {
            alert(`WARNING: Violation detected (${reason}).\nThis is your first strike. One more violation and the exam will be terminated.`);
        } else if (strikes >= 2) {
            alert(`VIOLATION DETECTED (${reason}).\nStrike 2/2. The exam is terminated and you will be logged out.`);

            // Force Logout
            await fetch('/api/auth/logout', { method: 'POST' });
            window.location.href = '/index.html';
        }
    } catch (e) {
        console.error("Error during proctoring:", e);
        // Fallback for safety
        // window.location.href = '/index.html'; 
    }
}

async function logViolation(type) {
    console.log("Logging violation:", type);
    return await fetch('/api/proctor/strike', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ resultId: currentResultId, violationType: type })
    });
}
