/* JobPort - Main JavaScript */

// Navbar scroll effect
document.addEventListener('DOMContentLoaded', function () {
    const navbar = document.querySelector('.glass-nav');
    if (navbar) {
        window.addEventListener('scroll', function () {
            if (window.scrollY > 50) {
                navbar.style.background = 'rgba(10, 10, 26, 0.95)';
                navbar.style.boxShadow = '0 4px 30px rgba(0,0,0,0.5)';
            } else {
                navbar.style.background = 'rgba(10, 10, 26, 0.8)';
                navbar.style.boxShadow = 'none';
            }
        });
    }

    // Animate job cards on scroll using IntersectionObserver
    const cards = document.querySelectorAll('.job-card');
    if ('IntersectionObserver' in window && cards.length > 0) {
        const observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.style.opacity = '1';
                    entry.target.style.transform = 'translateY(0)';
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.1 });

        cards.forEach(function (card, index) {
            card.style.opacity = '0';
            card.style.transform = 'translateY(24px)';
            card.style.transition = 'opacity 0.5s ease ' + (index * 0.05) + 's, transform 0.5s ease ' + (index * 0.05) + 's';
            observer.observe(card);
        });
    }

    // Auto-dismiss flash alerts after 4 seconds
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s ease';
            alert.style.opacity = '0';
            setTimeout(function () { alert.remove(); }, 500);
        }, 4000);
    });

    // Drag & Drop upload area highlight
    const uploadArea = document.getElementById('uploadArea');
    if (uploadArea) {
        uploadArea.addEventListener('dragover', function (e) {
            e.preventDefault();
            uploadArea.style.borderColor = 'var(--accent-1)';
            uploadArea.style.background = 'rgba(102,126,234,0.08)';
        });
        uploadArea.addEventListener('dragleave', function () {
            uploadArea.style.borderColor = '';
            uploadArea.style.background = '';
        });
        uploadArea.addEventListener('drop', function (e) {
            e.preventDefault();
            uploadArea.style.borderColor = '';
            uploadArea.style.background = '';
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                const input = document.getElementById('resumeFile');
                if (input) {
                    input.files = files;
                    const fn = document.getElementById('uploadFilename');
                    if (fn) fn.textContent = '✓ ' + files[0].name;
                }
            }
        });
    }

    // Smooth stat counter animation
    const statNumbers = document.querySelectorAll('.stat-number');
    statNumbers.forEach(function (el) {
        const target = parseInt(el.textContent.replace(/\D/g, ''), 10);
        if (!isNaN(target) && target > 0) {
            let current = 0;
            const step = Math.ceil(target / 40);
            const suffix = el.textContent.replace(/[0-9]/g, '');
            const timer = setInterval(function () {
                current += step;
                if (current >= target) {
                    current = target;
                    clearInterval(timer);
                }
                el.textContent = current + suffix;
            }, 30);
        }
    });
});

// Confirm delete helper
function confirmDelete(msg) {
    return confirm(msg || 'Are you sure? This cannot be undone.');
}
