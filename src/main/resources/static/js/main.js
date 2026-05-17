/* ============================================================
   SMART HOSTEL MANAGEMENT SYSTEM — MAIN JAVASCRIPT
   ============================================================ */

document.addEventListener('DOMContentLoaded', function () {

    // ── Sidebar Toggle ────────────────────────────────────────
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar       = document.getElementById('sidebar');

    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function () {
            if (window.innerWidth <= 768) {
                sidebar.classList.toggle('mobile-open');
            } else {
                sidebar.classList.toggle('collapsed');
            }
        });
    }

    // ── Close sidebar on outside click (mobile) ───────────────
    document.addEventListener('click', function (e) {
        if (window.innerWidth <= 768 && sidebar &&
            !sidebar.contains(e.target) &&
            sidebarToggle && !sidebarToggle.contains(e.target)) {
            sidebar.classList.remove('mobile-open');
        }
    });

    // ── Auto-dismiss alerts after 5 seconds ───────────────────
    document.querySelectorAll('.alert.alert-success, .alert.alert-danger').forEach(function (alert) {
        if (alert.classList.contains('alert-dismissible')) {
            setTimeout(function () {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
                if (bsAlert) bsAlert.close();
            }, 5000);
        }
    });

    // ── CSRF token helper for fetch requests ──────────────────
    const csrfToken  = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    window.fetchWithCsrf = function (url, options = {}) {
        options.headers = options.headers || {};
        if (csrfHeader && csrfToken) {
            options.headers[csrfHeader] = csrfToken;
        }
        options.headers['Content-Type'] = options.headers['Content-Type'] || 'application/json';
        return fetch(url, options);
    };

    // ── Confirm delete helper ─────────────────────────────────
    window.confirmAction = function (message, formId) {
        if (confirm(message)) {
            document.getElementById(formId).submit();
        }
    };

    // ── Active nav link highlighting ──────────────────────────
    const currentPath = window.location.pathname;
    document.querySelectorAll('.sidebar-link').forEach(function (link) {
        if (link.getAttribute('href') && currentPath.startsWith(link.getAttribute('href'))) {
            link.classList.add('active');
        }
    });

    // ── Tooltip initialization ────────────────────────────────
    document.querySelectorAll('[title]').forEach(function (el) {
        new bootstrap.Tooltip(el, { trigger: 'hover', placement: 'top' });
    });

    // ── Table row click to navigate ───────────────────────────
    document.querySelectorAll('tr[data-href]').forEach(function (row) {
        row.style.cursor = 'pointer';
        row.addEventListener('click', function () {
            window.location.href = row.getAttribute('data-href');
        });
    });

    // ── Password strength indicator ───────────────────────────
    const passwordField = document.getElementById('passwordField') ||
                          document.querySelector('input[name="password"]');
    const strengthBar   = document.getElementById('passwordStrength');

    if (passwordField && strengthBar) {
        passwordField.addEventListener('input', function () {
            const val = passwordField.value;
            let strength = 0;
            if (val.length >= 6)  strength++;
            if (val.length >= 10) strength++;
            if (/[A-Z]/.test(val)) strength++;
            if (/[0-9]/.test(val)) strength++;
            if (/[^A-Za-z0-9]/.test(val)) strength++;

            const colors = ['#ef4444', '#f59e0b', '#f59e0b', '#22c55e', '#16a34a'];
            const widths = [20, 40, 60, 80, 100];
            strengthBar.style.width  = (widths[strength - 1] || 0) + '%';
            strengthBar.style.background = colors[strength - 1] || '#e5e7eb';
        });
    }

    // ── Fee payment modal pre-fill ─────────────────────────────
    document.querySelectorAll('[data-fee-id]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const feeId  = btn.getAttribute('data-fee-id');
            const amount = btn.getAttribute('data-amount');
            const feeInput = document.getElementById('payFeeId');
            const amtInput = document.getElementById('payAmount');
            if (feeInput) feeInput.value = feeId;
            if (amtInput) amtInput.value = amount;
        });
    });

    // ── Search with debounce ──────────────────────────────────
    const searchInput = document.querySelector('input[name="search"]');
    if (searchInput) {
        let debounceTimer;
        searchInput.addEventListener('input', function () {
            clearTimeout(debounceTimer);
            debounceTimer = setTimeout(function () {
                const form = searchInput.closest('form');
                if (form && searchInput.value.length !== 1) {
                    form.submit();
                }
            }, 500);
        });
    }

    // ── Date field default to today ───────────────────────────
    document.querySelectorAll('input[type="date"][data-default-today]').forEach(function (el) {
        if (!el.value) {
            el.value = new Date().toISOString().split('T')[0];
        }
    });

    // ── Copy receipt number ───────────────────────────────────
    document.querySelectorAll('[data-copy]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const text = btn.getAttribute('data-copy');
            navigator.clipboard.writeText(text).then(function () {
                const original = btn.innerHTML;
                btn.innerHTML = '<i class="bi bi-check2"></i> Copied!';
                setTimeout(function () { btn.innerHTML = original; }, 2000);
            });
        });
    });

});

/* ── Utility: format currency ─────────────────────────────── */
function formatINR(amount) {
    return new Intl.NumberFormat('en-IN', {
        style: 'currency', currency: 'INR', maximumFractionDigits: 0
    }).format(amount);
}

/* ── Utility: show toast notification ────────────────────── */
function showToast(message, type = 'success') {
    const container = document.getElementById('toastContainer') ||
        (() => {
            const c = document.createElement('div');
            c.id = 'toastContainer';
            c.style.cssText = 'position:fixed;top:20px;right:20px;z-index:9999;display:flex;flex-direction:column;gap:8px;';
            document.body.appendChild(c);
            return c;
        })();

    const toast = document.createElement('div');
    toast.className = `alert alert-${type} alert-dismissible fade show shadow-lg py-2 px-3`;
    toast.style.cssText = 'min-width:260px;font-size:13px;border-radius:10px;';
    toast.innerHTML = `
        <i class="bi bi-${type === 'success' ? 'check-circle-fill' : 'exclamation-triangle-fill'} me-2"></i>
        ${message}
        <button type="button" class="btn-close btn-close-sm" data-bs-dismiss="alert"></button>
    `;
    container.appendChild(toast);
    setTimeout(() => { if (toast.parentNode) toast.remove(); }, 4000);
}
