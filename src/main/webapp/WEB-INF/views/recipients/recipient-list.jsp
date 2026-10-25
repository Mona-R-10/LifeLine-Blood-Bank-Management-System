<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Recipient Management - LifeLine Blood Bank" />
<c:set var="adminActive" value="recipients" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Recipient Directory</h4>
            <span class="text-muted small">Manage patients and hospital transfusion cases</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/recipients/new" class="btn btn-navy btn-sm shadow-sm">
            <i class="bi bi-person-plus-fill me-1"></i> Register New Recipient
        </a>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- Filter & Search Toolbar -->
        <div class="card card-lifeline p-3 mb-4">
            <form action="${pageContext.request.contextPath}/admin/recipients" method="get" class="row g-2 align-items-center">
                <div class="col-md-4">
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                        <input type="text" class="form-control" name="search" value="${search}" placeholder="Search name, hospital, phone, ID...">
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
                    </select>
                </div>

                <div class="col-md-3 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">
                        <i class="bi bi-funnel me-1"></i> Filter
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/recipients" class="btn btn-outline-secondary">
                        Reset
                    </a>
                </div>
            </form>
        </div>

        <!-- Recipients Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    Showing ${recipients.size()} of ${totalRecipients} Registered Recipients
                </h6>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Patient / Recipient Name</th>
                            <th>Group Needed</th>
                            <th>Phone</th>
                            <th>Hospital / Clinic</th>
                            <th>City</th>
                            <th>Registered Date</th>
                            <th>Status</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty recipients}">
                                <c:forEach var="r" items="${recipients}">
                                    <tr>
                                        <td>#${r.recipientId}</td>
                                        <td class="fw-semibold">
                                            <a href="${pageContext.request.contextPath}/admin/recipients/view?id=${r.recipientId}" class="text-dark text-decoration-none hover-red">
                                                <c:out value="${r.fullName}"/>
                                            </a>
                                        </td>
                                        <td><span class="blood-pill"><c:out value="${r.bloodGroup}"/></span></td>
                                        <td><c:out value="${r.phone}"/></td>
                                        <td><c:out value="${not empty r.hospitalName ? r.hospitalName : 'Independent'}"/></td>
                                        <td><c:out value="${r.city}"/></td>
                                        <td><c:out value="${r.requestDate}"/></td>
                                        <td>
                                            <span class="badge badge-status badge-${r.status.toLowerCase()}"><c:out value="${r.status}"/></span>
                                        </td>
                                        <td class="text-end">
                                            <div class="d-inline-flex gap-1">
                                                <a href="${pageContext.request.contextPath}/admin/recipients/view?id=${r.recipientId}" class="btn btn-sm btn-outline-secondary py-1 px-2" title="View Details">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/admin/recipients/edit?id=${r.recipientId}" class="btn btn-sm btn-outline-primary py-1 px-2" title="Edit">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                <!-- Secure POST deletion form -->
                                                <form action="${pageContext.request.contextPath}/admin/recipients/delete" method="post" class="d-inline m-0">
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${r.recipientId}">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger py-1 px-2 btn-confirm-delete" data-entity-name="recipient '${r.fullName}'" title="Delete Recipient">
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
                                        No recipient records found.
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
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/recipients?page=${currentPage - 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">Previous</a>
                            </li>
                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <li class="page-item ${currentPage == p ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/admin/recipients?page=${p}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">${p}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/recipients?page=${currentPage + 1}&search=${search}&bloodGroup=${bloodGroup}&status=${status}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
