<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Stock Audit Trail - LifeLine Blood Bank" />
<c:set var="adminActive" value="inventory" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Inventory Audit History</h4>
            <span class="text-muted small">Immutable log of every unit added, issued, or adjusted</span>
        </div>
        <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i> Back to Inventory
        </a>
    </div>

    <div class="admin-content">
        <!-- Filter Toolbar -->
        <div class="card card-lifeline p-3 mb-4">
            <form action="${pageContext.request.contextPath}/admin/inventory/history" method="get" class="row g-2 align-items-center">
                <div class="col-md-4">
                    <select class="form-select" name="bloodGroup">
                        <option value="">All Blood Groups</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="${bg}" ${bloodGroup == bg ? 'selected' : ''}>${bg}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-4">
                    <select class="form-select" name="transactionType">
                        <option value="">All Transaction Types</option>
                        <option value="DONATION" ${transactionType == 'DONATION' ? 'selected' : ''}>Donation Addition</option>
                        <option value="ISSUE" ${transactionType == 'ISSUE' ? 'selected' : ''}>Blood Issue Deduction</option>
                        <option value="ADJUSTMENT_ADD" ${transactionType == 'ADJUSTMENT_ADD' ? 'selected' : ''}>Manual Addition (+)</option>
                        <option value="ADJUSTMENT_REMOVE" ${transactionType == 'ADJUSTMENT_REMOVE' ? 'selected' : ''}>Manual Deduction (-)</option>
                    </select>
                </div>

                <div class="col-md-4 d-flex gap-2">
                    <button type="submit" class="btn btn-navy flex-fill">
                        <i class="bi bi-funnel me-1"></i> Filter
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/inventory/history" class="btn btn-outline-secondary">
                        Reset
                    </a>
                </div>
            </form>
        </div>

        <!-- Transactions Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    Audit Transactions (${totalTransactions} Total Recorded)
                </h6>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>Tx ID</th>
                            <th>Timestamp</th>
                            <th>Blood Group</th>
                            <th>Action Type</th>
                            <th>Delta Units</th>
                            <th>Prev &rarr; New Stock</th>
                            <th>Reason / Reference</th>
                            <th>Performed By</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty transactions}">
                                <c:forEach var="tx" items="${transactions}">
                                    <tr>
                                        <td>#${tx.transactionId}</td>
                                        <td class="small text-secondary"><c:out value="${tx.createdAt}"/></td>
                                        <td><span class="blood-pill"><c:out value="${tx.bloodGroup}"/></span></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${tx.transactionType == 'DONATION'}">
                                                    <span class="badge bg-success bg-opacity-10 text-success border border-success border-opacity-25">Donation</span>
                                                </c:when>
                                                <c:when test="${tx.transactionType == 'ISSUE'}">
                                                    <span class="badge bg-primary bg-opacity-10 text-primary border border-primary border-opacity-25">Blood Issue</span>
                                                </c:when>
                                                <c:when test="${tx.transactionType == 'ADJUSTMENT_ADD'}">
                                                    <span class="badge bg-info bg-opacity-10 text-info border border-info border-opacity-25">Adjust (+)</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger bg-opacity-10 text-danger border border-danger border-opacity-25">Adjust (-)</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <strong class="${tx.units > 0 ? 'text-success' : 'text-danger'}">
                                                ${tx.units > 0 ? '+' : ''}${tx.units}
                                            </strong>
                                        </td>
                                        <td class="small">
                                            ${tx.previousStock} &rarr; <strong>${tx.newStock}</strong>
                                        </td>
                                        <td class="small text-dark">
                                            <c:out value="${tx.reason}"/>
                                            <c:if test="${not empty tx.referenceId}">
                                                <span class="text-muted">(Ref #${tx.referenceId})</span>
                                            </c:if>
                                        </td>
                                        <td><span class="badge bg-secondary">${tx.performedBy}</span></td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="8" class="text-center text-muted py-5">
                                        No stock transactions found matching the filter criteria.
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
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/inventory/history?page=${currentPage - 1}&bloodGroup=${bloodGroup}&transactionType=${transactionType}">Previous</a>
                            </li>
                            <c:forEach var="p" begin="1" end="${totalPages}">
                                <li class="page-item ${currentPage == p ? 'active' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/admin/inventory/history?page=${p}&bloodGroup=${bloodGroup}&transactionType=${transactionType}">${p}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/admin/inventory/history?page=${currentPage + 1}&bloodGroup=${bloodGroup}&transactionType=${transactionType}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
