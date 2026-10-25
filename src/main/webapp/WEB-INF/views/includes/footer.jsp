<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<footer class="footer-lifeline pt-5 pb-3">
    <div class="container">
        <div class="row g-4">
            <div class="col-lg-4 col-md-6">
                <div class="d-flex align-items-center gap-2 mb-3">
                    <img src="${pageContext.request.contextPath}/assets/images/logo.svg" alt="LifeLine Logo" width="34" height="34">
                    <span class="fs-4 fw-bold text-white">Life<span class="text-danger">Line</span></span>
                </div>


            </div>

            <div class="col-lg-2 col-md-6">
                <h6 class="text-white fw-bold mb-3">Quick Links</h6>
                <ul class="list-unstyled small">
                    <li class="mb-2"><a href="${pageContext.request.contextPath}/home"><i class="bi bi-chevron-right text-danger"></i> Home</a></li>
                    <li class="mb-2"><a href="${pageContext.request.contextPath}/about"><i class="bi bi-chevron-right text-danger"></i> About Us</a></li>
                    <li class="mb-2"><a href="${pageContext.request.contextPath}/availability"><i class="bi bi-chevron-right text-danger"></i> Blood Stock</a></li>
                    <li class="mb-2"><a href="${pageContext.request.contextPath}/donate"><i class="bi bi-chevron-right text-danger"></i> Become a Donor</a></li>
                    <li class="mb-2"><a href="${pageContext.request.contextPath}/contact"><i class="bi bi-chevron-right text-danger"></i> Contact</a></li>
                </ul>
            </div>

            <div class="col-lg-3 col-md-6">
                <h6 class="text-white fw-bold mb-3">Donor Guidance</h6>
                <ul class="list-unstyled small text-secondary">
                    <li class="mb-2"><i class="bi bi-check2 text-success me-2"></i>Age between 18 and 65 years</li>
                    <li class="mb-2"><i class="bi bi-check2 text-success me-2"></i>Weight at least 50 kg</li>
                    <li class="mb-2"><i class="bi bi-check2 text-success me-2"></i>Donation interval: 90 days minimum</li>
                    <li class="mb-2 text-warning small"><i class="bi bi-exclamation-triangle me-1"></i>Final medical eligibility must be assessed by certified healthcare personnel.</li>
                </ul>
            </div>

            <div class="col-lg-3 col-md-6">
                <h6 class="text-white fw-bold mb-3">Contact Info</h6>
                <p class="small text-secondary mb-2">
                    <i class="bi bi-geo-alt text-danger me-2"></i> Central Blood Center, Healthcare Hub, Chennai.
                </p>
                <p class="small text-secondary mb-2">
                    <i class="bi bi-telephone text-danger me-2"></i> +91 (22) 2500-LIFE / 98765-43210
                </p>
                <p class="small text-secondary mb-2">
                    <i class="bi bi-envelope text-danger me-2"></i> contact@lifelinebloodbank.org
                </p>

            </div>
        </div>

        <hr class="border-secondary my-4">

        <div class="d-flex flex-column flex-md-row justify-content-between align-items-center small text-secondary">

            <div class="mt-2 mt-md-0">
                <a href="${pageContext.request.contextPath}/login" class="text-secondary text-decoration-none me-3">
                    <i class="bi bi-lock me-1"></i> Staff Login
                </a>

            </div>
        </div>
    </div>
</footer>

<!-- Bootstrap 5 Bundle JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<!-- Custom JavaScript -->
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
