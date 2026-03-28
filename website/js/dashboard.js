/**
 * Dashboard Logic
 */
document.addEventListener('DOMContentLoaded', async () => {
    if (!PhysioAPI.isAuthenticated()) {
        window.location.href = 'login.html';
        return;
    }

    const user = PhysioAPI.getCurrentUser();
    const isTherapistDoc = window.location.pathname.includes('dashboard-therapist.html');
    
    // Safety check: Ensure user role matches the page
    if (isTherapistDoc && user.role.toUpperCase() !== 'THERAPIST') {
        window.location.href = 'dashboard.html';
        return;
    }
    if (!isTherapistDoc && user.role.toUpperCase() === 'THERAPIST') {
        window.location.href = 'dashboard-therapist.html';
        return;
    }

    document.getElementById('profile-name').textContent = user.name;
    const profileEmail = document.getElementById('profile-email');
    if (profileEmail) profileEmail.textContent = user.email;
    const profileSpec = document.getElementById('profile-specialization');
    if (profileSpec) profileSpec.textContent = user.specialization || 'Physiotherapist';

    const appointmentsList = document.getElementById('appointments-list');
    const statUpcoming = document.getElementById('stat-upcoming');
    const statCompleted = document.getElementById('stat-completed');
    const sidebarLinks = document.querySelectorAll('.sidebar-nav a');
    const tabContents = document.querySelectorAll('.tab-content');
    const bookingNavButtons = document.querySelectorAll('.booking-nav-btn');

    let currentBookingTab = 'active'; // 'active' or 'history'
    let allAppointments = [];
    let therapistData = null;

    // Main Tab Switching (Dashboard)
    sidebarLinks.forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const tabId = `tab-${link.dataset.tab}`;
            sidebarLinks.forEach(l => l.classList.remove('active'));
            link.classList.add('active');
            tabContents.forEach(tab => {
                tab.style.display = tab.id === tabId ? 'block' : 'none';
            });
        });
    });

    // Booking Sub-Tab Switching
    bookingNavButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            currentBookingTab = btn.dataset.bookingTab;
            bookingNavButtons.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            renderAppointments();
        });
    });

    // Render Appointments based on current tab
    const renderAppointments = () => {
        if (!allAppointments || allAppointments.length === 0) {
            appointmentsList.innerHTML = `
                <div style="text-align: center; padding: 60px;">
                    <i class="fas fa-calendar-plus" style="font-size: 3rem; color: var(--text-gray-light); margin-bottom: 20px;"></i>
                    <p>You haven't booked any appointments yet.</p>
                    <a href="search.html" class="btn btn-outline" style="margin-top: 20px;">Book Your First Session</a>
                </div>
            `;
            return;
        }

        const filtered = allAppointments.filter(app => {
            const status = (app.status || 'PENDING').toUpperCase();
            const isPast = status === 'COMPLETED' || status === 'CANCELLED' || status === 'REJECTED' || status === 'DECLINED';
            return currentBookingTab === 'active' ? !isPast : isPast;
        });

        if (filtered.length === 0) {
            appointmentsList.innerHTML = `
                <div style="text-align: center; padding: 40px;">
                    <p style="color: var(--text-gray);">No ${currentBookingTab} appointments found.</p>
                </div>
            `;
            return;
        }

        appointmentsList.innerHTML = filtered.map(app => {
            const status = (app.status || 'PENDING').toUpperCase();
            const statusClass = `status-${status.toLowerCase().replace(/_/g, '-')}`;
            const canCancel = currentBookingTab === 'active' && (status === 'PENDING' || status === 'ACCEPTED' || status === 'APPROVED' || status === 'CONFIRMED');

            return `
                <div class="appointment-card glass fade-in">
                    <div class="appointment-info">
                        <div style="width: 50px; height: 50px; background: var(--primary-light); border-radius: 12px; display: flex; align-items: center; justify-content: center; color: var(--primary);">
                            <i class="fas fa-calendar-day"></i>
                        </div>
                        <div>
                            <h4 style="margin: 0;">${isTherapistDoc ? app.patient_name : 'Dr. ' + app.therapist_name}</h4>
                            <p style="font-size: 0.85rem; color: var(--text-gray);">${app.date} • ${app.time_slot}</p>
                            <p style="font-size: 0.75rem; color: var(--text-gray); font-style: italic;">${isTherapistDoc ? app.session_type : app.treatment}</p>
                        </div>
                    </div>
                    <div style="text-align: right;">
                        <span class="status-badge ${statusClass}">
                            ${status.replace(/_/g, ' ')}
                        </span>
                        <div style="margin-top: 5px; font-weight: 700; color: var(--text-black);">₹${app.amount}</div>
                        ${canCancel ? `<button class="btn-cancel" onclick="cancelApp('${app.id}')">Cancel</button>` : ''}
                    </div>
                </div>
            `;
        }).join('');
    };

    // Load Data based on user type
    const loadDashboardData = async () => {
        if (isTherapistDoc) {
            const data = await PhysioAPI.getTherapistDashboard();
            if (data) {
                therapistData = data;
                allAppointments = data.upcoming_appointments || [];
                renderTherapistStats();
                renderUpNext();
                renderAppointments();
            }
        } else {
            allAppointments = await PhysioAPI.getAppointments();
            if (allAppointments && allAppointments.length > 0) {
                const upcomingCount = allAppointments.filter(app => {
                    const s = (app.status || '').toUpperCase();
                    return s !== 'COMPLETED' && s !== 'CANCELLED' && s !== 'REJECTED';
                }).length;
                const completedCount = allAppointments.filter(app => app.status === 'COMPLETED').length;

                if (statUpcoming) statUpcoming.textContent = upcomingCount;
                if (statCompleted) statCompleted.textContent = completedCount;
            }
            renderRoutinePreview();
            renderAppointments();
        }
    };

    const renderTherapistStats = () => {
        const earnings = document.getElementById('stat-total-earnings');
        if (earnings) earnings.textContent = `₹${therapistData.earnings || 0}`;
        const hours = document.getElementById('stat-weekly-hours');
        if (hours) hours.textContent = `${therapistData.weeklyHours || 0} hrs`;
        const sessions = document.getElementById('stat-today-sessions');
        if (sessions) sessions.textContent = therapistData.todaySessions || 0;
    };

    const renderUpNext = () => {
        const container = document.getElementById('up-next-section');
        if (!container) return;
        
        const upNext = therapistData.upNext;
        if (!upNext) {
            container.innerHTML = `
                <div class="glass" style="padding: 30px; text-align: center; border-radius: 20px;">
                    <p>No sessions scheduled for right now.</p>
                </div>
            `;
            return;
        }

        container.innerHTML = `
            <div class="up-next-banner fade-in">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <span style="text-transform: uppercase; font-size: 0.8rem; letter-spacing: 1px; font-weight: 700; opacity: 0.9;">Coming Up Next</span>
                        <h2 style="margin: 10px 0 5px 0; font-size: 2.2rem;">${upNext.patientName}</h2>
                        <p style="opacity: 0.9; font-size: 1.1rem; font-weight: 500;">${upNext.sessionType} • ${upNext.timeSlot}</p>
                    </div>
                    <div style="text-align: right;">
                        <button class="btn btn-white" style="background: white; color: var(--primary); padding: 12px 30px; border-radius: 12px; font-weight: 700;">Start Session</button>
                    </div>
                </div>
            </div>
        `;
    };

    const loadPatients = async () => {
        const patientsList = document.getElementById('patients-list');
        if (!patientsList) return;
        
        const patients = await PhysioAPI.getMyPatients();
        if (patients && patients.length > 0) {
            patientsList.innerHTML = patients.map(p => `
                <div class="appointment-card fade-in" style="cursor: pointer; display: flex; flex-direction: column; align-items: stretch; gap: 15px;">
                    <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                        <div class="appointment-info">
                            <div class="patient-avatar">${p.name.charAt(0)}</div>
                            <div>
                                <h4 style="margin:0">${p.name}</h4>
                                <p style="font-size: 0.85rem; color: var(--text-gray);">${p.last_session ? 'Last seen ' + p.last_session : 'No previous sessions'}</p>
                            </div>
                        </div>
                        <i class="fas fa-chevron-right" style="color: var(--text-gray-light);"></i>
                    </div>
                    <div style="border-top: 1px solid rgba(0,0,0,0.05); padding-top: 10px; display: flex; justify-content: flex-end; gap: 10px;">
                        <button class="btn btn-outline" style="padding: 8px 15px; font-size: 0.8rem; border-radius: 10px; border-color: #9e9e9e; color: #757575;" onclick="event.stopPropagation(); openManageRemindersModal(${p.id}, '${p.name.replace(/'/g, "\\'")}')">
                            <i class="fas fa-list" style="margin-right: 5px;"></i> Manage Reminders
                        </button>
                        <button class="btn btn-outline" style="padding: 8px 15px; font-size: 0.8rem; border-radius: 10px;" onclick="event.stopPropagation(); openReminderModal(${p.id})">
                            <i class="fas fa-bell" style="margin-right: 5px;"></i> Assign Exercise
                        </button>
                    </div>
                </div>
            `).join('');
        } else {
            patientsList.innerHTML = '<p style="text-align: center; padding: 40px; color: var(--text-gray);">No patients assigned to you yet.</p>';
        }
    };

    // Global Cancel Function
    window.cancelApp = async (id) => {
        if (confirm('Are you sure you want to cancel this appointment?')) {
            const result = await PhysioAPI.cancelBooking(id);
            if (result && !result.error) {
                alert('Appointment cancelled successfully.');
                loadDashboardData();
            } else {
                alert('Error: ' + (result.error || 'Could not cancel booking'));
            }
        }
    };

    loadDashboardData();

    // --- NEW: Health Metrics ---
    const healthMetricsContainer = document.getElementById('health-metrics-container');
    const loadHealthMetrics = async () => {
        const metrics = await PhysioAPI.getHealthMetrics(user.id);
        if (metrics && metrics.length > 0) {
            healthMetricsContainer.innerHTML = metrics.map(m => `
                <div class="stat-card glass fade-in">
                    <i class="fas fa-${m.icon_name.toLowerCase()}"></i>
                    <h4>${m.title}</h4>
                    <span>${m.value}</span>
                    <p style="font-size: 0.8rem; color: ${m.trend_type === 'positive' ? 'var(--secondary)' : 'var(--text-gray)'};">
                        ${m.trend || ''} ${m.trend_type === 'positive' ? 'â†‘' : ''}
                    </p>
                </div>
            `).join('');
        } else {
            healthMetricsContainer.innerHTML = '<p>No health metrics available yet.</p>';
        }
    };

    const aiInput = document.getElementById('ai-input');
    const aiSendBtn = document.getElementById('ai-send-btn');
    const aiChatMessages = document.getElementById('ai-chat-messages');

    const appendAiMessage = (text, isAi) => {
        if (!aiChatMessages) return;
        const div = document.createElement('div');
        div.className = isAi ? 'ai-bubble' : 'user-bubble';
        div.style.cssText = isAi 
            ? 'background: rgba(255,255,255,0.08); padding: 15px 20px; border-radius: 20px 20px 20px 4px; margin-bottom: 15px; align-self: flex-start; max-width: 85%; color: white; border: 1px solid rgba(255,255,255,0.1);'
            : 'background: var(--primary); padding: 15px 20px; border-radius: 20px 20px 4px 20px; margin-bottom: 15px; align-self: flex-end; max-width: 85%; color: white; margin-left: auto;';
        
        // Convert markdown-style headers/bold
        let formatted = text.replace(/### (.*)/g, '<h4 style="margin-bottom:8px; color: var(--secondary);">$1</h4>');
        formatted = formatted.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
        
        div.innerHTML = formatted;
        aiChatMessages.appendChild(div);
        aiChatMessages.scrollTop = aiChatMessages.scrollHeight;
    };

    if (aiSendBtn && aiInput) {
        const handleAiSend = async () => {
            const msg = aiInput.value.trim();
            if (!msg) return;

            aiInput.value = '';
            appendAiMessage(msg, false);

            // Show typing indicator
            const typingDiv = document.createElement('div');
            typingDiv.style.cssText = 'background: rgba(255,255,255,0.05); padding: 12px 20px; border-radius: 20px; margin-bottom: 15px; align-self: flex-start; display: flex; gap: 4px;';
            typingDiv.innerHTML = '<span style="width:6px;height:6px;background:#aaa;border-radius:50%;display:inline-block;animation:pulse 1s infinite"></span><span style="width:6px;height:6px;background:#aaa;border-radius:50%;display:inline-block;animation:pulse 1s infinite 0.2s"></span><span style="width:6px;height:6px;background:#aaa;border-radius:50%;display:inline-block;animation:pulse 1s infinite 0.4s"></span>';
            aiChatMessages.appendChild(typingDiv);
            aiChatMessages.scrollTop = aiChatMessages.scrollHeight;

            const res = await PhysioAPI.sendAIMessage(msg);
            typingDiv.remove();

            if (res && res.response) {
                appendAiMessage(res.response, true);
            } else {
                appendAiMessage("I'm sorry, I'm having trouble connecting to the AI brain. Please check your network.", true);
            }
        };

        aiSendBtn.addEventListener('click', handleAiSend);
        aiInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') handleAiSend();
        });
    }

    // --- NEW: Competitions ---
    const competitionsList = document.getElementById('competitions-list');
    const loadCompetitions = async () => {
        const comps = await PhysioAPI.getCompetitions();
        if (comps && comps.length > 0) {
            competitionsList.innerHTML = comps.map(c => `
                <div class="glass-card fade-in" style="padding: 25px; margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                    <div style="display: flex; align-items: center; gap: 20px;">
                        <div style="width: 54px; height: 54px; background: #FFF3E0; border-radius: 16px; display: flex; align-items: center; justify-content: center; box-shadow: inset 0 2px 4px rgba(0,0,0,0.05);">
                            <i class="fas fa-trophy" style="color: #FF9800; font-size: 1.4rem;"></i>
                        </div>
                        <div>
                            <h3 style="margin: 0; font-size: 1.15rem; color: #333;">${c.title}</h3>
                            <p style="color: var(--text-gray); font-size: 0.85rem; margin: 5px 0 0 0; font-weight: 500;">
                                <i class="far fa-calendar-alt" style="margin-right: 5px;"></i>Ends: ${new Date(c.end_date).toLocaleDateString()} â€¢ 
                                <i class="fas fa-users" style="margin-left: 10px; margin-right: 5px;"></i>${c.participant_count} Registered
                            </p>
                        </div>
                    </div>
                    <div style="display: flex; gap: 10px;">
                        <button class="btn btn-outline" style="padding: 10px 20px; border-radius: 12px; font-weight: 600;" onclick="viewLeaderboard(${c.id}, '${c.title}')">Leaderboard</button>
                        <button class="btn btn-primary" style="padding: 10px 20px; border-radius: 12px; font-weight: 700;" onclick="joinComp(${c.id})">Join Now</button>
                    </div>
                </div>
            `).join('');
        } else {
            competitionsList.innerHTML = '<p>No active competitions at the moment.</p>';
        }
    };

    window.joinComp = async (id) => {
        const res = await PhysioAPI.joinCompetition(id);
        alert(res.message || res.error);
        loadCompetitions();
    };

    window.viewLeaderboard = async (id, title) => {
        const modal = document.getElementById('leaderboard-modal');
        const content = document.getElementById('leaderboard-content');
        document.getElementById('leaderboard-title').textContent = `${title} Leaderboard`;
        
        modal.style.display = 'block';
        content.innerHTML = '<div class="loading">Fetching current rankings...</div>';
        
        try {
            const data = await PhysioAPI.getLeaderboard(id);
            if (data && data.length > 0) {
                content.innerHTML = `
                    <table style="width: 100%; border-collapse: collapse; margin-top: 10px;">
                        <thead>
                            <tr style="text-align: left; border-bottom: 2px solid #eee;">
                                <th style="padding: 12px;">Rank</th>
                                <th style="padding: 12px;">Participant</th>
                                <th style="padding: 12px; text-align: right;">Points</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${data.map((p, index) => `
                                <tr style="border-bottom: 1px solid #f9f9f9; background: ${index === 0 ? '#FFF9C4' : (index === 1 ? '#F5F5F5' : (index === 2 ? '#EFEBE9' : 'transparent'))};">
                                    <td style="padding: 15px; font-weight: 800;">
                                        ${index === 0 ? 'ðŸ¥‡' : (index === 1 ? 'ðŸ¥ˆ' : (index === 2 ? 'ðŸ¥‰' : index + 1))}
                                    </td>
                                    <td style="padding: 15px;">
                                        <div style="font-weight:600;">${p.patient_name}</div>
                                    </td>
                                    <td style="padding: 15px; text-align: right; font-weight: 700; color: var(--primary);">${p.score}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            } else {
                content.innerHTML = '<p style="text-align: center; padding: 30px; color: var(--text-gray);">No data available yet. Be the first to join!</p>';
            }
        } catch (error) {
            content.innerHTML = '<p style="color: var(--accent-red); padding: 20px;">Failed to load leaderboard. Please try again.</p>';
        }
    };

    window.closeLeaderboard = () => {
        document.getElementById('leaderboard-modal').style.display = 'none';
    };

    // --- NEW: Reminders ---
    const remindersList = document.getElementById('reminders-list');
    const loadReminders = async () => {
        const rems = await PhysioAPI.getReminders();
        if (rems && rems.length > 0) {
            remindersList.innerHTML = rems.map(r => `
                <div class="fade-in" style="padding: 20px; border-bottom: 1px solid rgba(0,0,0,0.05);">
                    <div style="display: flex; align-items: start; justify-content: space-between;">
                        <div style="display: flex; align-items: center; gap: 15px;">
                            <input type="checkbox" ${r.is_completed ? 'checked' : ''} onchange="toggleReminder(${r.id}, this.checked)" style="width: 22px; height: 22px; cursor: pointer; accent-color: var(--primary);">
                            <div>
                                <div style="font-weight: 700; font-size: 1.1rem; ${r.is_completed ? 'text-decoration: line-through; color: var(--text-gray);' : ''}">${r.exercise_name}</div>
                                <div style="font-size: 0.85rem; color: var(--text-gray); margin-top: 4px;">
                                    <i class="far fa-clock"></i> ${r.scheduled_time} â€¢ 
                                    <span style="color: var(--primary); font-weight: 700;">${r.sets} sets x ${r.reps} reps</span>
                                </div>
                            </div>
                        </div>
                        <button class="btn btn-outline btn-sm" onclick="showExerciseDetails(${JSON.stringify(r).replace(/"/g, '&quot;')})" style="border-radius: 10px; padding: 5px 12px; font-size: 0.75rem;">View Instructions</button>
                    </div>
                </div>
            `).join('');
        } else {
            remindersList.innerHTML = '<p>You have no exercise reminders for today.</p>';
        }
    };

    window.toggleReminder = async (id, checked) => {
        await PhysioAPI.updateReminderStatus(id, checked);
        loadReminders();
        renderRoutinePreview(); // Update main tab too
    };

    window.showExerciseDetails = (reminder) => {
        const modal = document.createElement('div');
        modal.className = 'modal';
        modal.id = 'exercise-detail-modal';
        modal.style.display = 'block';
        modal.style.position = 'fixed';
        modal.style.zIndex = '3000';
        modal.style.left = '0';
        modal.style.top = '0';
        modal.style.width = '100%';
        modal.style.height = '100%';
        modal.style.backgroundColor = 'rgba(0,0,0,0.6)';
        modal.style.backdropFilter = 'blur(8px)';
        
        modal.innerHTML = `
            <div class="glass modal-content" style="max-width: 500px; margin: 100px auto; padding: 40px; border-radius: 32px; position: relative; background: white; box-shadow: 0 25px 50px rgba(0,0,0,0.3);">
                <button onclick="this.closest('.modal').remove()" style="position: absolute; right: 25px; top: 25px; background: #f5f5f5; border: none; width: 35px; height: 35px; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; transition: 0.3s;"><i class="fas fa-times"></i></button>
                <div style="text-align: center; margin-bottom: 25px;">
                    <div style="width: 70px; height: 70px; background: var(--primary-light); color: var(--primary); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 15px; font-size: 1.8rem;">
                        <i class="fas fa-person-running"></i>
                    </div>
                    <h2 style="font-size: 1.8rem; font-weight: 800; color: var(--text-black);">${reminder.exercise_name}</h2>
                    <p style="color: var(--primary); font-weight: 700; margin-top: 5px; font-size: 1.1rem;">${reminder.sets} sets x ${reminder.reps} reps</p>
                </div>
                
                <div style="margin-bottom: 30px; background: #fafafa; padding: 25px; border-radius: 20px; border: 1px solid #eee;">
                    <h4 style="margin-bottom: 12px; font-size: 1rem; color: var(--text-black); display: flex; align-items: center; gap: 8px;">
                        <i class="fas fa-info-circle" style="color: var(--primary);"></i> Instructions
                    </h4>
                    <p style="color: #555; line-height: 1.6; font-size: 0.95rem;">${reminder.description || 'Follow your regular routine. No specific instructions provided.'}</p>
                </div>

                ${reminder.video_url ? `
                    <a href="${reminder.video_url}" target="_blank" class="btn btn-outline" style="width: 100%; padding: 15px; border-radius: 15px; display: flex; align-items: center; justify-content: center; gap: 10px; margin-bottom: 20px; border-color: var(--primary); color: var(--primary);">
                        <i class="fab fa-youtube"></i> Watch Video Tutorial
                    </a>
                ` : ''}
                
                <button onclick="this.closest('.modal').remove()" class="btn btn-primary" style="width: 100%; padding: 18px; border-radius: 18px; font-weight: 800; font-size: 1rem; box-shadow: 0 10px 20px rgba(255, 107, 0, 0.2);">Got it!</button>
            </div>
        `;
        document.body.appendChild(modal);
    };

    const renderRoutinePreview = async () => {
        const preview = document.getElementById('routine-preview');
        const progress = document.getElementById('routine-progress');
        if (!preview || !progress) return;

        const rems = await PhysioAPI.getReminders();
        if (rems && rems.length > 0) {
            const completed = rems.filter(r => r.is_completed).length;
            progress.textContent = `${completed}/${rems.length}`;
            
            // Show only first 2 for preview
            preview.innerHTML = rems.slice(0, 2).map(r => `
                <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 12px; opacity: ${r.is_completed ? 0.6 : 1}">
                    <i class="fas ${r.is_completed ? 'fa-check-circle' : 'fa-circle'}" style="color: ${r.is_completed ? 'var(--secondary)' : 'var(--primary)'}; font-size: 0.9rem;"></i>
                    <div style="display: flex; flex-direction: column;">
                        <span style="font-weight: 600; ${r.is_completed ? 'text-decoration: line-through;' : ''}">${r.exercise_name}</span>
                        <span style="font-size: 0.75rem; color: var(--text-gray);">${r.sets} sets â€¢ ${r.scheduled_time}</span>
                    </div>
                </div>
            `).join('') + (rems.length > 2 ? `<p style="font-size: 0.7rem; color: var(--primary); font-weight: 600; cursor: pointer; margin-top: 10px;" onclick="document.querySelector('[data-tab=\'reminders\']').click()">+ ${rems.length - 2} more tasks</p>` : '');
        } else {
            progress.textContent = '0/0';
            preview.innerHTML = '<p style="color: var(--text-gray);">No exercises assigned today.</p>';
        }
    };

    // --- NEW: Manage Reminders Modal Logic ---
    window.openManageRemindersModal = async (patientId, patientName) => {
        const modal = document.getElementById('manage-reminders-modal');
        const nameEl = document.getElementById('manage-reminders-patient-name');
        const listEl = document.getElementById('manage-reminders-list');
        
        nameEl.textContent = patientName;
        listEl.innerHTML = '<div class="loading">Loading reminders...</div>';
        modal.dataset.patientId = patientId; // Store for refresh after delete
        modal.style.display = 'block';

        const rems = await PhysioAPI.getPatientReminders(patientId);
        
        if (rems && rems.length > 0) {
            const dayMap = {0: 'Mon', 1: 'Tue', 2: 'Wed', 3: 'Thu', 4: 'Fri', 5: 'Sat', 6: 'Sun'};
            listEl.innerHTML = rems.map(r => {
                const days = (r.days_of_week || '').split(',').map(d => dayMap[parseInt(d)]).filter(Boolean).join(', ');
                return `
                    <div class="fade-in" style="padding: 15px; border: 1px solid #eee; border-radius: 12px; margin-bottom: 15px; background: #fafafa;">
                        <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                            <div>
                                <h4 style="margin: 0 0 5px 0; color: var(--text-black); font-size: 1.1rem;">${r.exercise_name}</h4>
                                <div style="font-size: 0.85rem; color: var(--text-gray); display: flex; flex-direction: column; gap: 3px;">
                                    <span><i class="fas fa-dumbbell" style="width: 15px;"></i> ${r.sets} sets x ${r.reps} reps</span>
                                    <span><i class="far fa-clock" style="width: 15px;"></i> ${r.scheduled_time}</span>
                                    <span><i class="far fa-calendar-alt" style="width: 15px;"></i> ${days || 'Not set'}</span>
                                </div>
                            </div>
                            <button class="btn" style="background: none; border: 1px solid #ff5252; color: #ff5252; padding: 6px 12px; border-radius: 8px; font-size: 0.8rem; cursor: pointer; transition: 0.2s;" onmouseenter="this.style.background='#ff5252'; this.style.color='white';" onmouseleave="this.style.background='none'; this.style.color='#ff5252';" onclick="deleteAssignedReminder(${r.id})">
                                <i class="fas fa-trash-alt"></i> Delete
                            </button>
                        </div>
                    </div>
                `;
            }).join('');
        } else {
            listEl.innerHTML = '<p style="text-align: center; color: var(--text-gray); padding: 20px;">No reminders assigned to this patient.</p>';
        }
    };

    window.closeManageRemindersModal = () => {
        document.getElementById('manage-reminders-modal').style.display = 'none';
    };

    window.deleteAssignedReminder = async (reminderId) => {
        if (!confirm('Are you sure you want to delete this exercise reminder?')) return;
        
        const success = await PhysioAPI.deleteReminder(reminderId);
        if (success) {
            showToast('Reminder deleted successfully!');
            // Refresh list
            const modal = document.getElementById('manage-reminders-modal');
            const patientId = modal.dataset.patientId;
            const patientName = document.getElementById('manage-reminders-patient-name').textContent;
            window.openManageRemindersModal(patientId, patientName);
        } else {
            showToast('Failed to delete reminder', true);
        }
    };

    // --- NEW: Exercise Reminder Modal Logic ---
    window.openReminderModal = (patientId) => {
        document.getElementById('reminder-patient-id').value = patientId;
        document.getElementById('reminder-modal').style.display = 'block';
        // Reset chips
        document.querySelectorAll('.day-chip').forEach(c => c.classList.remove('selected'));
    };

    window.closeReminderModal = () => {
        document.getElementById('reminder-modal').style.display = 'none';
        document.getElementById('reminder-form').reset();
    };

    // Toggle day selection
    document.querySelectorAll('.day-chip').forEach(chip => {
        chip.addEventListener('click', () => {
            chip.classList.toggle('selected');
        });
    });

    const reminderForm = document.getElementById('reminder-form');
    if (reminderForm) {
        reminderForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const patientId = document.getElementById('reminder-patient-id').value;
            const exerciseName = document.getElementById('reminder-exercise-name').value;
            const description = document.getElementById('reminder-description').value;
            const sets = document.getElementById('reminder-sets').value || 3;
            const reps = document.getElementById('reminder-reps').value || 10;
            const videoUrl = document.getElementById('reminder-video-url').value;
            const time = document.getElementById('reminder-time').value;
            
            const selectedDays = Array.from(document.querySelectorAll('.day-chip.selected'))
                .map(c => parseInt(c.dataset.day))
                .sort((a,b) => a-b)
                .join(',');

            if (!selectedDays) {
                showToast('Please select at least one day.', true);
                return;
            }

            const res = await PhysioAPI.createExerciseReminder({
                user: patientId,
                exercise_name: exerciseName,
                description: description,
                sets: parseInt(sets),
                reps: parseInt(reps),
                video_url: videoUrl,
                scheduled_time: time,
                days_of_week: selectedDays,
                is_active: true
            });

            if (res && !res.error) {
                showToast('Exercise reminder assigned successfully!');
                closeReminderModal();
            } else {
                showToast(res.error || 'Failed to assign reminder', true);
            }
        });
    }

    // Trigger loads on tab switch
    sidebarLinks.forEach(link => {
        link.addEventListener('click', () => {
            const tab = link.dataset.tab;
            if (tab === 'health') loadHealthMetrics();
            if (tab === 'competitions') loadCompetitions();
            if (tab === 'reminders') loadReminders();
            if (tab === 'patients') loadPatients();
            if (tab === 'earnings') loadEarnings();
            if (tab === 'profile') loadTherapistProfile();
        });
    });

    const loadTherapistProfile = async () => {
        const profile = await PhysioAPI.getMyTherapistProfile();
        if (profile && !profile.error) {
            document.getElementById('prof-specialty').value = profile.specialty || '';
            document.getElementById('prof-price').value = profile.price || 500;
            document.getElementById('prof-experience').value = profile.experience || 0;
            document.getElementById('prof-hospital').value = profile.hospital || '';
            document.getElementById('prof-city').value = profile.city || '';
            document.getElementById('prof-area').value = profile.area || '';
            document.getElementById('prof-bio').value = profile.bio || '';
            document.getElementById('prof-services').value = profile.services || '';
        }
    };

    const saveProfileBtn = document.getElementById('save-profile-btn');
    if (saveProfileBtn) {
        saveProfileBtn.addEventListener('click', async () => {
            saveProfileBtn.disabled = true;
            saveProfileBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Saving...';
            
            const profileData = {
                specialty: document.getElementById('prof-specialty').value,
                price: parseInt(document.getElementById('prof-price').value),
                experience: parseInt(document.getElementById('prof-experience').value),
                hospital: document.getElementById('prof-hospital').value,
                city: document.getElementById('prof-city').value,
                area: document.getElementById('prof-area').value,
                bio: document.getElementById('prof-bio').value,
                services: document.getElementById('prof-services').value
            };

            const res = await PhysioAPI.updateTherapistProfile(profileData);
            saveProfileBtn.disabled = false;
            saveProfileBtn.textContent = 'Save Changes';

            if (res && !res.error) {
                showToast('Profile updated successfully!');
                // Update sidebar info
                document.getElementById('profile-specialization').textContent = profileData.specialty;
            } else {
                showToast(res.error || 'Failed to update profile', true);
            }
        });
    }
});
