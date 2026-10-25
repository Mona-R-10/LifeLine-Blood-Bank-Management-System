<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Blood Availability - LifeLine Blood Bank" />
<c:set var="activePage" value="availability" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="py-5 bg-white border-bottom">
    <div class="container">

        <h1 class="fw-bold text-dark display-5">Current Blood Availability</h1>

    </div>
</div>

<div class="container py-5">
    <div class="row g-4 mb-5">
        <div class="col-lg-8">
            <div class="card card-lifeline shadow-sm">
                <div class="card-header bg-white">
                    <h5 class="card-title fw-bold text-dark mb-0">
                        <i class="bi bi-droplet-half text-danger me-2"></i> Inventory Status Table
                    </h5>

                </div>
                <div class="table-responsive">
                    <table class="table table-custom align-middle">
                        <thead>
                            <tr>
                                <th>Blood Group</th>
                                <th>Available Stock</th>
                                <th>Status</th>
                                <th>Compatible Donor Groups (RBC)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${inventory}">
                                <tr>
                                    <td>
                                        <span class="blood-pill fs-6">
                                            <c:out value="${item.bloodGroup}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <strong class="fs-5 text-dark"><c:out value="${item.availableUnits}"/></strong>
                                        <span class="text-muted small">units</span>
                                    </td>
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
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.bloodGroup == 'O-'}">O- (Universal Donor)</c:when>
                                            <c:when test="${item.bloodGroup == 'O+'}">O+, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'A-'}">A-, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'A+'}">A+, A-, O+, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'B-'}">B-, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'B+'}">B+, B-, O+, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'AB-'}">AB-, A-, B-, O-</c:when>
                                            <c:when test="${item.bloodGroup == 'AB+'}">All Groups (Universal Recipient)</c:when>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="card card-lifeline p-4 mb-4 bg-danger text-white border-0 shadow">
                <h5 class="fw-bold mb-3"><i class="bi bi-telephone-outbound-fill me-2"></i> Emergency Blood Request?</h5>
                <p class="small text-white-50 mb-3">
                    If your hospital or clinic has an immediate emergency need for rare blood groups or trauma units, contact our emergency dispatch coordinator directly:
                </p>
                <div class="p-3 bg-white bg-opacity-10 rounded-3 mb-3 border border-white border-opacity-25">
                    <div class="small text-white-50">24x7 Emergency Helpline</div>
                    <div class="fs-4 fw-bold">+91 (22) 2500-LIFE</div>
                </div>

            </div>


        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
