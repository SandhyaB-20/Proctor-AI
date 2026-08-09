// auth.js

const API_BASE = '/api/auth';

async function checkAuth() {
    try {
        const response = await fetch(`${API_BASE}/me`);
        if (!response.ok) {
            window.location.href = '/login.html';
        }
        return await response.json();
    } catch (e) {
        window.location.href = '/login.html';
    }
}

async function logout() {
    await fetch(`${API_BASE}/logout`, { method: 'POST' });
    window.location.href = '/login.html';
}
