<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reports &amp; Data Export - LifeLine Blood Bank" />
<c:set var="adminActive" value="reports" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Reports &amp; Data Exports</h4>
            <span class="text-muted small">Generate tabular operational summaries and download CSV reports</span>
        </div>
    </div>

    <div class="admin-content">
        <!-- Report Selection Tabs -->
        <ul class="nav nav-pills mb-4 gap-2">
            <li class="nav-item">
                <a class="nav-link ${activeTab == 'inventory' ? 'active bg-danger' : 'bg-white text-dark border'}" 
                   href="${pageContext.request.contextPath}/admin/reports?tab=inventory">
                    <i class="bi bi-droplet-half me-1"></i> Inventory Stock
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${activeTab == 'donors' ? 'active bg-danger' : 'bg-white text-dark border'}" 
                   href="${pageContext.request.contextPath}/admin/reports?tab=donors">
                    <i class="bi bi-people-fill me-1"></i> Donors Directory
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${activeTab == 'donations' ? 'active bg-danger' : 'bg-white text-dark border'}" 
                   href="${pageContext.request.contextPath}/admin/reports?tab=donations">
                    <i class="bi bi-heart-pulse-fill me-1"></i> Donation History
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${activeTab == 'requests' ? 'active bg-danger' : 'bg-white text-dark border'}" 
                   href="${pageContext.request.contextPath}/admin/reports?tab=requests">
                    <i class="bi bi-clipboard2-pulse-fill me-1"></i> Blood Requests
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${activeTab == 'issues' ? 'active bg-danger' : 'bg-white text-dark border'}" 
                   href="${pageContext.request.contextPath}/admin/reports?tab=issues">
                    <i class="bi bi-box-arrow-right me-1"></i> Issued Blood Log
                </a>
            </li>
        </ul>

        <!-- Active Report Card -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h5 class="card-title fw-bold text-dark mb-0">
                    <c:choose>
                        <c:when test="${activeTab == 'inventory'}">Current Blood Inventory Status Report</c:when>
                        <c:when test="${activeTab == 'donors'}">Registered Donors Report</c:when>
                        <c:when test="${activeTab == 'donations'}">Blood Donation Collections Report</c:when>
                        <c:when test="${activeTab == 'requests'}">Blood Transfusion Requests Report</c:when>
                        <c:when test="${activeTab == 'issues'}">Blood Dispatch &amp; Issue History Report</c:when>
                    </c:choose>
                </h5>

                <!-- CSV Download Button -->
                <a href="${pageContext.request.contextPath}/admin/reports/export?type=${activeTab}" 
                   class="btn btn-outline-success btn-sm shadow-sm">
                    <i class="bi bi-file-earmark-arrow-down-fill me-1"></i> Download CSV Export
                </a>
            </div>

            <div class="card-body p-0">
                <!-- 1. Inventory Report -->
                <c:if test="${activeTab == 'inventory'}">
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Blood Group</th>
                                    <th>Available Units</th>
                                    <th>Reserved Units</th>
                                    <th>Issued Units</th>
                                    <th>Total Tracked</th>
                                    <th>Low Stock Level</th>
                                    <th>Status</th>
                                    <th>Last Updated</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${inventoryList}">
                                    <tr>
                                        <td><span class="blood-pill"><c:out value="${item.bloodGroup}"/></span></td>
                                        <td><strong class="text-dark"><c:out value="${item.availableUnits}"/></strong></td>
                                        <td><c:out value="${item.reservedUnits}"/></td>
                                        <td><c:out value="${item.issuedUnits}"/></td>
                                        <td><c:out value="${item.totalTrackedUnits}"/></td>
                                        <td>&le; <c:out value="${item.lowStockThreshold}"/></td>
                                        <td>
                                            <span class="badge badge-status badge-${item.critical ? 'critical' : (item.lowStock ? 'low-stock' : 'normal')}">
                                                ${item.critical ? 'Out of Stock' : (item.lowStock ? 'Low Stock' : 'Adequate')}
                                            </span>
                                        </td>
                                        <td class="small text-muted"><c:out value="${item.lastUpdated}"/></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>

                <!-- 2. Donors Report -->
                <c:if test="${activeTab == 'donors'}">
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Full Name</th>
                                    <th>Group</th>
                                    <th>Age</th>
                                    <th>Gender</th>
                                    <th>Phone</th>
                                    <th>City</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="d" items="${donorList}">
                                    <tr>
                                        <td>#${d.donorId}</td>
                                        <td class="fw-semibold"><c:out value="${d.fullName}"/></td>
                                        <td><span class="blood-pill"><c:out value="${d.bloodGroup}"/></span></td>
                                        <td>${d.age} yrs</td>
                                        <td><c:out value="${d.gender}"/></td>
                                        <td><c:out value="${d.phone}"/></td>
                                        <td><c:out value="${d.city}"/></td>
                                        <td><span class="badge badge-status badge-${d.status.toLowerCase()}">${d.status}</span></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>

                <!-- 3. Donations Report -->
                <c:if test="${activeTab == 'donations'}">
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Donation ID</th>
                                    <th>Donor</th>
                                    <th>Group</th>
                                    <th>Units</th>
                                    <th>Date</th>
                                    <th>Screening</th>
                                    <th>Status</th>
                                    <th>Recorded By</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="don" items="${donationList}">
                                    <tr>
                                        <td>#${don.donationId}</td>
                                        <td class="fw-semibold"><c:out value="${don.donorName}"/></td>
                                        <td><span class="blood-pill"><c:out value="${don.bloodGroup}"/></span></td>
                                        <td>${don.unitsCollected}</td>
                                        <td><c:out value="${don.donationDate}"/></td>
                                        <td><span class="badge bg-secondary">${don.testedStatus}</span></td>
                                        <td><span class="badge badge-status badge-${don.status.toLowerCase()}">${don.status}</span></td>
                                        <td><small class="text-muted">${don.recordedBy}</small></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>

                <!-- 4. Requests Report -->
                <c:if test="${activeTab == 'requests'}">
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Req ID</th>
                                    <th>Priority</th>
                                    <th>Recipient</th>
                                    <th>Group</th>
                                    <th>Requested</th>
                                    <th>Issued</th>
                                    <th>Hospital</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="req" items="${requestList}">
                                    <tr>
                                        <td>#${req.requestId}</td>
                                        <td><span class="badge bg-${req.priority == 'CRITICAL' ? 'danger' : 'secondary'}">${req.priority}</span></td>
                                        <td class="fw-semibold"><c:out value="${req.recipientName}"/></td>
                                        <td><span class="blood-pill"><c:out value="${req.bloodGroup}"/></span></td>
                                        <td>${req.unitsRequested}</td>
                                        <td>${req.unitsIssued}</td>
                                        <td><c:out value="${req.hospitalName}"/></td>
                                        <td><span class="badge badge-status badge-${req.status.toLowerCase()}">${req.status}</span></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>

                <!-- 5. Issues Report -->
                <c:if test="${activeTab == 'issues'}">
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Issue ID</th>
                                    <th>Req ID</th>
                                    <th>Recipient</th>
                                    <th>Group</th>
                                    <th>Units Dispatched</th>
                                    <th>Timestamp</th>
                                    <th>Issued By</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="iss" items="${issueList}">
                                    <tr>
                                        <td>#${iss.issueId}</td>
                                        <td>#${iss.requestId}</td>
                                        <td class="fw-semibold"><c:out value="${iss.recipientName}"/></td>
                                        <td><span class="blood-pill"><c:out value="${iss.bloodGroup}"/></span></td>
                                        <td><strong class="text-success">${iss.unitsIssued} unit(s)</strong></td>
                                        <td class="small text-muted"><c:out value="${iss.issueDate}"/></td>
                                        <td>${iss.issuedBy}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>
            </div>

            <div class="card-footer bg-light p-3 small text-muted">
                <i class="bi bi-shield-lock-fill me-1 text-danger"></i> CSV exports automatically escape formulas and never export authentication hashes or private credentials.
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
