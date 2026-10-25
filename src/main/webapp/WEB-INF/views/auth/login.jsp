<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Login - LifeLine Blood Bank" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />

<div class="min-vh-100 d-flex align-items-center justify-content-center bg-light py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-5 col-lg-4">
                <div class="text-center mb-4">
                    <a href="${pageContext.request.contextPath}/home" class="d-inline-flex align-items-center gap-2 text-decoration-none">
                        <img src="${pageContext.request.contextPath}/assets/images/logo.svg" alt="LifeLine Logo" width="46" height="46">
                        <span class="brand-text fs-3">Life<span>Line</span></span>
                    </a>
                    <div class="text-muted small mt-1">Hospital &amp; Blood Center Staff Portal</div>
                </div>

                <div class="card card-lifeline p-4 p-md-5 shadow-lg border-0 rounded-4">
                    <h4 class="fw-bold text-dark text-center mb-4">
                        <i class="bi bi-shield-lock-fill text-danger me-2"></i> Admin Sign In
                    </h4>

                    <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

                    <form action="${pageContext.request.contextPath}/login" method="post" class="needs-validation" novalidate>
                        <!-- CSRF Token -->
                        <input type="hidden" name="csrfToken" value="${csrfToken}">

                        <div class="mb-3">
                            <label for="username" class="form-label fw-semibold">Username</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light text-muted border-end-0">
                                    <i class="bi bi-person-fill"></i>
                                </span>
                                <input type="text" class="form-control border-start-0" id="username" name="username" 
                                       value="${username}" required placeholder="Enter admin username" autofocus>
                                <div class="invalid-feedback">Username is required.</div>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="password" class="form-label fw-semibold">Password</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light text-muted border-end-0">
                                    <i class="bi bi-key-fill"></i>
                                </span>
                                <input type="password" class="form-control border-start-0" id="password" name="password" 
                                       required placeholder="Enter secure password">
                                <div class="invalid-feedback">Password is required.</div>
                            </div>
                        </div>
<br>
<br>
<br>
                        <button type="submit" class="btn btn-blood btn-lg w-100 shadow-sm">
                            <i class="bi bi-box-arrow-in-right me-2"></i> Sign In to Dashboard
                        </button>
                    </form>


                </div>

                <div class="text-center mt-4">
                    <a href="${pageContext.request.contextPath}/home" class="text-secondary text-decoration-none small">
                        <i class="bi bi-arrow-left me-1"></i> Return to Public Home Page
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Bootstrap 5 Bundle JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<!-- Custom JavaScript -->
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
