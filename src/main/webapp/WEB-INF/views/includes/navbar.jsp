<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav class="navbar navbar-expand-lg navbar-lifeline sticky-top py-3">
    <div class="container">
        <a class="navbar-brand d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/home">
            <img src="${pageContext.request.contextPath}/assets/images/logo.svg" alt="LifeLine Logo" width="38" height="38">
            <span class="brand-text">Life<span>Line</span></span>
        </a>

        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#navbarLifelineNav" aria-controls="navbarLifelineNav" aria-expanded="false" aria-label="Toggle navigation">
            <i class="bi bi-list fs-2 text-dark"></i>
        </button>

        <div class="collapse navbar-collapse" id="navbarLifelineNav">
            <ul class="navbar-nav mx-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link ${activePage == 'home' ? 'active' : ''}" href="${pageContext.request.contextPath}/home">
                        <i class="bi bi-house-door me-1"></i> Home
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link ${activePage == 'availability' ? 'active' : ''}" href="${pageContext.request.contextPath}/availability">
                        <i class="bi bi-droplet-half me-1"></i> Blood Availability
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activePage == 'donate' ? 'active' : ''}" href="${pageContext.request.contextPath}/donate">
                        <i class="bi bi-heart-pulse me-1"></i> Donate Blood
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activePage == 'contact' ? 'active' : ''}" href="${pageContext.request.contextPath}/contact">
                        <i class="bi bi-telephone me-1"></i> Contact
                    </a>
                </li>
            </ul>

            <div class="d-flex align-items-center gap-2">
                <c:choose>
                    <c:when test="${sessionScope.adminUser != null}">
                        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-navy btn-sm">
                            <i class="bi bi-speedometer2 me-1"></i> Admin Portal
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-blood btn-sm">
                            <i class="bi bi-shield-lock me-1"></i> Admin Login
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>
