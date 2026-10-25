<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Blood Requests - LifeLine Blood Bank" />
<c:set var="adminActive" value="requests" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Blood Requests &amp; Requisitions</h4>
            <span class="text-muted small">Manage transfusion requisitions, medical approval, and blood issuance</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/requests/new" class="btn btn-navy btn-sm shadow-sm">
            <i class="bi bi-clipboard2-plus-fill me-1"></i> Raise Blood Request
        </a>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- Filter Toolbar -->
        <div class="card card-lifeline p-3 mb-4">
            <form action="${pageContext.request.contextPath}/admin/requests" method="get" class="row g-2 align-items-center">
                <div class="col-md-3">
                    <input type="text" class="form-control" name="search" value="${search}" placeholder="Search patient, hospital, ID...">
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="bloodGroup">
                        <option value="">All Blood Groups</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="${bg}" ${bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="priority">
                        <option value="">All Priorities</option>
                        <option value="CRITICAL" ${priority == 'CRITICAL' ? 'selected' : ''}>Critical</option>
                        <option value="URGENT" ${priority == 'URGENT' ? 'selected' : ''}>Urgent</option>
                        <option value="NORMAL" ${priority == 'NORMAL' ? 'selected' : ''}>Normal</option>
                    </select>
                </div>

                <div class="col-md-2">
                    <select class="form-select" name="status">
                        <option value="">All Statuses</option>
                        <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>Pending</option>
                        <option value="APPROVED" ${status == 'APPROVED' ? 'selected' : ''}>Approved</option>
                        <option value="ISSUED" ${status == 'ISSUED' ? 'selected' : ''}>Issued</option>
                        <option value="REJECTED" ${status == 'REJECTED' ? 'selected' : ''}>Rejected</option>
                    </select>
                </div>

                <div class="col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">
                        <i class="bi bi-funnel me-1"></i> Filter
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/requests" class="btn btn-outline-secondary">
                        Reset
                    </a>
                </div>
            </form>
        </div>

        <!-- Requests Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    Showing ${requests.size()} of ${totalRequests} Blood Requests
                </h6>
                <a href="${pageContext.request.contextPath}/admin/reports/export?type=requests&search=${search}&bloodGroup=${bloodGroup}&status=${status}&priority=${priority}" 
                   class="btn btn-outline-success btn-sm">
                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export CSV
                </a>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>Req ID</th>
                            <th>Priority</th>
                            <th>Recipient / Patient</th>
                            <th>Group</th>
                            <th>Units Req / Issued</th>
                            <th>Hospital / Clinic</th>
                            <th>Request Date</th>
                            <th>Status</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty requests}">
                                <c:forEach var="req" items="${requests}">
                                    <tr>
                                        <td>#${req.requestId}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${req.priority == 'CRITICAL'}">
                                                    <span class="badge bg-danger text-white"><i class="bi bi-exclamation-triangle-fill me-1"></i> Critical</span>
                                                </c:when>
                                                <c:when test="${req.priority == 'URGENT'}">
                                                    <span class="badge bg-warning text-dark"><i class="bi bi-clock-fill me-1"></i> Urgent</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary">Normal</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="fw-semibold">
                                            <a href="${pageContext.request.contextPath}/admin/requests/view?id=${req.requestId}" class="text-dark text-decoration-none hover-red">
                                                <c:out value="${req.recipientName}"/>
                                            </a>
                                            <div class="small text-muted">${req.recipientPhone}</div>
                                        </td>
                                        <td><span class="blood-pill"><c:out value="${req.bloodGroup}"/></span></td>
                                        <td>
                                            <strong>${req.unitsRequested}</strong> req /
                                            <span class="${req.unitsIssued > 0 ? 'text-success fw-bold' : 'text-muted'}">${req.unitsIssued} issued</span>
                                        </td>
                                        <td><c:out value="${not empty req.hospitalName ? req.hospitalName : 'Independent Case'}"/></td>
                                        <td><c:out value="${req.requestDate}"/></td>
                                        <td>
                                            <span class="badge badge-status badge-${req.status.toLowerCase()}"><c:out value="${req.status}"/></span>
                                        </td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/requests/view?id=${req.requestId}" class="btn btn-sm btn-outline-primary py-1 px-2">
                                                <i class="bi bi-gear-fill me-1"></i> View / Process
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="9" class="text-center text-muted py-5">
                                        No blood requests found matching criteria.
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
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/requests?page=${currentPage - 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&priority=${priority}">Previous</a>
                            </li>
                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <li class="page-item ${currentPage == p ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/admin/requests?page=${p}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&priority=${priority}">${p}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/requests?page=${currentPage + 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}&priority=${priority}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
