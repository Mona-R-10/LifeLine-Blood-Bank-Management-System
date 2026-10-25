<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Donation Records - LifeLine Blood Bank" />
<c:set var="adminActive" value="donations" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Blood Donation Records</h4>
            <span class="text-muted small">Track voluntary blood unit collections and test screening</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/donations/new" class="btn btn-blood btn-sm shadow-sm">
            <i class="bi bi-plus-circle-fill me-1"></i> Record New Donation
        </a>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- Filter Toolbar -->
        <div class="card card-lifeline p-3 mb-4">
            <form action="${pageContext.request.contextPath}/admin/donations" method="get" class="row g-2 align-items-center">
                <div class="col-md-3">
                    <input type="text" class="form-control" name="search" value="${search}" placeholder="Search donor name, phone...">
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="bloodGroup">
                        <option value="">All Groups</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="${bg}" ${bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="status">
                        <option value="">All Statuses</option>
                        <option value="APPROVED" ${status == 'APPROVED' ? 'selected' : ''}>Approved</option>
                        <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>Pending</option>
                        <option value="REJECTED" ${status == 'REJECTED' ? 'selected' : ''}>Rejected</option>
                    </select>
                </div>

                <div class="col-md-2">
                    <input type="date" class="form-control" name="startDate" value="${startDate}" title="Start Date">
                </div>

                <div class="col-md-2">
                    <input type="date" class="form-control" name="endDate" value="${endDate}" title="End Date">
                </div>

                <div class="col-md-1 d-flex gap-1">
                    <button type="submit" class="btn btn-navy w-100" title="Apply Filters">
                        <i class="bi bi-funnel"></i>
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/donations" class="btn btn-outline-secondary" title="Reset">
                        <i class="bi bi-x"></i>
                    </a>
                </div>
            </form>
        </div>

        <!-- Donations Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    Showing ${donations.size()} of ${totalDonations} Collections
                </h6>
                <a href="${pageContext.request.contextPath}/admin/reports/export?type=donations&search=${search}&bloodGroup=${bloodGroup}&status=${status}&startDate=${startDate}&endDate=${endDate}" 
                   class="btn btn-outline-success btn-sm">
                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
                </a>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>Donation ID</th>
                            <th>Donor</th>
                            <th>Blood Group</th>
                            <th>Units Collected</th>
                            <th>Collection Date</th>
                            <th>Screening Status</th>
                            <th>Inventory Impact</th>
                            <th>Recorded By</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty donations}">
                                <c:forEach var="don" items="${donations}">
                                    <tr>
                                        <td>#${don.donationId}</td>
                                        <td class="fw-semibold">
                                            <a href="${pageContext.request.contextPath}/admin/donors/view?id=${don.donorId}" class="text-dark text-decoration-none hover-red">
                                                <c:out value="${don.donorName}"/>
                                            </a>
                                            <div class="small text-muted">${don.donorPhone}</div>
                                        </td>
                                        <td><span class="blood-pill"><c:out value="${don.bloodGroup}"/></span></td>
                                        <td><strong class="text-dark">${don.unitsCollected}</strong> unit(s)</td>
                                        <td><c:out value="${don.donationDate}"/></td>
                                        <td>
                                            <span class="badge bg-secondary"><c:out value="${don.testedStatus}"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${don.status == 'APPROVED'}">
                                                    <span class="badge badge-status badge-approved">
                                                        <i class="bi bi-arrow-up-circle-fill me-1"></i> Added to Stock
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-status badge-pending">
                                                        Not Stocked (${don.status})
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><small class="text-muted"><c:out value="${don.recordedBy}"/></small></td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/donations/view?id=${don.donationId}" class="btn btn-sm btn-outline-secondary py-1 px-2" title="View Details">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="9" class="text-center text-muted py-5">
                                        No donation records match the specified criteria.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>

            <!-- Pagination -->
            <c:if test="${totalPages > 1}">
                <div class="card-footer bg-white d-flex justify-content-between align-items-center py-3">
                    <div class="small text-muted">Page ${currentPage} of ${totalPages}</div>
                    <nav>
                        <ul class="pagination pagination-sm mb-0">
                            <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/donations?page=${currentPage - 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&startDate=${startDate}&endDate=${endDate}">Previous</a>
                            </li>
                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <li class="page-item ${currentPage == p ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/admin/donations?page=${p}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&startDate=${startDate}&endDate=${endDate}">${p}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/donations?page=${currentPage + 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&startDate=${startDate}&endDate=${endDate}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
