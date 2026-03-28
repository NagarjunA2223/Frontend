/**
 * Authentication Logic for PhysioTrack
 * Strong Password Validation Included
 */

// --- Password Strength Helpers ---
function checkPasswordStrength(password) {
    const rules = {
        length: password.length >= 8,
        upper: /[A-Z]/.test(password),
        lower: /[a-z]/.test(password),
        number: /[0-9]/.test(password),
        special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)
    };
    const score = Object.values(rules).filter(Boolean).length;
    return { rules, score };
}

function updatePasswordUI(password) {
    const { rules, score } = checkPasswordStrength(password);

    // Update rule indicators
    const ruleMap = {
        length: 'rule-length',
        upper: 'rule-upper',
        lower: 'rule-lower',
        number: 'rule-number',
        special: 'rule-special'
    };
    const ruleLabels = {
        length: 'At least 8 characters',
        upper: 'One uppercase letter (A-Z)',
        lower: 'One lowercase letter (a-z)',
        number: 'One number (0-9)',
        special: 'One special character (!@#$%^&*)'
    };

    for (const [key, elId] of Object.entries(ruleMap)) {
        const el = document.getElementById(elId);
        if (el) {
            if (rules[key]) {
                el.textContent = '✓ ' + ruleLabels[key];
                el.style.color = '#22c55e';
            } else {
                el.textContent = '✗ ' + ruleLabels[key];
                el.style.color = '#aaa';
            }
        }
    }

    // Update strength bars
    const colors = ['#e0e0e0', '#ef4444', '#f97316', '#eab308', '#22c55e', '#16a34a'];
    const barColor = colors[score] || '#e0e0e0';
    for (let i = 1; i <= 5; i++) {
        const bar = document.getElementById('str-bar-' + i);
        if (bar) {
            bar.style.background = i <= score ? barColor : '#e0e0e0';
        }
    }

    // Update strength text
    const textEl = document.getElementById('strength-text');
    if (textEl) {
        const labels = ['', 'Very Weak', 'Weak', 'Fair', 'Strong', 'Very Strong'];
        const textColors = ['', '#ef4444', '#f97316', '#eab308', '#22c55e', '#16a34a'];
        textEl.textContent = password.length > 0 ? labels[score] : '';
        textEl.style.color = textColors[score] || 'var(--text-gray)';
    }

    return score === 5; // All rules pass
}

function updateConfirmPasswordUI() {
    const password = document.getElementById('password')?.value || '';
    const confirm = document.getElementById('confirm-password')?.value || '';
    const msg = document.getElementById('password-match-msg');
    if (!msg) return false;

    if (confirm.length === 0) {
        msg.style.display = 'none';
        return false;
    }

    msg.style.display = 'block';
    if (password === confirm) {
        msg.textContent = '✓ Passwords match';
        msg.style.color = '#22c55e';
        return true;
    } else {
        msg.textContent = '✗ Passwords do not match';
        msg.style.color = '#ef4444';
        return false;
    }
}

function isPasswordValid() {
    const password = document.getElementById('password')?.value || '';
    const { score } = checkPasswordStrength(password);
    return score === 5;
}

// --- Main Auth Logic ---
document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const signupForm = document.getElementById('signup-form');
    const roleOptions = document.querySelectorAll('.role-option');
    let selectedRole = 'PATIENT';

    // Password strength live validation
    const passwordInput = document.getElementById('password');
    const confirmInput = document.getElementById('confirm-password');

    if (passwordInput && document.getElementById('password-strength')) {
        passwordInput.addEventListener('input', () => {
            updatePasswordUI(passwordInput.value);
            if (confirmInput) updateConfirmPasswordUI();
        });
    }
    if (confirmInput) {
        confirmInput.addEventListener('input', updateConfirmPasswordUI);
    }

    // Role Selection
    roleOptions.forEach(option => {
        option.addEventListener('click', () => {
            roleOptions.forEach(opt => opt.classList.remove('active'));
            option.classList.add('active');
            selectedRole = option.dataset.role;
            
            // Toggle therapist fields
            const therapistFields = document.getElementById('therapist-fields');
            if (therapistFields) {
                therapistFields.style.display = selectedRole === 'THERAPIST' ? 'block' : 'none';
                
                // Toggle required attributes for therapist fields
                const inputs = therapistFields.querySelectorAll('input');
                inputs.forEach(input => {
                    input.required = selectedRole === 'THERAPIST';
                });
            }
        });
    });

    // Login Handling
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;
            const submitBtn = loginForm.querySelector('button[type="submit"]');
            
            submitBtn.disabled = true;
            submitBtn.textContent = 'Logging in...';

            const result = await PhysioAPI.login(email, password, selectedRole);
            
            if (result.success) {
                window.location.href = result.user.role.toUpperCase() === 'THERAPIST' ? 'dashboard-therapist.html' : 'dashboard.html';
            } else {
                alert(result.error);
                submitBtn.disabled = false;
                submitBtn.textContent = 'Login';
            }
        });
    }

    // Signup Handling
    if (signupForm) {
        signupForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const name = document.getElementById('name').value;
            const email = document.getElementById('email').value;
            const phone = document.getElementById('phone').value;
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirm-password')?.value || '';
            const submitBtn = signupForm.querySelector('button[type="submit"]');

            // Strong password validation
            if (!isPasswordValid()) {
                alert('Please create a strong password that meets all the requirements:\n• At least 8 characters\n• One uppercase letter (A-Z)\n• One lowercase letter (a-z)\n• One number (0-9)\n• One special character (!@#$%^&*)');
                return;
            }

            // Confirm password check
            if (password !== confirmPassword) {
                alert('Passwords do not match. Please re-enter.');
                return;
            }

            submitBtn.disabled = true;
            submitBtn.textContent = 'Creating Account...';

            const signupData = {
                name,
                email,
                phone,
                password,
                role: selectedRole
            };

            // Add therapist fields if applicable
            if (selectedRole === 'THERAPIST') {
                signupData.specialty = document.getElementById('specialty').value;
                signupData.experience = parseInt(document.getElementById('experience').value);
                signupData.price = parseInt(document.getElementById('price').value);
                signupData.city = document.getElementById('city').value;
                signupData.area = document.getElementById('area').value;
                signupData.hospital = document.getElementById('hospital').value;
            }

            const result = await PhysioAPI.signup(signupData);

            if (result.success) {
                alert('Account created successfully! Please login.');
                window.location.href = 'login.html';
            } else {
                alert(result.error);
                submitBtn.disabled = false;
                submitBtn.textContent = 'Create Account';
            }
        });
    }
});
