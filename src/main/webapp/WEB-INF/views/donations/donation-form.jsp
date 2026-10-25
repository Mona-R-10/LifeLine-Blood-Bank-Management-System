<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Record Blood Donation - LifeLine Blood Bank" />
<c:set var="adminActive" value="donations" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Record Blood Donation</h4>
            <span class="text-muted small">Transactional collection entry and inventory synchronization</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/donations" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Donations
        </a>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card card-lifeline p-4 p-md-5">
                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/donations/new" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="row g-3">
                            <div class="col-md-12">
                                <label for="donorId" class="form-label fw-semibold">Select Registered Donor <span class="text-danger">*</span></label>
                                <select class="form-select" id="donorId" name="donorId" required onchange="handleDonorSelect(this)">
                                    <option value="">-- Choose Donor from Active Registry --</option>
                                    <c:forEach var="d" items="${donors}">
                                        <option value="${d.donorId}" data-blood="${d.bloodGroup}"
                                                ${(selectedDonor != null && selectedDonor.donorId == d.donorId) || (donation.donorId == d.donorId) ? 'selected' : ''}>
                                            #${d.donorId} - ${d.fullName} (${d.bloodGroup}) - Phone: ${d.phone}
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Please select a donor.</div>
                                <div class="form-text">
                                    Can't find donor? <a href="${pageContext.request.contextPath}/admin/donors/new" target="_blank">Register a new donor first</a>.
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label for="bloodGroup" class="form-label fw-semibold">Collected Blood Group <span class="text-danger">*</span></label>
                                <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                    <option value="">Select Blood Group</option>
                                    <c:forEach var="bg" items="${bloodGroups}">
                                        <option value="${bg}" 
                                                ${(selectedDonor != null && selectedDonor.bloodGroup == bg) || (donation.bloodGroup == bg) ? 'selected' : ''}>
                                            ${bg}
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Blood group is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="unitsCollected" class="form-label fw-semibold">Units Collected <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" id="unitsCollected" name="unitsCollected" 
                                       value="${donation.unitsCollected != null ? donation.unitsCollected : 1}" min="1" max="5" required>
                                <div class="form-text">Standard whole blood donation = 1 unit (~450ml).</div>
                                <div class="invalid-feedback">Must be at least 1 unit.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="donationDate" class="form-label fw-semibold">Collection Date <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="donationDate" name="donationDate" 
                                       value="${donation.donationDate != null ? donation.donationDate : todayDate}" required>
                                <div class="invalid-feedback">Collection date is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="status" class="form-label fw-semibold">Donation Acceptance Status <span class="text-danger">*</span></label>
                                <select class="form-select" id="status" name="status" required>
                                    <option value="APPROVED" ${donation.status == 'APPROVED' || empty donation.status ? 'selected' : ''}>
                                        Approved (Immediately adds to available inventory)
                                    </option>
                                    <option value="PENDING" ${donation.status == 'PENDING' ? 'selected' : ''}>
                                        Pending (Awaiting final lab signoff, stock unaffected)
                                    </option>
                                    <option value="REJECTED" ${donation.status == 'REJECTED' ? 'selected' : ''}>
                                        Rejected (Screening unfit, stock unaffected)
                                    </option>
                                </select>
                                <div class="form-text text-muted">Only APPROVED records increase live inventory balances.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="testedStatus" class="form-label fw-semibold">Infectious Disease Screening</label>
                                <select class="form-select" id="testedStatus" name="testedStatus">
                                    <option value="TESTED_SAFE" ${donation.testedStatus == 'TESTED_SAFE' || empty donation.testedStatus ? 'selected' : ''}>
                                        Tested Safe (HIV, HBV, HCV, Syphilis, Malaria Negative)
                                    </option>
                                    <option value="TESTING_PENDING" ${donation.testedStatus == 'TESTING_PENDING' ? 'selected' : ''}>
                                        Lab Screening Pending
                                    </option>
                                    <option value="REJECTED_UNFIT" ${donation.testedStatus == 'REJECTED_UNFIT' ? 'selected' : ''}>
                                        Reactive / Unfit for Transfusion
                                    </option>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label for="notes" class="form-label fw-semibold">Collection Notes</label>
                                <input type="text" class="form-control" id="notes" name="notes" value="${donation.notes}" placeholder="e.g. Voluntary walk-in, Camp bag #402">
                            </div>

                            <div class="col-12 mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/admin/donations" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-blood">
                                    <i class="bi bi-heart-pulse-fill me-1"></i> Commit &amp; Record Donation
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
function handleDonorSelect(select) {
    const selectedOption = select.options[select.selectedIndex];
    const bloodGroup = selectedOption.getAttribute('data-blood');
    if (bloodGroup) {
        document.getElementById('bloodGroup').value = bloodGroup;
    }
}
</script>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
