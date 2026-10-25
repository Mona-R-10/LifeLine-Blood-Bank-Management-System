<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:if test="${not empty errorMessage or not empty param.error}">
    <div class="alert alert-danger alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2 mb-4" role="alert">
        <i class="bi bi-exclamation-octagon-fill fs-5"></i>
        <div>
            <c:choose>
                <c:when test="${not empty errorMessage}">
                    <c:out value="${errorMessage}"/>
                </c:when>
                <c:when test="${param.error == 'invalid'}">
                    Invalid username or password. Please try again.
                </c:when>
                <c:when test="${param.error == 'session_expired'}">
                    Your session has expired. Please sign in again.
                </c:when>
                <c:when test="${param.error == 'not_found'}">
                    The requested record could not be found.
                </c:when>
                <c:otherwise>
                    <c:out value="${param.error}"/>
                </c:otherwise>
            </c:choose>
        </div>
        <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
</c:if>

<c:if test="${not empty successMessage or not empty param.success}">
    <div class="alert alert-success alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2 mb-4" role="alert">
        <i class="bi bi-check-circle-fill fs-5"></i>
        <div>
            <c:choose>
                <c:when test="${not empty successMessage}">
                    <c:out value="${successMessage}"/>
                </c:when>
                <c:when test="${param.success == 'created'}">
                    Record was registered successfully!
                </c:when>
                <c:when test="${param.success == 'updated'}">
                    Record updated successfully!
                </c:when>
                <c:when test="${param.success == 'deleted'}">
                    Record removed successfully!
                </c:when>
                <c:when test="${param.success == 'adjusted'}">
                    Inventory stock adjusted and audited successfully!
                </c:when>
                <c:when test="${param.success == 'issued'}">
                    Blood units issued and dispatched successfully!
                </c:when>
                <c:when test="${param.success == 'status_updated'}">
                    Request status was updated successfully!
                </c:when>
                <c:otherwise>
                    Operation completed successfully!
                </c:otherwise>
            </c:choose>
        </div>
        <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
</c:if>

<c:if test="${param.logout == 'success'}">
    <div class="alert alert-info alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2 mb-4" role="alert">
        <i class="bi bi-info-circle-fill fs-5"></i>
        <div>You have been safely signed out.</div>
        <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
</c:if>
