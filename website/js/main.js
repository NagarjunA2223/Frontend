document.addEventListener('DOMContentLoaded', async () => {
    const navbar = document.getElementById('navbar');
    const authOnly = document.querySelectorAll('.auth-only');
    const guestOnly = document.querySelectorAll('.guest-only');
    const logoutBtn = document.getElementById('logout-btn');
    const featuredList = document.getElementById('featured-therapists-list');
    
    // Auth State UI
    const updateAuthUI = () => {
        const isAuth = PhysioAPI.isAuthenticated();
        const user = PhysioAPI.getCurrentUser();
        
        authOnly.forEach(el => el.style.display = isAuth ? 'block' : 'none');
        guestOnly.forEach(el => el.style.display = isAuth ? 'none' : 'block');
        
        if (isAuth && user) {
            console.log(`Welcome back, ${user.name}`);
        }
    };
    
    updateAuthUI();

    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            PhysioAPI.logout();
        });
    }

    // Load Featured Therapists
    if (featuredList) {
        const therapists = await PhysioAPI.getTherapists({ ordering: '-rating', limit: 3 });
        if (therapists && therapists.length > 0) {
            featuredList.innerHTML = therapists.map(t => `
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
                        <a href="search.html?id=${t.id}" class="btn btn-primary" style="width: 100%; text-align: center; margin-top: 20px;">Book Now</a>
                    </div>
                </div>
            `).join('');
        } else {
            featuredList.innerHTML = '<p style="grid-column: 1/-1; text-align: center;">No therapists found. Please check back later.</p>';
        }
    }
    
    // Navbar scroll effect
    window.addEventListener('scroll', () => {
        if (window.scrollY > 50) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    });

    // Intersection Observer for fade-in animations
    const observerOptions = { threshold: 0.1 };
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
            }
        });
    }, observerOptions);

    document.querySelectorAll('.fade-in').forEach(el => observer.observe(el));

    // Smooth scroll for anchor links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            const href = this.getAttribute('href');
            if (href === '#') return;
            e.preventDefault();
            const target = document.querySelector(href);
            if (target) {
                target.scrollIntoView({ behavior: 'smooth' });
            }
        });
    });
});
