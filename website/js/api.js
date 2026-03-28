/**
 * PhysioTrack API Utility
 * Provides a unified interface for interacting with the Django backend.
 */
const API_BASE_URL = '/api';

const PhysioAPI = {
    // Authentication
    login: async (email, password, role) => {
        try {
            const response = await fetch(`${API_BASE_URL}/login/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password, role })
            });
            const data = await response.json();
            if (response.ok) {
                localStorage.setItem('physio_token', data.token);
                localStorage.setItem('physio_user', JSON.stringify(data.user));
                return { success: true, user: data.user };
            }
            return { success: false, error: data.error || 'Login failed' };
        } catch (error) {
            return { success: false, error: 'Network error. Please try again.' };
        }
    },

    signup: async (userData) => {
        try {
            const response = await fetch(`${API_BASE_URL}/registrations/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(userData)
            });
            const data = await response.json();
            if (response.ok || response.status === 201) {
                return { success: true, data };
            }
            return { success: false, error: data.error || 'Registration failed' };
        } catch (error) {
            return { success: false, error: 'Network error. Please try again.' };
        }
    },

    logout: () => {
        localStorage.removeItem('physio_token');
        localStorage.removeItem('physio_user');
        window.location.href = 'index.html';
    },

    // Data Fetching
    async getTherapists(filters = {}) {
        const queryParams = new URLSearchParams(filters).toString();
        try {
            const response = await fetch(`${API_BASE_URL}/therapists/?${queryParams}`);
            return await response.json();
        } catch (error) {
            console.error('Error fetching therapists:', error);
            return [];
        }
    },

    async getAvailability(therapistId) {
        try {
            const response = await fetch(`${API_BASE_URL}/availability/?therapist_id=${therapistId}`);
            return await response.json();
        } catch (error) {
            console.error('Error fetching availability:', error);
            return [];
        }
    },

    async getMyTherapistProfile() {
        try {
            const response = await fetch(`${API_BASE_URL}/therapists/get-my-profile/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching therapist profile:', error);
            return { error: 'Failed to fetch profile' };
        }
    },

    async updateTherapistProfile(profileData) {
        try {
            const response = await fetch(`${API_BASE_URL}/therapists/update-profile/`, {
                method: 'POST',
                headers: this.getAuthHeader(),
                body: JSON.stringify(profileData)
            });
            return await response.json();
        } catch (error) {
            console.error('Error updating therapist profile:', error);
            return { error: 'Failed to update profile' };
        }
    },

    async getHealthMetrics(userId) {
        try {
            const response = await fetch(`${API_BASE_URL}/health-metrics/?user_id=${userId}`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching health metrics:', error);
            return [];
        }
    },

    async getAppointments() {
        try {
            const response = await fetch(`${API_BASE_URL}/bookings/my-bookings/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching appointments:', error);
            return [];
        }
    },

    // Booking
    async createBooking(bookingData) {
        try {
            const response = await fetch(`${API_BASE_URL}/bookings/`, {
                method: 'POST',
                headers: {
                    ...this.getAuthHeader(),
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(bookingData)
            });
            return await response.json();
        } catch (error) {
            console.error('Error creating booking:', error);
            return { error: 'Failed to create booking' };
        }
    },

    async cancelBooking(bookingId) {
        try {
            const response = await fetch(`${API_BASE_URL}/bookings/${bookingId}/cancel/`, {
                method: 'PATCH',
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error cancelling booking:', error);
            return { error: 'Failed to cancel booking' };
        }
    },

    // Helpers
    getAuthHeader() {
        const token = localStorage.getItem('physio_token');
        return token ? { 'Authorization': `Token ${token}` } : {};
    },

    isAuthenticated() {
        return !!localStorage.getItem('physio_token');
    },

    getCurrentUser() {
        const user = localStorage.getItem('physio_user');
        return user ? JSON.parse(user) : null;
    },
    
    // Therapist Dashboard
    async getTherapistDashboard() {
        try {
            const response = await fetch(`${API_BASE_URL}/therapist/dashboard/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching therapist dashboard:', error);
            return null;
        }
    },

    async getMyPatients() {
        try {
            const response = await fetch(`${API_BASE_URL}/therapist/patients/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching patients:', error);
            return [];
        }
    },

    // Competitions
    async getCompetitions() {
        try {
            const response = await fetch(`${API_BASE_URL}/competitions/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching competitions:', error);
            return [];
        }
    },

    async joinCompetition(id) {
        try {
            const response = await fetch(`${API_BASE_URL}/competitions/${id}/join/`, {
                method: 'POST',
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error joining competition:', error);
            return { error: 'Failed to join competition' };
        }
    },

    async getLeaderboard(id) {
        try {
            const response = await fetch(`${API_BASE_URL}/competitions/${id}/leaderboard/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching leaderboard:', error);
            return [];
        }
    },

    // Reminders
    async getReminders() {
        try {
            const response = await fetch(`${API_BASE_URL}/reminders/`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching reminders:', error);
            return [];
        }
    },

    async getPatientReminders(patientId) {
        try {
            const response = await fetch(`${API_BASE_URL}/reminders/?user_id=${patientId}`, {
                headers: this.getAuthHeader()
            });
            return await response.json();
        } catch (error) {
            console.error('Error fetching patient reminders:', error);
            return [];
        }
    },

    async deleteReminder(id) {
        try {
            const response = await fetch(`${API_BASE_URL}/reminders/${id}/`, {
                method: 'DELETE',
                headers: this.getAuthHeader()
            });
            return response.ok;
        } catch (error) {
            console.error('Error deleting reminder:', error);
            return false;
        }
    },

    async updateReminderStatus(id, isCompleted) {
        try {
            const response = await fetch(`${API_BASE_URL}/reminders/${id}/`, {
                method: 'PATCH',
                headers: {
                    ...this.getAuthHeader(),
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ is_completed: isCompleted })
            });
            return await response.json();
        } catch (error) {
            console.error('Error updating reminder:', error);
            return { error: 'Failed to update reminder' };
        }
    },
    
    async createExerciseReminder(reminderData) {
        try {
            const response = await fetch(`${API_BASE_URL}/reminders/`, {
                method: 'POST',
                headers: {
                    ...this.getAuthHeader(),
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(reminderData)
            });
            return await response.json();
        } catch (error) {
            console.error('Error creating reminder:', error);
            return { error: 'Failed to create reminder' };
        }
    },

    // AI Chat
    async sendAIMessage(message) {
        try {
            const response = await fetch(`${API_BASE_URL}/chat-bot/`, {
                method: 'POST',
                headers: {
                    ...this.getAuthHeader(),
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ message })
            });
            return await response.json();
        } catch (error) {
            console.error('Error sending AI message:', error);
            return { message: "I'm sorry, I'm having trouble connecting to the AI brain right now." };
        }
    }
};

window.PhysioAPI = PhysioAPI;
