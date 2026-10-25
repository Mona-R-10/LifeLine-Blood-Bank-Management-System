<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Requisition #${bloodRequest.requestId} - LifeLine Blood Bank" />
<c:set var="adminActive" value="requests" />

<jsp:include page="/WEB-INF/views/includes/admin-header.jsp" />
<jsp:include page="/WEB-INF/views/includes/admin-sidebar.jsp" />

<main class="admin-main">
    <div class="admin-topbar">
        <div>
            <h4 class="fw-bold text-dark m-0">Blood Requisition #${bloodRequest.requestId}</h4>
            <span class="text-muted small">Transfusion request processing and stock dispatch</span>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/requests" class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-arrow-left me-1"></i> Back to Requests
            </a>
        </div>
    </div>

    <div class="admin-content">
        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="row g-4">
            <!-- Left Column: Request Details & Actions -->
            <div class="col-lg-8">
                <div class="card card-lifeline p-4 mb-4">
                    <div class="d-flex justify-content-between align-items-start mb-4 pb-3 border-bottom">
                        <div>
                            <span class="badge bg-${bloodRequest.priority == 'CRITICAL' ? 'danger' : (bloodRequest.priority == 'URGENT' ? 'warning text-dark' : 'secondary')} fs-6 mb-2">
                                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${bloodRequest.priority} Priority
                            </span>
                            <h3 class="fw-bold text-dark mb-1">
                                Patient: <c:out value="${bloodRequest.recipientName}"/>
                            </h3>
                            <div class="text-muted small">Hospital: <c:out value="${bloodRequest.hospitalName}"/></div>
                        </div>
                        <div class="text-end">
                            <span class="badge badge-status badge-${bloodRequest.status.toLowerCase()} fs-6">
                                Status: <c:out value="${bloodRequest.status}"/>
                            </span>
                            <div class="text-muted small mt-1">Requested: <c:out value="${bloodRequest.requestDate}"/></div>
                        </div>
                    </div>

                    <div class="row g-4 mb-4">
                        <div class="col-sm-4 text-center p-3 bg-light rounded-3">
                            <div class="small text-muted text-uppercase fw-semibold">Required Group</div>
                            <div class="blood-pill fs-4 my-1"><c:out value="${bloodRequest.bloodGroup}"/></div>
                        </div>
                        <div class="col-sm-4 text-center p-3 bg-light rounded-3">
                            <div class="small text-muted text-uppercase fw-semibold">Units Requested</div>
                            <div class="fs-3 fw-bold text-dark my-1">${bloodRequest.unitsRequested}</div>
                        </div>
                        <div class="col-sm-4 text-center p-3 bg-light rounded-3">
                            <div class="small text-muted text-uppercase fw-semibold">Remaining Needed</div>
                            <div class="fs-3 fw-bold ${bloodRequest.remainingUnits > 0 ? 'text-danger' : 'text-success'} my-1">
                                ${bloodRequest.remainingUnits}
                            </div>
                        </div>
                    </div>

                    <!-- Workflow Actions -->
                    <div class="p-3 bg-light rounded-3 border">
                        <h6 class="fw-bold text-dark mb-2">Administrative Actions:</h6>
                        <div class="d-flex flex-wrap gap-2">
                            <!-- Pending Status: Approve or Reject -->
                            <c:if test="${bloodRequest.status == 'PENDING'}">
                                <form action="${pageContext.request.contextPath}/admin/requests/process" method="post" class="d-inline m-0">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="requestId" value="${bloodRequest.requestId}">
                                    <input type="hidden" name="status" value="APPROVED">
                                    <button type="submit" class="btn btn-success btn-sm">
                                        <i class="bi bi-check-circle-fill me-1"></i> Approve Requisition
                                    </button>
                                </form>

                                <form action="${pageContext.request.contextPath}/admin/requests/process" method="post" class="d-inline m-0">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="requestId" value="${bloodRequest.requestId}">
                                    <input type="hidden" name="status" value="REJECTED">
                                    <button type="submit" class="btn btn-outline-danger btn-sm" onclick="return confirm('Are you sure you want to REJECT this blood request?');">
                                        <i class="bi bi-x-circle me-1"></i> Reject
                                    </button>
                                </form>
                            </c:if>

                            <!-- Approved / Partial Status: Issue Blood Button -->
                            <c:if test="${(bloodRequest.status == 'APPROVED' || bloodRequest.status == 'PENDING') && bloodRequest.remainingUnits > 0}">
                                <button type="button" class="btn btn-blood btn-sm shadow-sm"
                                        onclick="openIssueModal('${bloodRequest.requestId}', '${bloodRequest.bloodGroup}', ${bloodRequest.remainingUnits}, '${bloodRequest.hospitalName}')">
                                    <i class="bi bi-box-arrow-right me-1"></i> Issue Blood Against Request
                                </button>
                            </c:if>

                            <c:if test="${bloodRequest.status == 'ISSUED'}">
                                <span class="badge bg-success p-2">
                                    <i class="bi bi-check2-all me-1"></i> Requisition completely fulfilled and issued.
                                </span>
                            </c:if>
                        </div>
                    </div>
                </div>

                <!-- Past Issues History for this Request -->
                <div class="card card-lifeline">
                    <div class="card-header bg-white">
                        <h6 class="card-title fw-bold text-dark mb-0">
                            <i class="bi bi-clock-history text-danger me-2"></i> Units Dispatched Against this Request
                        </h6>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-custom align-middle">
                            <thead>
                                <tr>
                                    <th>Issue ID</th>
                                    <th>Units Dispatched</th>
                                    <th>Dispatch Date</th>
                                    <th>Issued By</th>
                                    <th>Notes</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty issues}">
                                        <c:forEach var="iss" items="${issues}">
                                            <tr>
                                                <td>#${iss.issueId}</td>
                                                <td><strong class="text-success">${iss.unitsIssued} unit(s)</strong></td>
                                                <td><c:out value="${iss.issueDate}"/></td>
                                                <td><c:out value="${iss.issuedBy}"/></td>
                                                <td class="small text-muted"><c:out value="${not empty iss.notes ? iss.notes : 'N/A'}"/></td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="5" class="text-center text-muted py-3">No blood units dispatched yet.</td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Right Column: Live Inventory & Compatibility Reference -->
            <div class="col-lg-4">
                <!-- Current Inventory Status -->
                <div class="card card-lifeline p-4 mb-4">
                    <h6 class="fw-bold text-dark mb-3">
                        <i class="bi bi-droplet-half text-danger me-1"></i> Current Stock in Bank (${bloodRequest.bloodGroup})
                    </h6>

                    <c:choose>
                        <c:when test="${not empty inventory}">
                            <div class="p-3 bg-light rounded-3 text-center mb-3">
                                <div class="small text-muted text-uppercase">Available In Inventory</div>
                                <div class="fs-2 fw-bold ${inventory.availableUnits >= bloodRequest.remainingUnits ? 'text-success' : 'text-danger'}">
                                    ${inventory.availableUnits} units
                                </div>
                                <div class="small text-muted mt-1">
                                    <c:choose>
                                        <c:when test="${inventory.availableUnits >= bloodRequest.remainingUnits}">
                                            <i class="bi bi-check-circle-fill text-success me-1"></i> Sufficient stock available
                                        </c:when>
                                        <c:otherwise>
                                            <i class="bi bi-exclamation-triangle-fill text-danger me-1"></i> Insufficient units in bank!
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-warning small">Inventory record not initialized.</div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Blood Group Compatibility Guidance -->
                <div class="card card-lifeline p-4">
                    <h6 class="fw-bold text-dark mb-2">
                        <i class="bi bi-heart-pulse text-danger me-1"></i> RBC Compatibility Reference
                    </h6>
                    <p class="small text-muted mb-3">
                        For recipient group <strong>${bloodRequest.bloodGroup}</strong>, red blood cell compatibility:
                    </p>

                    <div class="d-flex flex-wrap gap-1 mb-3">
                        <c:forEach var="cbg" items="${compatibleGroups}">
                            <span class="blood-pill fs-6">${cbg}</span>
                        </c:forEach>
                    </div>

                    <div class="p-2 bg-light rounded small text-muted border">
                        <i class="bi bi-info-circle me-1 text-primary"></i> <strong>Administrative Guidance Notice:</strong>
                        Compatibility listings are administrative reference guidelines. Actual patient transfusion eligibility requires clinical crossmatching by certified laboratory personnel.
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<!-- Issue Blood Modal -->
<div class="modal fade" id="issueBloodModal" tabindex="-1" aria-labelledby="issueBloodModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/admin/requests/issue" method="post" class="needs-validation" novalidate>
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="requestId" id="modalRequestId" value="${bloodRequest.requestId}">

                <div class="modal-header">
                    <h5 class="modal-title fw-bold" id="issueBloodModalLabel">
                        <i class="bi bi-box-arrow-right text-danger me-2"></i> Issue Blood Units
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>

                <div class="modal-body">
                    <div class="alert alert-info py-2 small mb-3">
                        Requisition Group: <strong id="modalBloodGroup">${bloodRequest.bloodGroup}</strong> |
                        Remaining Required: <strong id="modalRemainingUnits">${bloodRequest.remainingUnits}</strong> units
                    </div>

                    <div class="mb-3">
                        <label for="modalUnitsToIssue" class="form-label fw-semibold">Units to Dispatch <span class="text-danger">*</span></label>
                        <input type="number" class="form-control" id="modalUnitsToIssue" name="unitsToIssue" 
                               min="1" max="${bloodRequest.remainingUnits}" value="1" required>
                        <div class="form-text">Cannot exceed remaining required units or available stock.</div>
                        <div class="invalid-feedback">Please enter valid unit count.</div>
                    </div>

                    <div class="mb-3">
                        <label for="modalNotes" class="form-label fw-semibold">Dispatch Notes / Courier Bag #</label>
                        <input type="text" class="form-control" id="modalNotes" name="notes" placeholder="Cold chain package #, recipient liaison name">
                    </div>

                    <div class="small text-muted">
                        <i class="bi bi-shield-lock-fill text-danger me-1"></i> Transaction is executed atomically. Inventory is decremented and audited immediately.
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-blood">
                        <i class="bi bi-check-circle-fill me-1"></i> Confirm &amp; Dispatch Blood
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/admin-footer.jsp" />
