<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isEdit ? 'Edit Donor' : 'Register New Donor'} - LifeLine Blood Bank" />
<c:set var="adminActive" value="donors" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">${isEdit ? 'Edit Donor Information' : 'Register Voluntary Donor'}</h4>
            <span class="text-muted small">Validated demographic and blood group recording</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/donors" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Donors
        </a>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card card-lifeline p-4 p-md-5">
                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/donors/${isEdit ? 'edit' : 'new'}" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <c:if test="${isEdit}">
                            <input type="hidden" name="donorId" value="${donor.donorId}">
                        </c:if>

                        <div class="row g-3">
                            <div class="col-md-8">
                                <label for="fullName" class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="fullName" name="fullName" value="${donor.fullName}" required>
                                <div class="invalid-feedback">Full name is required.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="bloodGroup" class="form-label fw-semibold">Blood Group <span class="text-danger">*</span></label>
                                <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                    <option value="">Select Group</option>
                                    <c:forEach var="bg" items="${bloodGroups}">
                                        <option value="${bg}" ${donor.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Blood group is required.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="dateOfBirth" class="form-label fw-semibold">Date of Birth <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth" value="${donor.dateOfBirth}" required>
                                <div class="form-text">Must be 18 to 65 years old.</div>
                                <div class="invalid-feedback">Date of birth is required.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="gender" class="form-label fw-semibold">Gender <span class="text-danger">*</span></label>
                                <select class="form-select" id="gender" name="gender" required>
                                    <option value="">Select Gender</option>
                                    <option value="Male" ${donor.gender == 'Male' ? 'selected' : ''}>Male</option>
                                    <option value="Female" ${donor.gender == 'Female' ? 'selected' : ''}>Female</option>
                                    <option value="Other" ${donor.gender == 'Other' ? 'selected' : ''}>Other</option>
                                </select>
                                <div class="invalid-feedback">Gender is required.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="status" class="form-label fw-semibold">Status <span class="text-danger">*</span></label>
                                <select class="form-select" id="status" name="status" required>
                                    <option value="ACTIVE" ${donor.status == 'ACTIVE' || empty donor.status ? 'selected' : ''}>Active</option>
                                    <option value="INACTIVE" ${donor.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                                    <option value="DEFERRED" ${donor.status == 'DEFERRED' ? 'selected' : ''}>Deferred</option>
                                </select>
                            </div>

                            <div class="col-md-6">
                                <label for="phone" class="form-label fw-semibold">Phone Number <span class="text-danger">*</span></label>
                                <input type="tel" class="form-control" id="phone" name="phone" value="${donor.phone}" required placeholder="10-digit mobile">
                                <div class="invalid-feedback">Valid phone number is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="email" class="form-label fw-semibold">Email Address</label>
                                <input type="email" class="form-control" id="email" name="email" value="${donor.email}" placeholder="Optional email">
                            </div>

                            <div class="col-md-6">
                                <label for="city" class="form-label fw-semibold">City <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="city" name="city" value="${donor.city}" required>
                                <div class="invalid-feedback">City is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="address" class="form-label fw-semibold">Address</label>
                                <input type="text" class="form-control" id="address" name="address" value="${donor.address}" placeholder="Street address">
                            </div>

                            <div class="col-12">
                                <label for="notes" class="form-label fw-semibold">Medical / Administrative Notes</label>
                                <textarea class="form-control" id="notes" name="notes" rows="3" placeholder="Additional notes">${donor.notes}</textarea>
                            </div>

                            <div class="col-12 mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/admin/donors" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-blood">
                                    <i class="bi bi-check-circle me-1"></i> ${isEdit ? 'Save Changes' : 'Register Donor'}
                                </button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
