<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Become a Blood Donor - LifeLine Blood Bank" />
<c:set var="activePage" value="donate" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="py-5 bg-white border-bottom">
    <div class="container">
        <span class="badge bg-danger bg-opacity-10 text-danger px-3 py-2 rounded-pill fw-bold mb-2">Voluntary Donor Network</span>
        <h1 class="fw-bold text-dark display-5">Become a Life-Saving Donor</h1>

    </div>
</div>

<div class="container py-5">
    <div class="row g-5">
        <div class="col-lg-7">
            <div class="card card-lifeline p-4 p-md-5 shadow-sm">
                <h4 class="fw-bold text-dark mb-4">
                    <i class="bi bi-person-heart text-danger me-2"></i> Voluntary Donor Registration
                </h4>

                <c:if test="${param.success == 'true'}">
                    <div class="alert alert-success d-flex align-items-center gap-2 mb-4" role="alert">
                        <i class="bi bi-check-circle-fill fs-4"></i>
                        <div>
                            <strong>Thank you for registering!</strong> Your voluntary donor profile has been recorded in our LifeLine database.
                        </div>
                    </div>
                </c:if>

                <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                <form action="${pageContext.request.contextPath}/register-donor" method="post" class="needs-validation" novalidate>
                    <!-- CSRF Security Token -->
                    <input type="hidden" name="csrfToken" value="${csrfToken}">

                    <div class="row g-3">
                        <div class="col-12">
                            <label for="fullName" class="form-label fw-semibold">Full Name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="fullName" name="fullName" value="${donor.fullName}" required placeholder="e.g. John Doe">
                            <div class="invalid-feedback">Please enter your full name.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="dateOfBirth" class="form-label fw-semibold">Date of Birth <span class="text-danger">*</span></label>
                            <input type="date" class="form-control" id="dateOfBirth" name="dateOfBirth" value="${dobStr}" required>
                            <div class="form-text">Must be between 18 and 65 years old.</div>
                            <div class="invalid-feedback">Please provide your date of birth.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="gender" class="form-label fw-semibold">Gender <span class="text-danger">*</span></label>
                            <select class="form-select" id="gender" name="gender" required>
                                <option value="">Select Gender</option>
                                <option value="Male" ${donor.gender == 'Male' ? 'selected' : ''}>Male</option>
                                <option value="Female" ${donor.gender == 'Female' ? 'selected' : ''}>Female</option>
                                <option value="Other" ${donor.gender == 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                            <div class="invalid-feedback">Please select your gender.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="bloodGroup" class="form-label fw-semibold">Blood Group <span class="text-danger">*</span></label>
                            <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                <option value="">Select Blood Group</option>
                                <c:forEach var="bg" items="${bloodGroups}">
                                    <option value="${bg}" ${donor.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">Please select your blood group.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="phone" class="form-label fw-semibold">Phone Number <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" id="phone" name="phone" value="${donor.phone}" required placeholder="10-digit mobile number">
                            <div class="invalid-feedback">Please enter a valid phone number.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="email" class="form-label fw-semibold">Email Address</label>
                            <input type="email" class="form-control" id="email" name="email" value="${donor.email}" placeholder="john@example.com">
                            <div class="invalid-feedback">Please enter a valid email address.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="city" class="form-label fw-semibold">City <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="city" name="city" value="${donor.city}" required placeholder="e.g. Mumbai">
                            <div class="invalid-feedback">Please enter your city.</div>
                        </div>

                        <div class="col-12">
                            <label for="address" class="form-label fw-semibold">Residential Address</label>
                            <input type="text" class="form-control" id="address" name="address" value="${donor.address}" placeholder="Street, apartment, or landmark">
                        </div>

                        <div class="col-12">
                            <label for="notes" class="form-label fw-semibold">Optional Notes / Preferred Contact Hours</label>
                            <textarea class="form-control" id="notes" name="notes" rows="2" placeholder="e.g. Preferred call after 5 PM">${donor.notes}</textarea>
                        </div>

                        <div class="col-12 mt-4">
                            <button type="submit" class="btn btn-blood btn-lg w-100">
                                <i class="bi bi-heart-fill me-2"></i> Submit Voluntary Registration
                            </button>
                        </div>
                    </div>
                </form>
            </div>
        </div>

        <div class="col-lg-5">
            <div class="card card-lifeline p-4 mb-4">
                <h5 class="fw-bold text-dark mb-3"><i class="bi bi-shield-check text-success me-2"></i> Eligibility Quick Checklist</h5>
                <ul class="list-unstyled small text-secondary">
                    <li class="mb-3 d-flex align-items-start gap-2">
                        <i class="bi bi-check2-circle text-success fs-5"></i>
                        <div><strong>Age:</strong> You are between 18 and 65 years of age.</div>
                    </li>
                    <li class="mb-3 d-flex align-items-start gap-2">
                        <i class="bi bi-check2-circle text-success fs-5"></i>
                        <div><strong>Weight:</strong> You weigh at least 50 kg (110 lbs).</div>
                    </li>
                    <li class="mb-3 d-flex align-items-start gap-2">
                        <i class="bi bi-check2-circle text-success fs-5"></i>
                        <div><strong>Good General Health:</strong> You feel well and are free from active infections or fever.</div>
                    </li>
                    <li class="mb-3 d-flex align-items-start gap-2">
                        <i class="bi bi-check2-circle text-success fs-5"></i>
                        <div><strong>Donation Interval:</strong> At least 90 days have elapsed since your last whole blood donation.</div>
                    </li>
                </ul>


            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
