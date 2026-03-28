/**
 * Search and Therapist List Logic
 */
document.addEventListener('DOMContentLoaded', () => {
    const listContainer = document.getElementById('therapist-list');
    const searchBtn = document.getElementById('search-btn');
    const queryInput = document.getElementById('search-query');
    const citySelect = document.getElementById('search-city');

    const loadTherapists = async () => {
        listContainer.innerHTML = '<div class="loading">Finding the best therapists for you...</div>';
        
        const filters = {};
        if (queryInput.value) filters.search = queryInput.value;
        if (citySelect.value) filters.city = citySelect.value;
        const areaInput = document.getElementById('search-area');
        if (areaInput && areaInput.value) filters.area = areaInput.value;

        const therapists = await PhysioAPI.getTherapists(filters);
        
        if (therapists && therapists.length > 0) {
            listContainer.innerHTML = therapists.map(t => `
                <div class="therapist-card glass fade-in">
                    <div class="therapist-image">
                        <i class="fas fa-user-md"></i>
                        <span class="therapist-price">₹${t.price}</span>
                    </div>
                    <div class="therapist-info">
                        <div class="therapist-specialty">${t.specialty}</div>
                        <h3>Dr. ${t.name}</h3>
                        ${(t.hospital || t.area) ? `
                            <div style="font-size: 0.8rem; color: var(--primary); margin-bottom: 8px; font-weight: 600;">
                                <i class="fas fa-hospital"></i> ${t.hospital || ''}${ (t.hospital && t.area) ? ', ' : ''}${t.area || ''}
                            </div>
                        ` : ''}
                        <p style="font-size: 0.85rem; color: var(--text-gray); margin-bottom: 15px;">${(t.bio || '').substring(0, 100)}${(t.bio || '').length > 100 ? '...' : ''}</p>
                        <div class="therapist-meta">
                            <span class="rating"><i class="fas fa-star"></i> ${t.rating || 'New'}</span>
                            <span class="experience">${t.experience || 0} yrs exp</span>
                        </div>
                        <button onclick="handleBooking(${t.id})" class="btn btn-primary" style="width: 100%; margin-top: 20px;">Book Session</button>
                    </div>
                </div>
            `).join('');
        } else {
            listContainer.innerHTML = `
                <div style="grid-column: 1/-1; text-align: center; padding: 40px;">
                    <i class="fas fa-user-slash" style="font-size: 3rem; color: var(--text-gray); margin-bottom: 20px; display: block;"></i>
                    <h3>No therapists found</h3>
                    <p>Try adjusting your search filters or searching in a different city.</p>
                </div>
            `;
        }
    };

    // Global booking handler
    window.handleBooking = (id) => {
        if (!PhysioAPI.isAuthenticated()) {
            alert('Please login to book a session');
            window.location.href = 'login.html';
            return;
        }
        window.location.href = `booking.html?id=${id}`;
    };

    if (searchBtn) {
        searchBtn.addEventListener('click', loadTherapists);
    }

    // Auto-load on enter key
    if (queryInput) {
        queryInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') loadTherapists();
        });
    }

    // Initial load
    loadTherapists();
});
