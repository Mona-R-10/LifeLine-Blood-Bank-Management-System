<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Profile & Security - LifeLine Blood Bank" />
<c:set var="adminActive" value="profile" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <h4 class="fw-bold text-dark m-0">Admin Security Settings</h4>
        <span class="badge bg-secondary text-light">Logged in as: ${sessionScope.adminUser.username}</span>
    </div>

    <div class="admin-content">
        <div class="row justify-content-center">
            <div class="col-lg-6">
                <div class="card card-lifeline p-4 p-md-5">
                    <h5 class="fw-bold text-dark mb-3"><i class="bi bi-shield-lock text-danger me-2"></i> Update Password</h5>
                    <p class="text-muted small mb-4">
                        Securely change your administrator account password. Your new password will be hashed with PBKDF2 and a new salt.
                    </p>

                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/admin/profile" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="mb-3">
                            <label for="currentPassword" class="form-label fw-semibold">Current Password</label>
                            <input type="password" class="form-control" id="currentPassword" name="currentPassword" required>
                            <div class="invalid-feedback">Current password is required.</div>
                        </div>

                        <div class="mb-3">
                            <label for="newPassword" class="form-label fw-semibold">New Password</label>
                            <input type="password" class="form-control" id="newPassword" name="newPassword" required minlength="8">
                            <div class="form-text">Must be at least 8 characters long.</div>
                            <div class="invalid-feedback">Password must be at least 8 characters.</div>
                        </div>

                        <div class="mb-4">
                            <label for="confirmPassword" class="form-label fw-semibold">Confirm New Password</label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required minlength="8">
                            <div class="invalid-feedback">Please confirm your new password.</div>
                        </div>

                        <button type="submit" class="btn btn-navy w-100">
                            <i class="bi bi-key-fill me-2"></i> Update Password
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
