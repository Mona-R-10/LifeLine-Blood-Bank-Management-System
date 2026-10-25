<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Recipient: ${recipient.fullName} - LifeLine Blood Bank" />
<c:set var="adminActive" value="recipients" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Recipient Profile</h4>
            <span class="text-muted small">Recipient ID #${recipient.recipientId}</span>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/requests/new?recipientId=${recipient.recipientId}" class="btn btn-navy btn-sm shadow-sm">
                <i class="bi bi-clipboard2-plus-fill me-1"></i> Raise Blood Request
            </a>
            <a href="${pageContext.request.contextPath}/admin/recipients/edit?id=${recipient.recipientId}" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-pencil me-1"></i> Edit
            </a>
            <a href="${pageContext.request.contextPath}/admin/recipients" class="btn btn-outline-secondary btn-sm">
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
                        <c:out value="${recipient.bloodGroup}"/>
                    </div>
                    <h4 class="fw-bold text-dark mb-1"><c:out value="${recipient.fullName}"/></h4>
                    <span class="badge badge-status badge-${recipient.status.toLowerCase()} mb-3"><c:out value="${recipient.status}"/></span>

                    <div class="p-3 bg-light rounded-3 text-start small mt-3">
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Required Group</span>
                            <span class="fw-bold text-danger">${recipient.bloodGroup}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1 border-bottom">
                            <span class="text-muted">Registration Date</span>
                            <span>${recipient.requestDate}</span>
                        </div>
                        <div class="d-flex justify-content-between py-1">
                            <span class="text-muted">Hospital</span>
                            <span class="fw-bold">${not empty recipient.hospitalName ? recipient.hospitalName : 'Independent'}</span>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-lg-8">
                <div class="card card-lifeline p-4">
                    <h5 class="fw-bold text-dark mb-3"><i class="bi bi-person-lines-fill text-danger me-2"></i> Clinical &amp; Contact Information</h5>

                    <div class="row g-3">
                        <div class="col-sm-6">
                            <label class="small text-muted">Contact Phone</label>
                            <div class="fs-6 fw-bold text-dark">${recipient.phone}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">City</label>
                            <div class="fs-6 fw-bold text-dark">${recipient.city}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Hospital / Institution</label>
                            <div class="fs-6 fw-bold text-dark">${not empty recipient.hospitalName ? recipient.hospitalName : 'Independent Case'}</div>
                        </div>
                        <div class="col-sm-6">
                            <label class="small text-muted">Profile Created</label>
                            <div class="small text-secondary">${recipient.createdAt}</div>
                        </div>
                        <div class="col-12">
                            <label class="small text-muted">Medical Notes &amp; Transfusion History</label>
                            <div class="p-3 bg-light rounded-3 small">
                                <c:choose>
                                    <c:when test="${not empty recipient.notes}">
                                        <c:out value="${recipient.notes}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted fst-italic">No medical notes recorded.</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>

                    <div class="mt-4 pt-3 border-top">
                        <a href="${pageContext.request.contextPath}/admin/requests/new?recipientId=${recipient.recipientId}" class="btn btn-navy">
                            <i class="bi bi-clipboard2-plus-fill me-1"></i> Raise Blood Requisition for this Patient
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
