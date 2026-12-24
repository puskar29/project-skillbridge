<%--
  Created by IntelliJ IDEA.
  User: puskarthapamagar
  Date: 10/10/2026
  Time: 8:20 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cp" value="${pageContext.request.contextPath}"></c:set>

<!DOCTYPE html>
<html lang="en">

<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Applications | Organizer | SkillBridge</title>
  <link rel="shortcut icon" href="${cp}/assets/images/logo-skillbridge.png" type="image/png">

  <!-- google fonts -->
  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@500;600;700&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">

  <!-- font awsome -->
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/7.3.1/css/all.css"
        integrity="sha384-7WvIYI4vLdL28Kb0e0uLmaY+AFg62zUFE8P4OgFsKy0m93wWgDxFmdtVTkKNTJi8"
        crossorigin="anonymous" referrerpolicy="no-referrer" />

  <!-- tailwind css — the table below is styled with utilities from here -->
  <script src="https://cdn.tailwindcss.com"></script>
  <script src="${cp}/assets/js/tailwind.config.js"></script>

  <!-- css — everything except the table -->
  <link rel="stylesheet" href="${cp}/assets/css/organizer.css">
</head>

<body>
<!-- Dark background that appears behind the menu on small screens -->
<div class="sidebar-overlay" id="sidebarOverlay" onclick="closeSidebar()"></div>

<!-- SIDEBAR (menu on the left) -->
<jsp:include page="organizer-sidebar.jsp">
  <jsp:param name="activePage" value="applications"/>
</jsp:include>


<!-- MAIN CONTENT (right side) -->
<div class="main-area">

  <header class="topbar">
    <div class="topbar-title">
      <h1>Applications</h1>
      <p>Review and approve internship applications</p>
    </div>
    <div class="topbar-actions">
      <a href="${cp}/index" class="view-site" target="_blank">
        <i class="fa-solid fa-arrow-up-right-from-square"></i> View Site
      </a>
      <button class="hamburger-btn" onclick="openSidebar()" aria-label="Toggle sidebar">
        <i class="fa-solid fa-bars"></i>
      </button>
    </div>
  </header>

  <div class="content">

    <div class="type-tabs" role="tablist">
      <button type="button" class="type-tab active" data-filter="all" onclick="filterStatus(this, 'appsBody')">All</button>
      <button type="button" class="type-tab" data-filter="pending" onclick="filterStatus(this, 'appsBody')">Pending</button>
      <button type="button" class="type-tab" data-filter="approved" onclick="filterStatus(this, 'appsBody')">Approved</button>
      <button type="button" class="type-tab" data-filter="rejected" onclick="filterStatus(this, 'appsBody')">Rejected</button>
      <button type="button" class="type-tab" data-filter="waitlist" onclick="filterStatus(this, 'appsBody')">Waitlist</button>
    </div>

    <div class="panel">
      <div class="panel-header">
        <h2>All Applications</h2>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm [&_th]:whitespace-nowrap [&_th]:border-b [&_th]:border-[#90caf9] [&_th]:bg-[#e3f2fd] [&_th]:px-3.5 [&_th]:py-3 [&_th]:text-left [&_th]:font-heading [&_th]:text-[11px] [&_th]:font-semibold [&_th]:uppercase [&_th]:tracking-wider [&_th]:text-[#546e7e] [&_td]:border-b [&_td]:border-[#e3f2fd] [&_td]:px-3.5 [&_td]:py-3.5 [&_td]:align-middle [&_td]:text-[#0d47a1] [&_tr:last-child_td]:border-b-0 [&_tbody_tr:hover_td]:bg-[#e3f2fd]">
          <thead>
          <tr>
            <th>Applicant</th>
            <th>Internship</th>
            <th>Institute</th>
            <th>Resume</th>
            <th>Applied</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
          </thead>
          <tbody id="appsBody">
          <c:forEach items="${applications}" var="application">
            <tr data-status="${application.status.name().toLowerCase()}">
              <td>
                <strong>
                  <c:out value="${application.student.firstName}"/>
                  <c:out value="${application.student.lastName}"/>
                </strong>
              </td>
              <td><c:out value="${application.internship.title}"/></td>
              <td><c:out value="${application.student.college}"/></td>
              <td>
                <c:choose>
                  <c:when test="${not empty application.student.resumeFile}">
                    <a href="${cp}/uploads/resumes/${application.student.resumeFile}" target="_blank" rel="noopener">
                      <i class="fa-solid fa-file-pdf"></i> View PDF
                    </a>
                  </c:when>
                  <c:otherwise>Not uploaded</c:otherwise>
                </c:choose>
              </td>
              <td><c:out value="${application.appliedAt}"/></td>
              <td>
                <span class="status-${application.status.name().toLowerCase()}">
                  <c:out value="${application.status}"/>
                </span>
                <c:if test="${not empty application.decisionNote}">
                  <div class="decision-note-text"><c:out value="${application.decisionNote}"/></div>
                </c:if>
              </td>
              <td>
                <c:if test="${application.status.name() == 'PENDING'}">
                  <form method="post" class="decision-form"
                        action="${cp}/organizer/applications/${application.id}/status">
                    <input type="text" name="decisionNote" class="decision-note-input"
                           placeholder="Interview date / next steps / reason (optional)" maxlength="1500">
                    <div class="decision-actions">
                      <button type="submit" name="status" value="APPROVED"
                              class="decision-btn decision-approve" title="Approve and email student">
                        <i class="fa-solid fa-check"></i>
                        <span>Approve</span>
                      </button>
                      <button type="submit" name="status" value="REJECTED"
                              class="decision-btn decision-reject" title="Reject and email student">
                        <i class="fa-solid fa-xmark"></i>
                        <span>Reject</span>
                      </button>
                    </div>
                  </form>
                </c:if>
                <c:if test="${application.status.name() == 'APPROVED'}">
                  <form method="post" class="decision-form"
                        action="${cp}/organizer/applications/${application.id}/note">
                    <input type="text" name="decisionNote" class="decision-note-input"
                           placeholder="Interview date / venue / next steps to email..." maxlength="1500" required>
                    <button type="submit" class="decision-btn decision-send" title="Email interview details to student">
                      <i class="fa-solid fa-paper-plane"></i>
                      <span>Send Details</span>
                    </button>
                  </form>
                </c:if>
              </td>
            </tr>
          </c:forEach>
          </tbody>
        </table>
      </div>
    </div>

  </div>
</div>

<!-- Custom yes/no modal (used by delete and status buttons) -->
<jsp:include page="organizer-modal.jsp"></jsp:include>


<!-- Small popup message (showToast in admin.js) -->
<div class="toast" id="toast">
  <i class="fa-solid fa-circle-check"></i>
  <p id="toastMsg">Saved successfully</p>
</div>

<script src="${cp}/assets/js/organizer.js"></script>
</body>

</html>