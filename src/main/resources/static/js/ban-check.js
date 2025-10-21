// Ban detection and notification system
(function() {
    'use strict';

    // Check if user is banned on AJAX requests
    function setupBanDetection() {
        // Override jQuery AJAX if available
        if (typeof $ !== 'undefined' && $.ajaxSetup) {
            $.ajaxSetup({
                error: function(xhr, status, error) {
                    if (xhr.status === 403 && xhr.responseJSON && xhr.responseJSON.banned) {
                        showBanNotification(xhr.responseJSON.message);
                        return;
                    }
                }
            });
        }

        // Override fetch API
        const originalFetch = window.fetch;
        window.fetch = function(...args) {
            return originalFetch.apply(this, args)
                .then(response => {
                    if (response.status === 403) {
                        return response.json().then(data => {
                            if (data.banned) {
                                showBanNotification(data.message);
                                throw new Error('User banned');
                            }
                            return response;
                        }).catch(() => response);
                    }
                    return response;
                });
        };
    }

    // Show ban notification
    function showBanNotification(message) {
        // Remove any existing ban notifications
        const existingNotification = document.getElementById('ban-notification');
        if (existingNotification) {
            existingNotification.remove();
        }

        // Create notification element
        const notification = document.createElement('div');
        notification.id = 'ban-notification';
        notification.className = 'alert alert-danger position-fixed';
        notification.style.cssText = `
            top: 20px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 9999;
            min-width: 400px;
            text-align: center;
            box-shadow: 0 4px 12px rgba(0,0,0,0.3);
        `;
        
        notification.innerHTML = `
            <i class="fas fa-ban me-2"></i>
            <strong>Account Banned:</strong> ${message || 'Your account has been banned. You will be logged out.'}
            <br><small>Any action will log you out automatically.</small>
        `;

        // Add to page
        document.body.appendChild(notification);

        // Auto-remove after 10 seconds and redirect to logout
        setTimeout(() => {
            window.location.href = '/logout';
        }, 5000);
    }

    // Intercept all form submissions and link clicks
    function interceptUserActions() {
        // Intercept form submissions
        document.addEventListener('submit', function(e) {
            if (document.getElementById('ban-notification')) {
                e.preventDefault();
                window.location.href = '/logout';
            }
        });

        // Intercept link clicks
        document.addEventListener('click', function(e) {
            if (document.getElementById('ban-notification') && e.target.tagName === 'A') {
                e.preventDefault();
                window.location.href = '/logout';
            }
        });

        // Intercept button clicks
        document.addEventListener('click', function(e) {
            if (document.getElementById('ban-notification') && e.target.tagName === 'BUTTON') {
                e.preventDefault();
                window.location.href = '/logout';
            }
        });
    }

    // Periodic ban check (every 30 seconds)
    function startPeriodicBanCheck() {
        setInterval(function() {
            fetch('/api/check-ban-status', {
                method: 'GET',
                credentials: 'same-origin'
            }).catch(() => {
                // Ignore errors - user might be logged out or network issues
            });
        }, 30000); // Check every 30 seconds
    }

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function() {
            setupBanDetection();
            interceptUserActions();
            startPeriodicBanCheck();
        });
    } else {
        setupBanDetection();
        interceptUserActions();
        startPeriodicBanCheck();
    }
})();