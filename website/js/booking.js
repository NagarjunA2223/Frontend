/**
 * Booking Flow Logic
 */
document.addEventListener('DOMContentLoaded', async () => {
    const urlParams = new URLSearchParams(window.location.search);
    const therapistId = urlParams.get('id');
    
    if (!therapistId) {
        window.location.href = 'search.html';
        return;
    }

    if (!PhysioAPI.isAuthenticated()) {
        window.location.href = `login.html?redirect=booking.html?id=${therapistId}`;
        return;
    }

    const therapistSummary = document.getElementById('therapist-summary');
    const summaryDetails = document.getElementById('summary-details');
    const slotGrid = document.getElementById('slot-grid');
    const bookingDate = document.getElementById('booking-date');
    const nextBtn = document.getElementById('next-to-step2');
    const bookingForm = document.getElementById('booking-form');

    let selectedTherapist = null;
    let selectedSlot = null;

    // Set min date to today
    const today = new Date().toISOString().split('T')[0];
    bookingDate.min = today;

    // Load Therapist Details
    const loadTherapist = async () => {
        const therapists = await PhysioAPI.getTherapists({ id: therapistId });
        if (therapists && therapists.length > 0) {
            selectedTherapist = therapists[0];
            therapistSummary.innerHTML = `
                <div class="therapist-image" style="width: 80px; height: 80px; font-size: 2rem;">
                    <i class="fas fa-user-md"></i>
                </div>
                <div>
                    <div class="therapist-specialty">${selectedTherapist.specialty}</div>
                    <h3 style="margin: 0;">Dr. ${selectedTherapist.name}</h3>
                    <div class="rating" style="font-size: 0.9rem;"><i class="fas fa-star"></i> ${selectedTherapist.rating || 'New'}</div>
                </div>
            `;
            updateSummary();
        } else {
            alert('Therapist not found');
            window.location.href = 'search.html';
        }
    };

    const updateSummary = () => {
        if (!selectedTherapist) return;
        
        summaryDetails.innerHTML = `
            <div class="price-row">
                <span>Session Fee</span>
                <span>₹${selectedTherapist.price}</span>
            </div>
            <div class="price-row">
                <span>Service Fee</span>
                <span>₹50</span>
            </div>
            ${selectedSlot ? `
            <div class="price-row" style="margin-top: 15px; color: var(--primary);">
                <span><i class="fas fa-calendar"></i> ${bookingDate.value}</span>
                <span><i class="fas fa-clock"></i> ${selectedSlot}</span>
            </div>
            ` : ''}
            <div class="total-row">
                <span>Total</span>
                <span>₹${parseInt(selectedTherapist.price) + 50}</span>
            </div>
        `;
    };

    // Slot selection
    bookingDate.addEventListener('change', async () => {
        if (!selectedTherapist) return;
        
        slotGrid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; padding: 20px;"><i class="fas fa-circle-notch fa-spin"></i> Checking availability...</div>';
        nextBtn.disabled = true;
        selectedSlot = null;
        updateSummary();

        const dateVal = new Date(bookingDate.value);
        // Monday=0, Tuesday=1 ... Sunday=6
        // getDay(): Sunday=0, Monday=1...
        const dayOfWeek = (dateVal.getDay() + 6) % 7; 
        
        try {
            const availability = await PhysioAPI.getAvailability(selectedTherapist.id);
            const dayAvail = availability.find(a => a.day_of_week === dayOfWeek && a.is_available);
            
            if (!dayAvail) {
                slotGrid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #dc3545; padding: 20px;">Therapist is not available on this day. Please select another date.</div>';
                return;
            }
            
            // Generate hourly slots
            // Backend format can be "09:00:00" or "09:00"
            const startHour = parseInt(dayAvail.start_time.split(':')[0]);
            const endHour = parseInt(dayAvail.end_time.split(':')[0]);
            
            const slots = [];
            for (let h = startHour; h < endHour; h++) {
                const period = h < 12 ? 'AM' : 'PM';
                const displayHour = h % 12 === 0 ? 12 : h % 12;
                const hourStr = displayHour < 10 ? '0' + displayHour : displayHour;
                slots.push(`${hourStr}:00 ${period}`);
            }
            
            if (slots.length === 0) {
                slotGrid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #dc3545; padding: 20px;">No time slots available for this day.</div>';
                return;
            }

            slotGrid.innerHTML = slots.map(slot => `<div class="slot-item">${slot}</div>`).join('');
            
            document.querySelectorAll('.slot-item').forEach(item => {
                item.addEventListener('click', () => {
                    document.querySelectorAll('.slot-item').forEach(s => s.classList.remove('selected'));
                    item.classList.add('selected');
                    selectedSlot = item.textContent;
                    nextBtn.disabled = false;
                    updateSummary();
                });
            });
        } catch (error) {
            console.error('Error loading availability:', error);
            slotGrid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; color: #dc3545; padding: 20px;">Error loading availability. Please try again.</div>';
        }
    });

    // Navigation
    nextBtn.addEventListener('click', () => {
        document.getElementById('step-1').classList.remove('active');
        document.getElementById('step-2').classList.add('active');
    });

    document.getElementById('prev-to-step1').addEventListener('click', () => {
        document.getElementById('step-2').classList.remove('active');
        document.getElementById('step-1').classList.add('active');
    });

    // Booking Submission
    bookingForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = bookingForm.querySelector('button[type="submit"]');
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-circle-notch fa-spin"></i> Processing...';

        const bookingData = {
            therapist_id: therapistId,
            date: bookingDate.value,
            time_slot: selectedSlot,
            patient_name: document.getElementById('patient-name').value,
            patient_age: document.getElementById('patient-age').value,
            patient_gender: document.getElementById('patient-gender').value,
            patient_address: document.getElementById('patient-address').value,
            condition: document.getElementById('condition').value,
            amount: parseInt(selectedTherapist.price) + 50
        };

        const result = await PhysioAPI.createBooking(bookingData);
        
        if (result && !result.error) {
            document.getElementById('step-2').classList.remove('active');
            document.getElementById('step-3').classList.add('active');
            window.scrollTo({ top: 0, behavior: 'smooth' });
        } else {
            alert(result.error || 'Failed to create booking');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Proceed to Payment';
        }
    });

    loadTherapist();
});
