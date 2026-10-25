<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Restricted (403) - LifeLine Blood Bank" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="min-vh-75 d-flex align-items-center justify-content-center py-5">
    <div class="text-center px-3">
        <div class="display-1 fw-bold text-danger mb-2">403</div>
        <h2 class="fw-bold text-dark mb-3">Access Denied / Security Token Mismatch</h2>
        <p class="text-muted mx-auto mb-4" style="max-width: 500px;">
            The security filter blocked this state-changing operation because the session expired or an invalid Anti-CSRF token was detected.
        </p>
        <div class="d-flex justify-content-center gap-2">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-blood">
                <i class="bi bi-shield-lock-fill me-1"></i> Sign In
            </a>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary">
                <i class="bi bi-house-door-fill me-1"></i> Home
            </a>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
