/**
 * Home page JavaScript functionality
 */
(function() {
    'use strict';

    // Auto-redirect admin users to admin panel
    function handleAdminRedirect() {
        const shouldRedirect = document.body.dataset.redirectToAdmin === 'true';
        if (shouldRedirect) {
            window.location.href = '/admin';
        }
    }

    // Handle "Maybe Later" button for PRO upgrade
    function handleMaybeLaterButton() {
        const maybeLaterBtn = document.querySelector('[data-action="maybe-later"]');
        if (maybeLaterBtn) {
            maybeLaterBtn.addEventListener('click', function() {
                const proCard = this.closest('.card');
                if (proCard) {
                    proCard.style.display = 'none';
                }
            });
        }
    }

    // Initialize when DOM is ready
    document.addEventListener('DOMContentLoaded', function() {
        handleAdminRedirect();
        handleMaybeLaterButton();
    });
})();