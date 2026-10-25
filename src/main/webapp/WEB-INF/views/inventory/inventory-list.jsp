<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Blood Inventory - LifeLine Blood Bank" />
<c:set var="adminActive" value="inventory" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Blood Inventory Reserves</h4>
            <span class="text-muted small">Real-time stock balances across all 8 blood groups</span>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/inventory/adjust" class="btn btn-blood btn-sm shadow-sm">
                <i class="bi bi-sliders me-1"></i> Manual Stock Adjustment
            </a>
            <a href="${pageContext.request.contextPath}/admin/inventory/history" class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-clock-history me-1"></i> View Audit History
            </a>
        </div>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <!-- Inventory Stock Cards -->
        <div class="row g-3 mb-4">
            <c:forEach var="item" items="${inventory}">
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
                                    <span class="badge badge-status badge-critical"><i class="bi bi-exclamation-octagon-fill me-1"></i> Empty Stock</span>
                                </c:when>
                                <c:when test="${item.lowStock}">
                                    <span class="badge badge-status badge-low-stock"><i class="bi bi-exclamation-triangle-fill me-1"></i> Low Stock (&le; ${item.lowStockThreshold})</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-status badge-normal"><i class="bi bi-check-circle-fill me-1"></i> Sufficient</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="mt-3 d-flex justify-content-center gap-1">
                            <a href="${pageContext.request.contextPath}/admin/inventory/adjust?bloodGroup=${item.bloodGroup}" class="btn btn-outline-danger btn-sm py-1 px-2" style="font-size: 0.78rem;">
                                Adjust
                            </a>
                            <button type="button" class="btn btn-outline-secondary btn-sm py-1 px-2" style="font-size: 0.78rem;"
                                    data-bs-toggle="modal" data-bs-target="#thresholdModal_${item.bloodGroup.replace('+', 'pos').replace('-', 'neg')}">
                                Threshold
                            </button>
                        </div>
                    </div>

                    <!-- Modal to configure threshold per group -->
                    <div class="modal fade" id="thresholdModal_${item.bloodGroup.replace('+', 'pos').replace('-', 'neg')}" tabindex="-1" aria-hidden="true">
                        <div class="modal-dialog modal-sm">
                            <div class="modal-content">
                                <form action="${pageContext.request.contextPath}/admin/inventory/threshold" method="post">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="bloodGroup" value="${item.bloodGroup}">
                                    <div class="modal-header">
                                        <h6 class="modal-title fw-bold">Set Threshold (${item.bloodGroup})</h6>
                                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                                    </div>
                                    <div class="modal-body">
                                        <label class="form-label small">Low Stock Alert Threshold (units):</label>
                                        <input type="number" class="form-control" name="threshold" value="${item.lowStockThreshold}" min="0" required>
                                        <div class="form-text small">Alert triggers when available units drop to or below this number.</div>
                                    </div>
                                    <div class="modal-footer">
                                        <button type="button" class="btn btn-secondary btn-sm" data-bs-dismiss="modal">Cancel</button>
                                        <button type="submit" class="btn btn-primary btn-sm">Save</button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <!-- Detailed Table -->
        <div class="card card-lifeline">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h6 class="card-title fw-bold text-dark mb-0">
                    <i class="bi bi-table text-danger me-2"></i> Inventory Ledger Summary
                </h6>
                <a href="${pageContext.request.contextPath}/admin/reports/export?type=inventory" class="btn btn-outline-success btn-sm">
                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Export Inventory CSV
                </a>
            </div>

            <div class="table-responsive">
                <table class="table table-custom align-middle">
                    <thead>
                        <tr>
                            <th>Blood Group</th>
                            <th>Available Units</th>
                            <th>Reserved Units</th>
                            <th>Total Issued</th>
                            <th>Low-Stock Alert Level</th>
                            <th>Status</th>
                            <th>Last Database Update</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${inventory}">
                            <tr>
                                <td><span class="blood-pill fs-6"><c:out value="${item.bloodGroup}"/></span></td>
                                <td><strong class="fs-6 text-dark"><c:out value="${item.availableUnits}"/></strong> units</td>
                                <td><c:out value="${item.reservedUnits}"/> units</td>
                                <td><c:out value="${item.issuedUnits}"/> units</td>
                                <td>&le; <c:out value="${item.lowStockThreshold}"/> units</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.critical}">
                                            <span class="badge badge-status badge-critical">Out of Stock</span>
                                        </c:when>
                                        <c:when test="${item.lowStock}">
                                            <span class="badge badge-status badge-low-stock">Low Stock</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-status badge-normal">Adequate</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="small text-secondary"><c:out value="${item.lastUpdated}"/></td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/admin/inventory/adjust?bloodGroup=${item.bloodGroup}" class="btn btn-sm btn-outline-danger py-1 px-2">
                                        <i class="bi bi-sliders me-1"></i> Adjust
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
