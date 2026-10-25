/**
 * LifeLine Blood Bank Management System - Client Side JavaScript
 */

document.addEventListener('DOMContentLoaded', function () {
    // Enable Bootstrap tooltips if any
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Auto dismiss alerts after 5 seconds
    const autoDismissAlerts = document.querySelectorAll('.alert-auto-dismiss');
    autoDismissAlerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });

    // Confirmation for Delete actions
    const deleteButtons = document.querySelectorAll('.btn-confirm-delete');
    deleteButtons.forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            const entity = btn.getAttribute('data-entity-name') || 'this record';
            if (!confirm(`Are you sure you want to delete ${entity}? This action cannot be undone.`)) {
                e.preventDefault();
            }
        });
    });

    // Form validation feedback styling
    const forms = document.querySelectorAll('.needs-validation');
    Array.prototype.slice.call(forms).forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
});

/**
 * Helper to populate and trigger the Blood Issue modal
 */
function openIssueModal(requestId, bloodGroup, remainingUnits, hospitalName) {
    const modalEl = document.getElementById('issueBloodModal');
    if (!modalEl) return;

    document.getElementById('modalRequestId').value = requestId;
    document.getElementById('modalBloodGroup').textContent = bloodGroup;
    document.getElementById('modalRemainingUnits').textContent = remainingUnits;
    document.getElementById('modalHospital').textContent = hospitalName;

    const unitsInput = document.getElementById('modalUnitsToIssue');
    unitsInput.max = remainingUnits;
    unitsInput.value = Math.min(1, remainingUnits);

    const modal = new bootstrap.Modal(modalEl);
    modal.show();
}
