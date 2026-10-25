<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isEdit ? 'Edit Recipient' : 'Register New Recipient'} - LifeLine Blood Bank" />
<c:set var="adminActive" value="recipients" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">${isEdit ? 'Edit Recipient Details' : 'Register New Recipient / Patient'}</h4>
            <span class="text-muted small">Record transfusion patient and medical institution</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/recipients" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Recipients
        </a>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card card-lifeline p-4 p-md-5">
                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/recipients/${isEdit ? 'edit' : 'new'}" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <c:if test="${isEdit}">
                            <input type="hidden" name="recipientId" value="${recipient.recipientId}">
                        </c:if>

                        <div class="row g-3">
                            <div class="col-md-8">
                                <label for="fullName" class="form-label fw-semibold">Patient / Recipient Name <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="fullName" name="fullName" value="${recipient.fullName}" required placeholder="Full Name">
                                <div class="invalid-feedback">Full name is required.</div>
                            </div>

                            <div class="col-md-4">
                                <label for="bloodGroup" class="form-label fw-semibold">Required Blood Group <span class="text-danger">*</span></label>
                                <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                    <option value="">Select Group</option>
                                    <c:forEach var="bg" items="${bloodGroups}">
                                        <option value="${bg}" ${recipient.bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Required blood group is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="phone" class="form-label fw-semibold">Contact Phone Number <span class="text-danger">*</span></label>
                                <input type="tel" class="form-control" id="phone" name="phone" value="${recipient.phone}" required placeholder="10-digit mobile number">
                                <div class="invalid-feedback">Valid phone number is required.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="hospitalName" class="form-label fw-semibold">Hospital / Institution Name</label>
                                <input type="text" class="form-control" id="hospitalName" name="hospitalName" value="${recipient.hospitalName}" placeholder="e.g. City General Hospital">
                            </div>

                            <div class="col-md-6">
                                <label for="city" class="form-label fw-semibold">City <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="city" name="city" value="${recipient.city}" required placeholder="e.g. Mumbai">
                                <div class="invalid-feedback">City is required.</div>
                            </div>

                            <div class="col-md-3">
                                <label for="requestDate" class="form-label fw-semibold">Date Registered <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="requestDate" name="requestDate" 
                                       value="${recipient.requestDate != null ? recipient.requestDate : pageContext.request.session.creationTime}" required>
                                <div class="invalid-feedback">Registration date is required.</div>
                            </div>

                            <div class="col-md-3">
                                <label for="status" class="form-label fw-semibold">Status <span class="text-danger">*</span></label>
                                <select class="form-select" id="status" name="status" required>
                                    <option value="ACTIVE" ${recipient.status == 'ACTIVE' || empty recipient.status ? 'selected' : ''}>Active</option>
                                    <option value="INACTIVE" ${recipient.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                                </select>
                            </div>

                            <div class="col-12">
                                <label for="notes" class="form-label fw-semibold">Medical Case / Clinical Diagnosis Notes</label>
                                <textarea class="form-control" id="notes" name="notes" rows="3" placeholder="Condition, surgical notes, attending physician...">${recipient.notes}</textarea>
                            </div>

                            <div class="col-12 mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/admin/recipients" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-navy">
                                    <i class="bi bi-check-circle me-1"></i> ${isEdit ? 'Save Changes' : 'Register Recipient'}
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
