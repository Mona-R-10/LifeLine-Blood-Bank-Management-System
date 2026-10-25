<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<aside class="admin-sidebar">
    <div class="sidebar-brand">
        <img src="${pageContext.request.contextPath}/assets/images/logo.svg" alt="LifeLine Logo" width="32" height="32">
        <span class="text-white">Life<span class="text-danger">Line</span> <small class="fs-6 text-muted fw-normal">Admin</small></span>
    </div>

    <ul class="sidebar-nav">
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-speedometer2"></i>
                <span>Dashboard</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'donors' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/donors">
                <i class="bi bi-people-fill"></i>
                <span>Donors</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'recipients' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/recipients">
                <i class="bi bi-person-heart"></i>
                <span>Recipients</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'inventory' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/inventory">
                <i class="bi bi-droplet-half"></i>
                <span>Blood Inventory</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'donations' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/donations">
                <i class="bi bi-heart-pulse-fill"></i>
                <span>Donations</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'requests' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/requests">
                <i class="bi bi-clipboard2-pulse-fill"></i>
                <span>Blood Requests</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${adminActive == 'reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/reports">
                <i class="bi bi-file-earmark-bar-graph-fill"></i>
                <span>Reports &amp; Export</span>
            </a>
        </li>

        <li class="my-3 px-3">
            <hr class="border-secondary m-0">
        </li>

        <li class="nav-item">
            <a class="nav-link ${adminActive == 'profile' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/profile">
                <i class="bi bi-key-fill"></i>
                <span>Change Password</span>
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/home" target="_blank">
                <i class="bi bi-box-arrow-up-right"></i>
                <span>View Public Site</span>
            </a>
        </li>
    </ul>

    <div class="p-3 border-top border-secondary">
        <div class="d-flex align-items-center justify-content-between">
            <div class="d-flex align-items-center gap-2">
                <div class="bg-danger text-white rounded-circle d-flex align-items-center justify-content-center" style="width: 36px; height: 36px;">
                    <i class="bi bi-person-fill"></i>
                </div>
                <div class="overflow-hidden" style="max-width: 120px;">
                    <div class="text-white small fw-bold text-truncate">${sessionScope.adminUser.fullName != null ? sessionScope.adminUser.fullName : sessionScope.adminUser.username}</div>
                    <div class="text-secondary" style="font-size: 0.75rem;">${sessionScope.adminUser.role}</div>
                </div>
            </div>
            <!-- Secure Logout Form via POST -->
            <form action="${pageContext.request.contextPath}/logout" method="post" class="m-0">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <button type="submit" class="btn btn-outline-danger btn-sm p-1 px-2" title="Sign Out">
                    <i class="bi bi-box-arrow-right"></i>
                </button>
            </form>
        </div>
    </div>
</aside>
