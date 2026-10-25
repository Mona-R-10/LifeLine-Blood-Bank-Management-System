<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="LifeLine Blood Bank - Every Drop Counts" />
<c:set var="activePage" value="home" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<!-- Hero Section -->
<section class="hero-section">
    <div class="container position-relative" style="z-index: 2;">
        <div class="row align-items-center">
            <div class="col-lg-7">

                <h1 class="hero-title">
                    Every Drop Counts.<br>
                    <span>Every Life Matters.</span>
                </h1>
<br>
<br>
                <div class="d-flex flex-wrap gap-3">
                    <a href="${pageContext.request.contextPath}/donate" class="btn btn-blood btn-lg shadow">
                        <i class="bi bi-person-plus-fill me-2"></i> Become a Donor
                    </a>
                    <a href="${pageContext.request.contextPath}/availability" class="btn btn-outline-light btn-lg">
                        <i class="bi bi-search me-2"></i> Check Blood Availability
                    </a>
                </div>
            </div>

            </div>
        </div>
    </div>
</section>

<!-- Blood Stock Availability Section (Real-Time from MySQL) -->
<section class="py-5 bg-white border-bottom">
    <div class="container">
        <div class="text-center mb-5">
            <span class="text-danger fw-bold text-uppercase small tracking-wide">Live Bank Status</span>
            <h2 class="fw-bold text-dark mt-1">Real-Time Blood Availability</h2>

        </div>

        <div class="row g-3">
            <c:forEach var="item" items="${inventory}">
                <div class="col-xl-3 col-lg-3 col-md-4 col-sm-6">
                    <div class="stock-card ${item.critical ? 'critical' : (item.lowStock ? 'low-stock' : 'normal')}">
                        <div class="stock-badge-group">
                            <c:out value="${item.bloodGroup}"/>
                        </div>
                        <div class="stock-number">
                            <c:out value="${item.availableUnits}"/>
                        </div>
                        <div class="stock-label">Units Available</div>
                        
                        <div class="mt-3 pt-2 border-top">
                            <c:choose>
                                <c:when test="${item.critical}">
                                    <span class="badge badge-status badge-critical"><i class="bi bi-exclamation-octagon-fill me-1"></i> Out of Stock</span>
                                </c:when>
                                <c:when test="${item.lowStock}">
                                    <span class="badge badge-status badge-low-stock"><i class="bi bi-exclamation-triangle-fill me-1"></i> Low Stock</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-status badge-normal"><i class="bi bi-check-circle-fill me-1"></i> Available</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <div class="text-center mt-4">
            <a href="${pageContext.request.contextPath}/availability" class="btn btn-outline-secondary btn-sm">
                <i class="bi bi-table me-1"></i> View Detailed Availability &amp; Compatibility Table
            </a>
        </div>
    </div>
</section>

<!-- The Donation Process -->
<section class="py-5 bg-light">
    <div class="container">
        <div class="text-center mb-5">
            <span class="text-danger fw-bold text-uppercase small">Simple &amp; Safe</span>
            <h2 class="fw-bold text-dark mt-1">The Blood Donation Process</h2>

        </div>

        <div class="row g-4">
            <div class="col-md-3">
                <div class="card h-100 border-0 shadow-sm p-4 text-center rounded-4">
                    <div class="rounded-circle bg-danger bg-opacity-10 text-danger d-inline-flex align-items-center justify-content-center mx-auto mb-3" style="width: 64px; height: 64px;">
                        <i class="bi bi-clipboard2-check-fill fs-3"></i>
                    </div>
                    <h5 class="fw-bold">1. Registration</h5>
                    <p class="small text-muted mb-0">Provide basic contact info and complete a voluntary donor health questionnaire.</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 border-0 shadow-sm p-4 text-center rounded-4">
                    <div class="rounded-circle bg-primary bg-opacity-10 text-primary d-inline-flex align-items-center justify-content-center mx-auto mb-3" style="width: 64px; height: 64px;">
                        <i class="bi bi-heart-pulse-fill fs-3"></i>
                    </div>
                    <h5 class="fw-bold">2. Medical Check</h5>
                    <p class="small text-muted mb-0">Qualified medical staff measure your hemoglobin, blood pressure, pulse, and temperature.</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 border-0 shadow-sm p-4 text-center rounded-4">
                    <div class="rounded-circle bg-danger bg-opacity-10 text-danger d-inline-flex align-items-center justify-content-center mx-auto mb-3" style="width: 64px; height: 64px;">
                        <i class="bi bi-droplet-fill fs-3"></i>
                    </div>
                    <h5 class="fw-bold">3. Donation</h5>
                    <p class="small text-muted mb-0">A single-use, sterile needle draws approximately 350-450 ml of whole blood in 8 to 10 minutes.</p>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 border-0 shadow-sm p-4 text-center rounded-4">
                    <div class="rounded-circle bg-success bg-opacity-10 text-success d-inline-flex align-items-center justify-content-center mx-auto mb-3" style="width: 64px; height: 64px;">
                        <i class="bi bi-cup-hot-fill fs-3"></i>
                    </div>
                    <h5 class="fw-bold">4. Refreshment</h5>
                    <p class="small text-muted mb-0">Rest for 10-15 minutes with hydration and healthy snacks before resuming regular routine.</p>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- Eligibility Guidance & Disclaimer -->
<section class="py-5 bg-white border-top border-bottom">
    <div class="container">
        <div class="row align-items-center g-4">
            <div class="col-lg-6">
                <span class="text-danger fw-bold text-uppercase small">General Guidance</span>
                <h2 class="fw-bold text-dark mt-1">Who Can Donate Blood?</h2>
                <p class="text-muted">
                    Most healthy individuals are eligible to donate blood. Below are standard guidelines:
                </p>
                <div class="row g-3">
                    <div class="col-sm-6">
                        <div class="d-flex align-items-start gap-2">
                            <i class="bi bi-check-circle-fill text-success fs-5"></i>
                            <div>
                                <h6 class="mb-0 fw-bold">Age: 18 – 65 years</h6>
                                <small class="text-muted">Regular adult donors in sound health.</small>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="d-flex align-items-start gap-2">
                            <i class="bi bi-check-circle-fill text-success fs-5"></i>
                            <div>
                                <h6 class="mb-0 fw-bold">Weight: 50 kg or above</h6>
                                <small class="text-muted">Safe blood collection standard.</small>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="d-flex align-items-start gap-2">
                            <i class="bi bi-check-circle-fill text-success fs-5"></i>
                            <div>
                                <h6 class="mb-0 fw-bold">Hemoglobin: &ge; 12.5 g/dl</h6>
                                <small class="text-muted">Screened at donation station.</small>
                            </div>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="d-flex align-items-start gap-2">
                            <i class="bi bi-check-circle-fill text-success fs-5"></i>
                            <div>
                                <h6 class="mb-0 fw-bold">Interval: 90 Days</h6>
                                <small class="text-muted">Minimum rest period between donations.</small>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="alert alert-warning d-flex align-items-start gap-2 mt-4" role="alert">
                    <i class="bi bi-shield-exclamation fs-4 flex-shrink-0"></i>
                    <div class="small">
                        <strong>Clinical Medical Notice:</strong> The eligibility criteria presented here serve as general informative guidance for an academic project demonstration. Actual clinical eligibility must always be evaluated and confirmed by certified medical personnel.
                    </div>
                </div>
            </div>

            <div class="col-lg-6">
                <div class="p-4 bg-light rounded-4 border">
                    <h4 class="fw-bold text-dark mb-3">Why Blood Donation Matters</h4>

                    <div class="d-flex align-items-center gap-3 p-3 bg-white rounded-3 mb-2 shadow-sm">
                        <i class="bi bi-heartbreak-fill fs-2 text-danger"></i>
                        <div>
                            <div class="fw-bold text-dark">Trauma &amp; Emergency Surgeries</div>
                            <div class="text-muted small">Severe accidents can require up to 50 pints of blood.</div>
                        </div>
                    </div>
                    <div class="d-flex align-items-center gap-3 p-3 bg-white rounded-3 mb-2 shadow-sm">
                        <i class="bi bi-capsule fs-2 text-primary"></i>
                        <div>
                            <div class="fw-bold text-dark">Cancer &amp; Chemotherapy Care</div>
                            <div class="text-muted small">Platelet transfusions support cancer patients during aggressive chemotherapy.</div>
                        </div>
                    </div>
                    <div class="d-flex align-items-center gap-3 p-3 bg-white rounded-3 shadow-sm">
                        <i class="bi bi-bandaid fs-2 text-success"></i>
                        <div>
                            <div class="fw-bold text-dark">Chronic Hematological Conditions</div>
                            <div class="text-muted small">Thalassemia and sickle cell patients require lifelong bi-weekly transfusions.</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- Call To Action & Configurable Contact Banner -->
<section class="py-5" style="background: linear-gradient(135deg, #102a43 0%, #1e3a5f 100%); color: #ffffff;">
    <div class="container text-center">
        <h2 class="fw-bold mb-3">Ready to Make a Difference?</h2>
        <p class="text-light mx-auto mb-4" style="max-width: 600px;">
            Register as a voluntary blood donor today and help save lives across your community.
        </p>
        <div class="d-flex justify-content-center gap-3">
            <a href="${pageContext.request.contextPath}/donate" class="btn btn-blood btn-lg">
                <i class="bi bi-person-heart me-1"></i> Register as Voluntary Donor
            </a>
            <a href="${pageContext.request.contextPath}/contact" class="btn btn-outline-light btn-lg">
                <i class="bi bi-telephone-fill me-1"></i> Get in Touch
            </a>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
