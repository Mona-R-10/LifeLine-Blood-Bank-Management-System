<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Contact Us - LifeLine Blood Bank" />
<c:set var="activePage" value="contact" />

<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="py-5 bg-white border-bottom">
    <div class="container">
        <span class="badge bg-danger bg-opacity-10 text-danger px-3 py-2 rounded-pill fw-bold mb-2">Get in Touch</span>
        <h1 class="fw-bold text-dark display-5">Contact</h1>

    </div>
</div>

<div class="container py-5">
    <div class="row g-5">
        <div class="col-lg-5">
            <h4 class="fw-bold text-dark mb-4">Center Information</h4>

            <div class="d-flex align-items-start gap-3 mb-4">
                <div class="metric-icon red flex-shrink-0">
                    <i class="bi bi-geo-alt-fill"></i>
                </div>
                <div>
                    <h6 class="fw-bold text-dark mb-1">Central Blood Bank Location</h6>
                    <p class="text-secondary small mb-0">
                        LifeLine Healthcare Complex, 3rd Floor East Wing, Medical Square, Chennai- 400001.
                    </p>

                </div>
            </div>

            <div class="d-flex align-items-start gap-3 mb-4">
                <div class="metric-icon navy flex-shrink-0">
                    <i class="bi bi-telephone-fill"></i>
                </div>
                <div>
                    <h6 class="fw-bold text-dark mb-1">Helplines &amp; Emergency Dispatch</h6>
                    <p class="text-secondary small mb-0">
                        General: +91 (22) 2500-1122<br>
                        24x7 Emergency Requisition: +91 98765-43210
                    </p>
                </div>
            </div>

            <div class="d-flex align-items-start gap-3 mb-4">
                <div class="metric-icon green flex-shrink-0">
                    <i class="bi bi-envelope-fill"></i>
                </div>
                <div>
                    <h6 class="fw-bold text-dark mb-1">Email Correspondence</h6>
                    <p class="text-secondary small mb-0">
                        General: info@lifelinebloodbank.org<br>
                        Coordination: donor.help@lifelinebloodbank.org
                    </p>
                </div>
            </div>

            <div class="d-flex align-items-start gap-3">
                <div class="metric-icon amber flex-shrink-0">
                    <i class="bi bi-clock-fill"></i>
                </div>
                <div>
                    <h6 class="fw-bold text-dark mb-1">Operating Hours</h6>
                    <p class="text-secondary small mb-0">
                        Voluntary Donations: Mon – Sat: 8:00 AM – 7:00 PM<br>
                        Emergency Requisition Dispatch: 24 Hours / 7 Days a Week
                    </p>
                </div>
            </div>
        </div>

        <div class="col-lg-7">
            <div class="card card-lifeline p-4 p-md-5 shadow-sm">
                <h4 class="fw-bold text-dark mb-3">Send a Message or Inquiry</h4>
                <p class="text-muted small mb-4">Have questions about setting up a community blood drive or corporate camp? Leave a message.</p>

                <form onsubmit="alert('Thank you for reaching out! In this academic demo, your inquiry has been simulated.'); return false;">
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Your Name</label>
                            <input type="text" class="form-control" required placeholder="Full Name">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Your Email</label>
                            <input type="email" class="form-control" required placeholder="name@example.com">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Phone Number</label>
                            <input type="tel" class="form-control" required placeholder="Mobile Number">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Subject</label>
                            <select class="form-select" required>
                                <option value="">Select Topic</option>
                                <option value="camp">Organize a Blood Donation Camp</option>
                                <option value="hospital">Hospital Tie-up Inquiry</option>
                                <option value="donor">Voluntary Donor Question</option>
                                <option value="other">Other Feedback</option>
                            </select>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Message</label>
                            <textarea class="form-control" rows="4" required placeholder="How can our blood bank team assist you?"></textarea>
                        </div>
                        <div class="col-12 mt-4">
                            <button type="submit" class="btn btn-navy btn-lg w-100">
                                <i class="bi bi-send-fill me-2"></i> Send Inquiry
                            </button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
