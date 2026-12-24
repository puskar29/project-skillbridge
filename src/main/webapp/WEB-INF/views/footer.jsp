<%--
  Shared footer partial.
  Include it at the end of <body> with: <jsp:include page="footer.jsp"></jsp:include>
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cp" value="${pageContext.request.contextPath}"></c:set>
<footer class="main-footer">
  <div class="footer-inner">
    <div class="footer-brand">
      <a href="${cp}/index" class="logo">
        <img src="${cp}/assets/images/logo-skillbridge.png" alt="SkillBridge">
      </a>
      <p>Bridging students to real-world opportunities — internships, workshops, hackathons and more.</p>
      <div class="footer-social" aria-label="Social links (coming soon)">
        <span class="footer-social-placeholder" title="Facebook page coming soon" aria-label="Facebook (coming soon)"><i class="fa-brands fa-facebook"></i></span>
        <span class="footer-social-placeholder" title="Twitter page coming soon" aria-label="Twitter (coming soon)"><i class="fa-brands fa-x-twitter"></i></span>
        <span class="footer-social-placeholder" title="LinkedIn page coming soon" aria-label="LinkedIn (coming soon)"><i class="fa-brands fa-linkedin"></i></span>
        <span class="footer-social-placeholder" title="Instagram page coming soon" aria-label="Instagram (coming soon)"><i class="fa-brands fa-instagram"></i></span>
      </div>
      <p class="footer-note">Social profiles coming soon.</p>
    </div>

    <div class="footer-col">
      <h4>Platform</h4>
      <ul>
        <li><a href="${cp}/index">Home</a></li>
        <li><a href="${cp}/opportunity">Opportunities</a></li>
        <li><a href="${cp}/internship">Internships</a></li>
        <li><a href="${cp}/workshop">Workshops</a></li>
      </ul>
    </div>

    <div class="footer-col">
      <h4>Company</h4>
      <ul>
        <li><a href="${cp}/about">About Us</a></li>
        <li><a href="${cp}/contact">Contact</a></li>
        <li><span class="footer-placeholder" title="Coming soon">Careers <small>Soon</small></span></li>
        <li><span class="footer-placeholder" title="Coming soon">Blog <small>Soon</small></span></li>
      </ul>
    </div>

    <div class="footer-col">
      <h4>Legal</h4>
      <ul>
        <li><span class="footer-placeholder" title="Coming soon">Terms of Service <small>Soon</small></span></li>
        <li><span class="footer-placeholder" title="Coming soon">Privacy Policy <small>Soon</small></span></li>
        <li><span class="footer-placeholder" title="Coming soon">Cookie Policy <small>Soon</small></span></li>
      </ul>
    </div>
  </div>
  <div class="footer-bottom">
    <p>© 2026 SkillBridge. All rights reserved.</p>
  </div>
</footer>
