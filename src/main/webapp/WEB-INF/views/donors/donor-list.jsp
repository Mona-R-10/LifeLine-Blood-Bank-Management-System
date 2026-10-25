<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Donor Management - LifeLine Blood Bank" />
<c:set var="adminActive" value="donors" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Donor Directory</h4>
            <span class="text-muted small">Manage registered voluntary blood donors</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/donors/new" class="btn btn-blood btn-sm shadow-sm">
            <i class="bi bi-person-plus-fill me-1"></i> Register New Donor
        </a>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- Filter & Search Toolbar -->
        <div class="card card-lifeline p-3 mb-4">
            <form action="${pageContext.request.contextPath}/admin/donors" method="get" class="row g-2 align-items-center">
                <div class="col-md-4">
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                        <input type="text" class="form-control" name="search" value="${search}" placeholder="Search name, phone, city, ID...">
                    </div>
                </div>

                <div class="col-md-3">
                    <select class="form-select" name="bloodGroup">
                        <option value="">All Blood Groups</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="${bg}" ${bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="status">
                        <option value="">All Statuses</option>
                        <option value="ACTIVE" ${status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                        <option value="INACTIVE" ${status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                        <option value="DEFERRED" ${status == 'DEFERRED' ? 'selected' : ''}>Deferred</option>
                    </select>
                </div>

                <div class="col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">
                        <i class="bi bi-funnel me-1"></i> Filter
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/donors" class="btn btn-outline-secondary">
                        Reset
                    </a>
                </div>
            </form>
        </div>

        <!-- Donors Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    Showing ${donors.size()} of ${totalDonors} Registered Donors
                </h6>
                <a href="${pageContext.request.contextPath}/admin/reports/export?type=donors&search=${search}&bloodGroup=${bloodGroup}&status=${status}" 
                   class="btn btn-outline-success btn-sm">
                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
                </a>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Donor Name</th>
                            <th>Group</th>
                            <th>Age / Gender</th>
                            <th>Phone</th>
                            <th>City</th>
                            <th>Last Donated</th>
                            <th>Status</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty donors}">
                                <c:forEach var="d" items="${donors}">
                                    <tr>
                                        <td>#${d.donorId}</td>
                                        <td class="fw-semibold">
                                            <a href="${pageContext.request.contextPath}/admin/donors/view?id=${d.donorId}" class="text-dark text-decoration-none hover-red">
                                                <c:out value="${d.fullName}"/>
                                            </a>
                                        </td>
                                        <td><span class="blood-pill"><c:out value="${d.bloodGroup}"/></span></td>
                                        <td><c:out value="${d.age}"/> yrs / <c:out value="${d.gender}"/></td>
                                        <td><c:out value="${d.phone}"/></td>
                                        <td><c:out value="${d.city}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty d.lastDonationDate}">
                                                    <c:out value="${d.lastDonationDate}"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted small">Never</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <span class="badge badge-status badge-${d.status.toLowerCase()}"><c:out value="${d.status}"/></span>
                                        </td>
                                        <td class="text-end">
                                            <div class="d-inline-flex gap-1">
                                                <a href="${pageContext.request.contextPath}/admin/donors/view?id=${d.donorId}" class="btn btn-sm btn-outline-secondary py-1 px-2" title="View Profile">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/admin/donors/edit?id=${d.donorId}" class="btn btn-sm btn-outline-primary py-1 px-2" title="Edit">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                <!-- Secure POST deletion form -->
                                                <form action="${pageContext.request.contextPath}/admin/donors/delete" method="post" class="d-inline m-0">
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${d.donorId}">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger py-1 px-2 btn-confirm-delete" data-entity-name="donor '${d.fullName}'" title="Delete Donor">
                                                        <i class="bi bi-trash"></i>
                                                    </button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="9" class="text-center text-muted py-5">
                                        <i class="bi bi-person-x fs-1 d-block mb-2 text-secondary"></i>
                                        No donor records found matching the specified filters.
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
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/donors?page=${currentPage - 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">Previous</a>
                            </li>
                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <li class="page-item ${currentPage == p ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/admin/donors?page=${p}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">${p}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/donors?page=${currentPage + 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
