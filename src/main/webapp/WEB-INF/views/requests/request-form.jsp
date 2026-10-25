<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Raise Blood Requisition - LifeLine Blood Bank" />
<c:set var="adminActive" value="requests" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Raise Blood Requisition</h4>
            <span class="text-muted small">Submit emergency or elective transfusion requisition</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/requests" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Requests
        </a>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card card-lifeline p-4 p-md-5">
                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/requests/new" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="row g-3">
                            <div class="col-12">
                                <label for="recipientId" class="form-label fw-semibold">Patient / Recipient <span class="text-danger">*</span></label>
                                <select class="form-select" id="recipientId" name="recipientId" required onchange="handleRecipientSelect(this)">
                                    <option value="">-- Choose Recipient from Registry --</option>
                                    <c:forEach var="rc" items="${recipients}">
                                        <option value="${rc.recipientId}" data-blood="${rc.bloodGroup}" data-hospital="${rc.hospitalName}"
                                                ${(selectedRecipient != null && selectedRecipient.recipientId == rc.recipientId) || (bloodRequest.recipientId == rc.recipientId) ? 'selected' : ''}>
                                            #${rc.recipientId} - ${rc.fullName} (${rc.bloodGroup}) - ${not empty rc.hospitalName ? rc.hospitalName : 'Independent'}
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Please select a recipient.</div>
                                <div class="form-text">
                                    New patient? <a href="${pageContext.request.contextPath}/admin/recipients/new" target="_blank">Register recipient first</a>.
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label for="bloodGroup" class="form-label fw-semibold">Required Blood Group <span class="text-danger">*</span></label>
                                <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                    <option value="">Select Blood Group</option>
                                    <c:forEach var="bg" items="${bloodGroups}">
                                        <option value="${bg}" 
                                                ${(selectedRecipient != null && selectedRecipient.bloodGroup == bg) || (bloodRequest.bloodGroup == bg) ? 'selected' : ''}>
                                            ${bg}
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Blood group is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="unitsRequested" class="form-label fw-semibold">Units Requested <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" id="unitsRequested" name="unitsRequested" 
                                       value="${bloodRequest.unitsRequested != null ? bloodRequest.unitsRequested : 1}" min="1" max="10" required>
                                <div class="invalid-feedback">Units requested must be at least 1.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="priority" class="form-label fw-semibold">Requisition Priority <span class="text-danger">*</span></label>
                                <select class="form-select" id="priority" name="priority" required>
                                    <option value="NORMAL" ${bloodRequest.priority == 'NORMAL' || empty bloodRequest.priority ? 'selected' : ''}>Normal (Elective surgical / scheduled care)</option>
                                    <option value="URGENT" ${bloodRequest.priority == 'URGENT' ? 'selected' : ''}>Urgent (Within 6-12 hours)</option>
                                    <option value="CRITICAL" ${bloodRequest.priority == 'CRITICAL' ? 'selected' : ''}>Critical (Immediate emergency / trauma dispatch)</option>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label for="hospitalName" class="form-label fw-semibold">Target Hospital / Ward</label>
                                <input type="text" class="form-control" id="hospitalName" name="hospitalName" 
                                       value="${selectedRecipient != null ? selectedRecipient.hospitalName : bloodRequest.hospitalName}" 
                                       placeholder="e.g. City Trauma Center, ICU Bed 4">
                            </div>

                            <div class="col-md-6">
                                <label for="requestDate" class="form-label fw-semibold">Requisition Date <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="requestDate" name="requestDate" 
                                       value="${bloodRequest.requestDate != null ? bloodRequest.requestDate : todayDate}" required>
                                <div class="invalid-feedback">Requisition date is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="notes" class="form-label fw-semibold">Clinical Justification / Diagnosis</label>
                                <input type="text" class="form-control" id="notes" name="notes" value="${bloodRequest.notes}" placeholder="e.g. Acute anemia, open cardiac bypass">
                            </div>

                            <div class="col-12 mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/admin/requests" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-navy">
                                    <i class="bi bi-clipboard2-plus-fill me-1"></i> Submit Blood Requisition
                                </button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<script>
function handleRecipientSelect(select) {
    const selectedOption = select.options[select.selectedIndex];
    const bloodGroup = selectedOption.getAttribute('data-blood');
    const hospital = selectedOption.getAttribute('data-hospital');
    if (bloodGroup) {
        document.getElementById('bloodGroup').value = bloodGroup;
    }
    if (hospital) {
        document.getElementById('hospitalName').value = hospital;
    }
}
</script>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
