class ProctorAgent {
    constructor(userId, examId, resultId) {
        this.userId = userId;
        this.examId = examId;
        this.resultId = resultId;
        this.violationScore = 0;
        this.isFullScreen = false;
        this.webcamActive = false;
        this.isExitingFullscreen = false;

        this.init();
    }

    init() {
        console.log("Proctor Agent Initialized");
        this.setupEventListeners();
        this.startWebcam();
        this.checkExamStatus();
    }

    setupEventListeners() {
        // Tab Switch / Visibility Change
        document.addEventListener("visibilitychange", () => {
            if (this.isExitingFullscreen) return; // Suppress if exiting fullscreen
            if (document.hidden) {
                this.logViolation("TAB_SWITCH", "User switched tabs");
            }
        });

        // Window Focus Loss
        window.addEventListener("blur", () => {
            setTimeout(() => {
                if (this.isExitingFullscreen) return; // Suppress if exiting fullscreen
                this.logViolation("WINDOW_MINIMIZE", "Window lost focus");
            }, 300); // 300ms delay to allow fullscreen exit event to fire first
        });

        // Copy/Paste Prevention
        document.addEventListener("copy", (e) => {
            e.preventDefault();
            this.logViolation("COPY_PASTE", "User attempted to copy");
        });
        document.addEventListener("contextmenu", (e) => e.preventDefault());

        // Fullscreen Enforcement
        document.addEventListener("fullscreenchange", () => {
            if (!document.fullscreenElement) {
                this.isExitingFullscreen = true; // Set suppression flag
                setTimeout(() => this.isExitingFullscreen = false, 2000); // Reset after 2 seconds

                this.logViolation("FULLSCREEN_EXIT", "Exited fullscreen mode");
                this.showResumeModal();
            }
        });

        // Resume Button Listener
        const resumeBtn = document.getElementById("resume-exam-btn");
        if (resumeBtn) {
            resumeBtn.addEventListener("click", () => {
                this.requestFullScreen();
                const modalEl = document.getElementById('resumeModal');
                const modal = bootstrap.Modal.getInstance(modalEl);
                if (modal) modal.hide();
            });
        }
    }

    async startWebcam() {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ video: true });
            const videoElement = document.getElementById("webcam-feed");
            if (videoElement) {
                videoElement.srcObject = stream;
            }
            this.webcamActive = true;

            // Monitor stream
            stream.getVideoTracks()[0].onended = () => {
                this.webcamActive = false;
                this.logViolation("WEBCAM_STOP", "Webcam stream stopped");
            };
        } catch (error) {
            console.error("Webcam access denied", error);
            this.logViolation("WEBCAM_STOP", "Webcam access denied or missing");
        }
    }

    async logViolation(type, details) {
        console.warn(`Violation detected: ${type}`);
        this.showWarning(details);

        try {
            const response = await fetch("/api/proctor/violation", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    userId: this.userId,
                    examId: this.examId,
                    resultId: this.resultId,
                    violationType: type,
                    details: details
                })
            });

            const data = await response.json();
            if (data.terminate) {
                this.terminateExam();
            } else {
                this.updateScoreDisplay(data.totalScore);
            }
        } catch (error) {
            console.error("Failed to log violation", error);
        }
    }

    showWarning(message) {
        const alertBox = document.getElementById("warning-alert");
        if (alertBox) {
            alertBox.innerText = `WARNING: ${message}`;
            alertBox.style.display = "block";
            setTimeout(() => alertBox.style.display = "none", 3000);
        }
    }

    showResumeModal() {
        const modalEl = document.getElementById('resumeModal');
        if (modalEl) {
            const modal = new bootstrap.Modal(modalEl, {
                backdrop: 'static',
                keyboard: false
            });
            modal.show();
        }
    }

    terminateExam() {
        alert("Exam Terminated due to excessive violations!");
        window.location.href = "/login.html?error=terminated";
    }

    updateScoreDisplay(score) {
        const scoreEl = document.getElementById("violation-score");
        if (scoreEl) scoreEl.innerText = score;
    }

    checkExamStatus() {
        setInterval(async () => {
            try {
                const response = await fetch(`/api/proctor/status/${this.userId}/${this.examId}?resultId=${this.resultId}`);
                const data = await response.json();
                if (data.terminate) {
                    this.terminateExam();
                }
                this.updateScoreDisplay(data.totalScore);
            } catch (error) {
                console.error("Status check failed", error);
            }
        }, 5000);
    }

    requestFullScreen() {
        document.documentElement.requestFullscreen().catch((err) => {
            console.error(`Error attempting to enable fullscreen: ${err.message}`);
        });
    }
}
