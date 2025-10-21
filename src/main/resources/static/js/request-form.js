/**
 * Service Request Form JavaScript functionality
 */
(function() {
    'use strict';

    let generateBtn, titleInput, descriptionTextarea, titleCharCounter;
    let userIsPremium, atRequestLimit, csrfToken, csrfHeaderName;

    // Initialize form elements and data
    function initializeElements() {
        generateBtn = document.getElementById('generateDescriptionBtn');
        titleInput = document.getElementById('title');
        descriptionTextarea = document.getElementById('description');
        titleCharCounter = document.getElementById('titleCharCounter');

        // Get data from HTML data attributes
        const body = document.body;
        userIsPremium = body.dataset.userIsPremium === 'true';
        atRequestLimit = body.dataset.atRequestLimit === 'true';

        // Get CSRF token and header name
        csrfToken = document.querySelector('input[name="_csrf"]')?.value || 
                   document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        csrfHeaderName = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';

        console.log('DEBUG: Elements initialized');
        console.log('User is premium:', userIsPremium);
        console.log('At request limit:', atRequestLimit);
    }

    // Real-time character counting and limit enforcement
    function setupCharacterCounter() {
        const maxLength = 120;
        
        function updateCharCounter() {
            const currentLength = titleInput.value.length;
            titleCharCounter.textContent = `${currentLength}/${maxLength}`;
            
            // Remove all classes first
            titleCharCounter.classList.remove('warning', 'danger');
            
            // Add appropriate class based on length
            if (currentLength >= maxLength) {
                titleCharCounter.classList.add('danger');
            } else if (currentLength >= maxLength - 10) {
                titleCharCounter.classList.add('warning');
            }
        }
        
        // Update counter on input
        titleInput.addEventListener('input', function() {
            // Hide error message when user starts typing
            const titleErrorMessage = document.getElementById('titleErrorMessage');
            if (!titleErrorMessage.classList.contains('d-none')) {
                titleErrorMessage.classList.add('d-none');
            }
            
            // Update character counter
            updateCharCounter();
        });
        
        // Prevent typing beyond limit (backup to maxlength attribute)
        titleInput.addEventListener('keydown', function(e) {
            const currentLength = titleInput.value.length;
            
            // Allow backspace, delete, arrow keys, etc.
            const allowedKeys = ['Backspace', 'Delete', 'ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Home', 'End', 'Tab'];
            
            if (currentLength >= maxLength && !allowedKeys.includes(e.key) && !e.ctrlKey && !e.metaKey) {
                e.preventDefault();
                
                // Show brief flash warning
                titleCharCounter.style.animation = 'none';
                titleCharCounter.offsetHeight; // Trigger reflow
                titleCharCounter.style.animation = 'flash 0.3s ease-in-out';
            }
        });
        
        // Initialize counter on page load
        updateCharCounter();
    }

    // Setup AI description generation
    function setupAIGeneration() {
        if (!generateBtn) {
            console.log('DEBUG: generateBtn not found!');
            return;
        }

        console.log('DEBUG: Adding event listener to generateBtn');
        generateBtn.addEventListener('click', async function() {
            console.log('DEBUG: Generate button clicked!');
            const title = titleInput.value.trim();
            const titleErrorMessage = document.getElementById('titleErrorMessage');
            
            // Hide any existing title error message
            titleErrorMessage.classList.add('d-none');
            
            // Check premium status first (client-side check for better UX)
            if (!userIsPremium) {
                showProUpgradeConfirmation();
                return;
            }
            
            // Validate title input
            if (!title) {
                // Show red error message above title field
                titleErrorMessage.classList.remove('d-none');
                titleInput.focus();
                
                // Auto-hide the error message after 5 seconds
                setTimeout(() => {
                    titleErrorMessage.classList.add('d-none');
                }, 5000);
                
                return;
            }
            
            // Show loading state
            setLoadingState(true);
            
            try {
                console.log('Sending request with title:', title);
                console.log('CSRF Token:', csrfToken);
                
                const headers = {
                    'Content-Type': 'application/json'
                };
                headers[csrfHeaderName] = csrfToken;
                
                const response = await fetch('/api/job-gen', {
                    method: 'POST',
                    headers: headers,
                    body: JSON.stringify({ title: title })
                });
                
                console.log('Response status:', response.status);
                console.log('Response ok:', response.ok);
                
                // Parse response JSON first
                let result;
                try {
                    result = await response.json();
                    console.log('Response result:', result);
                } catch (jsonError) {
                    console.log('Could not parse response as JSON:', jsonError);
                    showAlert('Server returned invalid response. Please try again.', 'danger');
                    return;
                }
                
                // Check if response is ok
                if (!response.ok) {
                    console.log('Response not ok, status:', response.status);
                    let errorMessage = 'Server error occurred. Please try again.';
                    
                    if (result && result.error) {
                        errorMessage = result.error;
                    }
                    
                    showAlert(errorMessage, getErrorType(response.status));
                    return;
                }
                
                if (result.data) {
                    // Success - populate description
                    descriptionTextarea.value = result.data;
                    
                    // Show success message with cache info
                    const cacheMsg = result.fromCache ? ' (from cache)' : '';
                    showAlert(`Description generated successfully${cacheMsg}!`, 'success');
                    
                    // Focus on description field
                    descriptionTextarea.focus();
                    
                } else if (result.error) {
                    // Handle specific errors
                    if (result.error === 'PREMIUM_REQUIRED') {
                        // Redirect to upgrade page for premium requirement
                        window.location.href = '/pro/upgrade';
                        return;
                    }
                    showAlert(result.error, getErrorType(response.status));
                } else {
                    showAlert('Unexpected response from server. Please try again.', 'danger');
                }
                
            } catch (error) {
                console.error('Error generating description:', error);
                console.log('Error name:', error.name);
                console.log('Error message:', error.message);
                console.log('Error type:', typeof error);
                
                // More comprehensive network error detection
                if (error.name === 'TypeError' || 
                    error.message.includes('fetch') || 
                    error.message.includes('network') ||
                    error.message.includes('Failed to fetch') ||
                    !navigator.onLine) {
                    showAlert('Network error. Please check your connection and try again.', 'danger');
                } else {
                    showAlert('Failed to generate description. Please try again later.', 'danger');
                }
            } finally {
                setLoadingState(false);
            }
        });
    }

    // Setup form submission handling for request limits
    function setupFormSubmission() {
        const form = document.querySelector('form');
        if (form && atRequestLimit) {
            form.addEventListener('submit', function(e) {
                e.preventDefault();
                showRequestLimitModal();
                return false;
            });
        }
    }

    // Utility functions
    function setLoadingState(loading) {
        if (loading) {
            generateBtn.disabled = true;
            generateBtn.innerHTML = '<i class="bi bi-hourglass-split me-2"></i>Generating...';
        } else {
            generateBtn.disabled = false;
            generateBtn.innerHTML = '<i class="bi bi-magic me-2"></i>Generate Description with AI';
        }
    }
    
    function getErrorType(status) {
        switch (status) {
            case 400: return 'warning';
            case 429: return 'info';
            case 502: 
            case 504: return 'warning';
            default: return 'danger';
        }
    }
    
    function showAlert(message, type) {
        // Remove existing alerts
        const existingAlerts = document.querySelectorAll('.ai-generation-alert');
        existingAlerts.forEach(alert => alert.remove());
        
        // Create new alert with fixed positioning for guaranteed visibility
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type} alert-dismissible ai-generation-alert`;
        alertDiv.style.cssText = `
            position: fixed;
            top: 20px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 9999;
            min-width: 400px;
            max-width: 600px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        `;
        
        alertDiv.innerHTML = `
            <i class="bi bi-${getAlertIcon(type)} me-2"></i>
            ${message}
            <button type="button" class="btn-close" onclick="this.parentElement.remove()" aria-label="Close"></button>
        `;
        
        // Insert at body level for guaranteed visibility
        document.body.appendChild(alertDiv);
        
        // Auto-dismiss after 8 seconds
        setTimeout(() => {
            if (alertDiv.parentNode) {
                alertDiv.remove();
            }
        }, 8000);
    }
    
    function getAlertIcon(type) {
        switch (type) {
            case 'success': return 'check-circle-fill';
            case 'warning': return 'exclamation-triangle-fill';
            case 'info': return 'info-circle-fill';
            case 'danger': return 'x-circle-fill';
            default: return 'info-circle-fill';
        }
    }
    
    function showProUpgradeConfirmation() {
        // Create modal backdrop
        const backdrop = document.createElement('div');
        backdrop.className = 'modal-backdrop fade show';
        backdrop.style.zIndex = '9998';
        
        // Create modal
        const modal = document.createElement('div');
        modal.className = 'modal fade show';
        modal.style.display = 'block';
        modal.style.zIndex = '9999';
        modal.setAttribute('tabindex', '-1');
        
        modal.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header bg-warning text-dark">
                        <h5 class="modal-title">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            PRO Feature Required
                        </h5>
                        <button type="button" class="btn-close" onclick="closeProModal()"></button>
                    </div>
                    <div class="modal-body">
                        <div class="alert alert-warning mb-3">
                            <i class="bi bi-info-circle-fill me-2"></i>
                            <strong>Warning:</strong> If you leave this page, all the information you've entered in this form will be lost.
                        </div>
                        <p class="mb-3">
                            <i class="bi bi-magic me-2 text-primary"></i>
                            The AI-powered description generator is a <strong>PRO feature</strong> that helps you create compelling service request descriptions automatically and conveniently.
                        </p>
                        <p class="mb-3">
                            <i class="bi bi-infinity me-2 text-primary"></i>
                            PRO users also get <strong>unlimited requests</strong> instead of being limited to only two requests.
                        </p>
                        <p class="mb-0">
                            Would you like to upgrade to PRO to access these features? You can always come back to complete this form later.
                        </p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" onclick="closeProModal()">
                            <i class="bi bi-x-circle me-2"></i>Stay Here
                        </button>
                        <button type="button" class="btn btn-warning" onclick="goToProUpgrade()">
                            <i class="bi bi-crown me-2"></i>Upgrade to PRO
                        </button>
                    </div>
                </div>
            </div>
        `;
        
        // Add to page
        document.body.appendChild(backdrop);
        document.body.appendChild(modal);
        
        // Store references for cleanup
        window.proModalBackdrop = backdrop;
        window.proModal = modal;
        
        // Prevent body scroll
        document.body.style.overflow = 'hidden';
    }

    // Request limit modal functions
    function showRequestLimitModal() {
        // Create modal backdrop
        const backdrop = document.createElement('div');
        backdrop.className = 'modal-backdrop fade show';
        backdrop.style.zIndex = '1040';
        document.body.appendChild(backdrop);
        
        // Create modal
        const modal = document.createElement('div');
        modal.className = 'modal fade show';
        modal.style.display = 'block';
        modal.style.zIndex = '1050';
        modal.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header bg-warning text-dark">
                        <h5 class="modal-title">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            Request Limit Reached
                        </h5>
                        <button type="button" class="btn-close" onclick="closeRequestLimitModal()"></button>
                    </div>
                    <div class="modal-body">
                        <div class="text-center mb-3">
                            <i class="bi bi-infinity display-4 text-warning"></i>
                        </div>
                        <p class="mb-3">
                            <i class="bi bi-info-circle me-2 text-primary"></i>
                            You've reached your limit of <strong>2 active requests</strong>. Non-Pro users can have a maximum of 2 requests that are not closed.
                        </p>
                        <p class="mb-3">
                            <i class="bi bi-magic me-2 text-primary"></i>
                            Upgrade to <strong>PRO</strong> to get unlimited requests and AI-powered description generation.
                        </p>
                        <p class="mb-0">
                            Would you like to upgrade to PRO to create unlimited requests?
                        </p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" onclick="goBackToRequests()">
                            <i class="bi bi-arrow-left me-2"></i>Back to My Requests
                        </button>
                        <button type="button" class="btn btn-warning" onclick="goToProUpgradeFromRequestForm()">
                            <i class="bi bi-crown me-2"></i>Upgrade to PRO
                        </button>
                    </div>
                </div>
            </div>
        `;
        
        document.body.appendChild(modal);
        
        // Prevent body scroll
        document.body.style.overflow = 'hidden';
    }

    // Modal control functions
    function closeProModal() {
        if (window.proModalBackdrop) {
            window.proModalBackdrop.remove();
        }
        if (window.proModal) {
            window.proModal.remove();
        }
        
        // Restore body scroll
        document.body.style.overflow = '';
        
        // Clean up references
        window.proModalBackdrop = null;
        window.proModal = null;
    }
    
    function goToProUpgrade() {
        closeProModal();
        window.location.href = '/pro/upgrade';
    }

    function closeRequestLimitModal() {
        // Remove modal and backdrop
        const modal = document.querySelector('.modal.show');
        const backdrop = document.querySelector('.modal-backdrop');
        
        if (modal) modal.remove();
        if (backdrop) backdrop.remove();
        
        // Restore body scroll
        document.body.style.overflow = '';
    }
    
    function goBackToRequests() {
        closeRequestLimitModal();
        window.location.href = '/requests';
    }
    
    function goToProUpgradeFromRequestForm() {
        closeRequestLimitModal();
        window.location.href = '/pro/upgrade';
    }

    // Make functions globally accessible for onclick handlers
    window.closeProModal = closeProModal;
    window.goToProUpgrade = goToProUpgrade;
    window.showRequestLimitModal = showRequestLimitModal;
    window.closeRequestLimitModal = closeRequestLimitModal;
    window.goBackToRequests = goBackToRequests;
    window.goToProUpgradeFromRequestForm = goToProUpgradeFromRequestForm;

    // Initialize when DOM is ready
    document.addEventListener('DOMContentLoaded', function() {
        initializeElements();
        
        if (titleInput && titleCharCounter) {
            setupCharacterCounter();
        }
        
        if (generateBtn) {
            setupAIGeneration();
        }
        
        setupFormSubmission();
        
        // Check if user has reached request limit and show modal after functions are defined
        if (atRequestLimit) {
            // Use setTimeout to ensure modal functions are available
            setTimeout(() => {
                if (typeof showRequestLimitModal === 'function') {
                    showRequestLimitModal();
                }
            }, 100);
        }
    });
})();