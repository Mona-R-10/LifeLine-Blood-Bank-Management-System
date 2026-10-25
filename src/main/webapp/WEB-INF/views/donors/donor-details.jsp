<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Donor Profile: ${donor.fullName} - LifeLine Blood Bank" />
<c:set var="adminActive" value="donors" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Donor Profile</h4>
            <span class="text-muted small">Donor ID #${donor.donorId}</span>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/donations/new?donorId=${donor.donorId}" class="btn btn-blood btn-sm shadow-sm">
                <i class="bi bi-heart-pulse-fill me-1"></i> Record Donation
            </a>
            <a href="${pageContext.request.contextPath}/admin/donors/edit?id=${donor.donorId}" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-pencil me-1"></i> Edit
            </a>
            <a href="${pageContext.request.contextPath}/admin/donors" class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-arrow-left me-1"></i> Back
            </a>
        </div>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="row g-4">
            <div class="col-lg-4">
                <div class="card card-lifeline p-4 text-center">
                    <div class="stock-badge-group mx-auto mb-3" style="width: 80px; height: 80px; line-height: 80px; font-size: 2rem;">
                        <c:out value="${donor.bloodGroup}"/>
                    </div>
                    <h4 class="fw-bold text-dark mb-1"><c:out value="${donor.fullName}"/></h4>
                    <span class="badge badge-status badge-${donor.status.toLowerCase()} mb-3"><c:out value="${donor.status}"/></span>

                    <div class="p-3 bg-light rounded-3 text-start small mt-3">
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Calculated Age</span>
                            <span class="fw-bold">${donor.age} years</span>
                        </div>
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Date of Birth</span>
                            <span>${donor.dateOfBirth}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Gender</span>
                            <span>${donor.gender}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1">
                            <span class="text-muted">Last Donated</span>
                            <span class="fw-bold text-danger">
                                ${not empty donor.lastDonationDate ? donor.lastDonationDate : 'No Record'}
                            </span>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
                <div class="card card-lifeline p-4">
                    <h5 class="fw-bold text-dark mb-3"><i class="bi bi-person-lines-fill text-danger me-2"></i> Contact &amp; Administrative Details</h5>
                    
                    <div class="row g-3">
                        <div class="col-sm-6">
                            <label class="small text-muted">Phone Number</label>
                            <div class="fs-6 fw-bold text-dark">${donor.phone}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Email Address</label>
                            <div class="fs-6 fw-bold text-dark">${not empty donor.email ? donor.email : 'N/A'}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">City</label>
                            <div class="fs-6 fw-bold text-dark">${donor.city}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Address</label>
                            <div class="fs-6 fw-bold text-dark">${not empty donor.address ? donor.address : 'N/A'}</div>
                        </div>
                        <div class="col-12">
                            <label class="small text-muted">Medical / Staff Notes</label>
                            <div class="p-3 bg-light rounded-3 small">
                                <c:choose>
                                    <c:when test="${not empty donor.notes}">
                                        <c:out value="${donor.notes}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted fst-italic">No additional notes recorded.</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Registered On</label>
                            <div class="small text-secondary">${donor.createdAt}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Last Profile Update</label>
                            <div class="small text-secondary">${donor.updatedAt}</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
