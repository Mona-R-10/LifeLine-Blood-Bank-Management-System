<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Donation #${donation.donationId} - LifeLine Blood Bank" />
<c:set var="adminActive" value="donations" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Donation Details</h4>
            <span class="text-muted small">Record ID #${donation.donationId}</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/donations" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Donations
        </a>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card card-lifeline p-4 text-center">
                    <div class="stock-badge-group mx-auto mb-3" style="width: 80px; height: 80px; line-height: 80px; font-size: 2rem;">
                        <c:out value="${donation.bloodGroup}"/>
                    </div>
                    <h4 class="fw-bold text-dark mb-1">${donation.unitsCollected} Unit(s) Collected</h4>
                    <span class="badge badge-status badge-approved mb-3"><c:out value="${donation.status}"/></span>

                    <div class="p-3 bg-light rounded-3 text-start small mt-3">
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Collection Date</span>
                            <span class="fw-bold">${donation.donationDate}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Screening Result</span>
                            <span class="badge bg-secondary">${donation.testedStatus}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1">
                            <span class="text-muted">Recorded By</span>
                            <span class="text-dark">${donation.recordedBy}</span>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
                <div class="card card-lifeline p-4">
                    <h5 class="fw-bold text-dark mb-3"><i class="bi bi-person-heart text-danger me-2"></i> Associated Donor Information</h5>
                    
                    <c:choose>
                        <c:when test="${not empty donor}">
                            <div class="row g-3">
                                <div class="col-sm-6">
                                    <label class="small text-muted">Donor Name</label>
                                    <div class="fs-6 fw-bold text-dark">
                                        <a href="${pageContext.request.contextPath}/admin/donors/view?id=${donor.donorId}" class="text-decoration-none">
                                            <c:out value="${donor.fullName}"/>
                                        </a>
                                    </div>
                                </div>
                                <div class="col-sm-6">
                                    <label class="small text-muted">Donor Phone</label>
                                    <div class="fs-6 fw-bold text-dark">${donor.phone}</div>
                                </div>
                                <div class="col-sm-6">
                                    <label class="small text-muted">City</label>
                                    <div class="fs-6 fw-bold text-dark">${donor.city}</div>
                                </div>
                                <div class="col-sm-6">
                                    <label class="small text-muted">Donor Age / Gender</label>
                                    <div class="fs-6 fw-bold text-dark">${donor.age} yrs / ${donor.gender}</div>
                                </div>
                                <div class="col-12">
                                    <label class="small text-muted">Donation Notes</label>
                                    <div class="p-3 bg-light rounded-3 small">
                                        <c:choose>
                                            <c:when test="${not empty donation.notes}">
                                                <c:out value="${donation.notes}"/>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted fst-italic">No additional notes recorded.</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-warning">Donor record no longer available or was removed.</div>
                        </c:otherwise>
                    </c:choose>

                    <div class="mt-4 pt-3 border-top">
                        <span class="small text-muted">
                            <i class="bi bi-shield-check text-success me-1"></i> Transaction verified. Inventory balance updated in database.
                        </span>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
