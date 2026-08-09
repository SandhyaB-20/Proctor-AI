// exam.js

let examId;
let questions = [];
let examDuration = 0;
let timerInterval;
let answers = {};
let user;
let proctorAgent;

document.addEventListener('DOMContentLoaded', async () => {
    // Assuming checkAuth is available from auth.js
    if (typeof checkAuth === 'function') {
        user = await checkAuth();
    } else {
        user = JSON.parse(localStorage.getItem('user'));
    }

    if (!user) {
        window.location.href = '/login.html';
        return;
    }

    const params = new URLSearchParams(window.location.search);
    examId = params.get('id');

    if (!examId) {
        alert('No exam specified');
        window.location.href = '/dashboard.html';
        return;
    }

    await loadExam();

    // Show Start Modal
    const startModal = new bootstrap.Modal(document.getElementById('startModal'));
    startModal.show();

    document.getElementById('start-exam-btn').addEventListener('click', async () => {
        // Start Exam and get Result ID
        try {
            const response = await fetch(`/api/exams/start?userId=${user.id}&examId=${examId}`, { method: 'POST' });
            if (response.ok) {
                const resultId = await response.json();
                startModal.hide();
                // Initialize Proctor Agent with resultId
                proctorAgent = new ProctorAgent(user.id, examId, resultId);
                proctorAgent.requestFullScreen();
                startTimer();
            } else {
                alert("Failed to start exam session.");
            }
        } catch (e) {
            console.error("Error starting exam", e);
            alert("Error starting exam.");
        }
    });
});

async function loadExam() {
    const response = await fetch(`/api/exams/${examId}`);
    if (!response.ok) {
        alert('Exam not found');
        window.location.href = '/dashboard.html';
        return;
    }

    const exam = await response.json();
    document.getElementById('exam-title').innerText = exam.title;
    questions = exam.questions;
    examDuration = exam.durationMinutes * 60; // seconds

    renderQuestions();
}

function renderQuestions() {
    const container = document.getElementById('questions-container');
    container.innerHTML = '';

    questions.forEach((q, index) => {
        let inputHtml = '';
        if (q.type === 'MCQ' || q.type === 'TRUE_FALSE') {
            const options = [q.optionA, q.optionB, q.optionC, q.optionD].filter(Boolean); // Filter nulls
            options.forEach(opt => {
                inputHtml += `
                    <div class="form-check">
                        <input class="form-check-input" type="radio" name="q_${q.id}" value="${opt}" onchange="saveAnswer(${q.id}, '${opt}')">
                        <label class="form-check-label">${opt}</label>
                    </div>
                `;
            });
        } else {
            inputHtml = `<input type="text" class="form-control" onchange="saveAnswer(${q.id}, this.value)">`;
        }

        const html = `
            <div class="card question-card">
                <div class="card-body">
                    <h5 class="card-title">Question ${index + 1}</h5>
                    <p class="card-text">${q.text}</p>
                    ${inputHtml}
                </div>
            </div>
        `;
        container.innerHTML += html;
    });
}

function saveAnswer(questionId, value) {
    answers[questionId] = value;
}

function startTimer() {
    timerInterval = setInterval(() => {
        examDuration--;
        const minutes = Math.floor(examDuration / 60);
        const seconds = examDuration % 60;
        document.getElementById('timer').innerText = `${minutes}:${seconds < 10 ? '0' : ''}${seconds}`;

        if (examDuration <= 0) {
            clearInterval(timerInterval);
            submitExam();
        }
    }, 1000);
}

document.getElementById('exam-form').addEventListener('submit', (e) => {
    e.preventDefault();
    submitExam();
});

async function submitExam() {
    clearInterval(timerInterval);

    const response = await fetch(`/api/exams/${examId}/submit?userId=${user.id}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(answers)
    });

    if (response.ok) {
        const result = await response.json();
        // Allow exiting fullscreen
        if (document.exitFullscreen) document.exitFullscreen();
        window.location.href = `/result.html?score=${result.score}&status=${result.status}`;
    } else {
        alert('Submission failed');
    }
}
