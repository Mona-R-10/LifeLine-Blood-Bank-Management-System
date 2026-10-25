<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found (404) - LifeLine Blood Bank" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="min-vh-75 d-flex align-items-center justify-content-center py-5">
    <div class="text-center px-3">
        <div class="display-1 fw-bold text-danger mb-2">404</div>
        <h2 class="fw-bold text-dark mb-3">Resource Not Found</h2>
        <p class="text-muted mx-auto mb-4" style="max-width: 500px;">
            The page, donor record, or requisition you requested could not be found or may have been moved.
        </p>
        <div class="d-flex justify-content-center gap-2">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-blood">
                <i class="bi bi-house-door-fill me-1"></i> Return Home
            </a>
            <c:if test="${sessionScope.adminUser != null}">
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-navy">
                    <i class="bi bi-speedometer2 me-1"></i> Admin Dashboard
                </a>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
