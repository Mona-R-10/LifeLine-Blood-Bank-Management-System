<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Admin Dashboard - LifeLine Blood Bank" />
<c:set var="adminActive" value="dashboard" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Administrative Overview</h4>

        </div>
        <div class="d-flex align-items-center gap-2">
            <a href="${pageContext.request.contextPath}/admin/donations/new" class="btn btn-blood btn-sm shadow-sm">
                <i class="bi bi-plus-circle me-1"></i> Record Donation
            </a>
            <a href="${pageContext.request.contextPath}/admin/requests/new" class="btn btn-navy btn-sm shadow-sm">
                <i class="bi bi-clipboard2-plus me-1"></i> New Request
            </a>
        </div>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- High-Level Metric Cards -->
        <div class="row g-4 mb-4">
            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon red">
                        <i class="bi bi-droplet-fill"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.totalAvailableUnits}"/></h3>
                        <p>Total Stock (Units)</p>
                    </div>
                </div>
            </div>

            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon navy">
                        <i class="bi bi-people-fill"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.totalDonors}"/></h3>
                        <p>Registered Donors</p>
                    </div>
                </div>
            </div>

            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon green">
                        <i class="bi bi-person-heart"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.totalRecipients}"/></h3>
                        <p>Recipients</p>
                    </div>
                </div>
            </div>

            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon red">
                        <i class="bi bi-heart-pulse-fill"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.totalDonations}"/></h3>
                        <p>Total Donations</p>
                    </div>
                </div>
            </div>

            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon amber">
                        <i class="bi bi-hourglass-split"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.pendingRequests}"/></h3>
                        <p>Pending Requests</p>
                    </div>
                </div>
            </div>

            <div class="col-xl-2 col-lg-4 col-sm-6">
                <div class="metric-card">
                    <div class="metric-icon ${stats.lowStockCount > 0 ? 'red' : 'green'}">
                        <i class="bi bi-exclamation-triangle-fill"></i>
                    </div>
                    <div class="metric-data">
                        <h3><c:out value="${stats.lowStockCount}"/></h3>
                        <p>Low Stock Groups</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Real-Time Stock Status Cards for All 8 Blood Groups -->
        <div class="card card-lifeline mb-4">
            <div class="card-header bg-white">
                <div class="d-flex align-items-center gap-2">
                    <i class="bi bi-grid-3x3-gap-fill text-danger fs-5"></i>
                    <h5 class="card-title fw-bold text-dark mb-0">Blood Reserves by Group</h5>
                </div>
                <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-outline-secondary btn-sm">
                    Manage Inventory &amp; Thresholds
                </a>
            </div>
            <div class="card-body p-4">
                <div class="row g-3">
                    <c:forEach var="item" items="${stats.inventoryOverview}">
                        <div class="col-xl-3 col-md-3 col-sm-6">
                            <div class="stock-card ${item.critical ? 'critical' : (item.lowStock ? 'low-stock' : 'normal')}">
                                <div class="stock-badge-group">
                                    <c:out value="${item.bloodGroup}"/>
                                </div>
                                <div class="stock-number">
                                    <c:out value="${item.availableUnits}"/>
                                </div>
                                <div class="stock-label">Available Units</div>
                                <div class="mt-2">
                                    <c:choose>
                                        <c:when test="${item.critical}">
                                            <span class="badge badge-status badge-critical"><i class="bi bi-exclamation-octagon-fill me-1"></i> Out of Stock</span>
                                        </c:when>
                                        <c:when test="${item.lowStock}">
                                            <span class="badge badge-status badge-low-stock"><i class="bi bi-exclamation-triangle-fill me-1"></i> Low Stock (&le; ${item.lowStockThreshold})</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-status badge-normal"><i class="bi bi-check-circle-fill me-1"></i> Sufficient</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="mt-3">
                                    <a href="${pageContext.request.contextPath}/admin/inventory/adjust?bloodGroup=${item.bloodGroup}" class="btn btn-outline-danger btn-sm py-1 px-2" style="font-size: 0.78rem;">
                                        <i class="bi bi-sliders me-1"></i> Adjust
                                    </a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- Recent Activities Tables -->
        <div class="row g-4">
            <!-- Recent Blood Requests -->
            <div class="col-lg-6">
                <div class="card card-lifeline h-100">
                    <div class="card-header bg-white">
                        <h6 class="card-title fw-bold text-dark mb-0">
                            <i class="bi bi-clipboard2-pulse text-danger me-2"></i> Recent Blood Requests
                        </h6>
                        <a href="${pageContext.request.contextPath}/admin/requests" class="btn btn-outline-secondary btn-sm py-0 px-2" style="font-size: 0.8rem;">
                            View All
                        </a>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Recipient</th>
                                    <th>Group</th>
                                    <th>Units</th>
                                    <th>Priority</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty stats.recentRequests}">
                                        <c:forEach var="req" items="${stats.recentRequests}">
                                            <tr>
                                                <td class="fw-semibold"><c:out value="${req.recipientName}"/></td>
                                                <td><span class="blood-pill"><c:out value="${req.bloodGroup}"/></span></td>
                                                <td><c:out value="${req.unitsRequested}"/></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${req.priority == 'CRITICAL'}">
                                                            <span class="badge bg-danger">Critical</span>
                                                        </c:when>
                                                        <c:when test="${req.priority == 'URGENT'}">
                                                            <span class="badge bg-warning text-dark">Urgent</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge bg-secondary">Normal</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <span class="badge badge-status badge-${req.status.toLowerCase()}"><c:out value="${req.status}"/></span>
                                                </td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/admin/requests/view?id=${req.requestId}" class="btn btn-sm btn-outline-primary py-0 px-2">
                                                        View
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="6" class="text-center text-muted py-4">No recent blood requests recorded.</td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Recent Donations -->
            <div class="col-lg-6">
                <div class="card card-lifeline h-100">
                    <div class="card-header bg-white">
                        <h6 class="card-title fw-bold text-dark mb-0">
                            <i class="bi bi-heart-pulse text-danger me-2"></i> Recent Donations
                        </h6>
                        <a href="${pageContext.request.contextPath}/admin/donations" class="btn btn-outline-secondary btn-sm py-0 px-2" style="font-size: 0.8rem;">
                            View All
                        </a>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Donor</th>
                                    <th>Group</th>
                                    <th>Units</th>
                                    <th>Date</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty stats.recentDonations}">
                                        <c:forEach var="don" items="${stats.recentDonations}">
                                            <tr>
                                                <td class="fw-semibold"><c:out value="${don.donorName}"/></td>
                                                <td><span class="blood-pill"><c:out value="${don.bloodGroup}"/></span></td>
                                                <td><c:out value="${don.unitsCollected}"/></td>
                                                <td><c:out value="${don.donationDate}"/></td>
                                                <td>
                                                    <span class="badge badge-status badge-approved"><c:out value="${don.status}"/></span>
                                                </td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/admin/donations/view?id=${don.donationId}" class="btn btn-sm btn-outline-primary py-0 px-2">
                                                        View
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="6" class="text-center text-muted py-4">No recent donations recorded.</td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
