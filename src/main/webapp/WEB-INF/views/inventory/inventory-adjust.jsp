<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Adjust Stock - LifeLine Blood Bank" />
<c:set var="adminActive" value="inventory" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Manual Stock Adjustment</h4>
            <span class="text-muted small">Transactional inventory modification with mandatory audit logging</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Inventory
        </a>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-7">
                <div class="card card-lifeline p-4 p-md-5">
                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/inventory/adjust" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="row g-3">
                            <div class="col-md-6">
                                <label for="bloodGroup" class="form-label fw-semibold">Target Blood Group <span class="text-danger">*</span></label>
                                <select class="form-select" id="bloodGroup" name="bloodGroup" required>
                                    <option value="">Select Blood Group</option>
                                    <c:forEach var="bg" items="${bloodGroups}">
                                        <option value="${bg}" ${selectedGroup == bg ? 'selected' : ''}>${bg}</option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">Please select a blood group.</div>
                            </div>

                            <div class="col-md-6">
                                <label for="deltaType" class="form-label fw-semibold">Adjustment Type <span class="text-danger">*</span></label>
                                <select class="form-select" id="deltaType" name="deltaType" required>
                                    <option value="ADD" ${deltaType == 'ADD' ? 'selected' : ''}>Add Stock (+ units)</option>
                                    <option value="REMOVE" ${deltaType == 'REMOVE' ? 'selected' : ''}>Deduct Stock (- units)</option>
                                </select>
                                <div class="invalid-feedback">Please select adjustment type.</div>
                            </div>

                            <div class="col-md-12">
                                <label for="units" class="form-label fw-semibold">Number of Units <span class="text-danger">*</span></label>
                                <input type="number" class="form-control" id="units" name="units" value="${units != null ? units : 1}" min="1" required>
                                <div class="form-text">Must be a positive integer. Negative inventory is strictly prohibited.</div>
                                <div class="invalid-feedback">Please enter valid unit count.</div>
                            </div>

                            <div class="col-12">
                                <label for="reason" class="form-label fw-semibold">Mandatory Audit Reason <span class="text-danger">*</span></label>
                                <textarea class="form-control" id="reason" name="reason" rows="3" required placeholder="Specify exact reason (e.g., Routine reconciliation, Unit spoiled/hemolyzed, Lab testing extraction...)">${reason}</textarea>
                                <div class="form-text">This justification will be permanently recorded in the immutable audit trail.</div>
                                <div class="invalid-feedback">A clear justification is mandatory for every manual stock adjustment.</div>
                            </div>

                            <div class="col-12 mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-blood">
                                    <i class="bi bi-shield-lock-fill me-1"></i> Execute Transactional Adjustment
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
