<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <c:if test="${not empty _csrf}">
    <meta name="csrf-token" content="${_csrf.token}"/>
    <meta name="csrf-header" content="${_csrf.headerName}"/>
    </c:if>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/gen-z.css"/>
    <title>FlowSpend — money, tracked your way</title>
</head>
<body class="gz-page">
<header class="gz-nav">
    <a class="gz-logo" href="${pageContext.request.contextPath}/">FlowSpend</a>
    <div class="gz-nav-links">
        <c:choose>
            <c:when test="${signedIn}">
                <a class="gz-btn gz-btn-primary" href="${pageContext.request.contextPath}/dashboard">Open app</a>
                <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                    <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
                    <button type="submit" class="gz-btn">Log out</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="gz-btn" href="${pageContext.request.contextPath}/login">Log in</a>
                <a class="gz-btn gz-btn-primary" href="${pageContext.request.contextPath}/register">Create account</a>
            </c:otherwise>
        </c:choose>
    </div>
</header>

<section class="gz-hero">
    <h1>FlowSpend mini project.<br/><span>MVC, JDBC, reports.</span></h1>
    <p>
        A complete Spring MVC web app for Advance Java Programming: collect user data,
        process it on server-side resources, maintain relational consistency via JDBC, and generate reports.
    </p>
    <div class="gz-cta-row">
        <c:choose>
            <c:when test="${signedIn}">
                <a class="gz-btn gz-btn-primary" href="${pageContext.request.contextPath}/dashboard">Go to dashboard</a>
            </c:when>
            <c:otherwise>
                <a class="gz-btn gz-btn-primary" href="${pageContext.request.contextPath}/register">Start free</a>
                <a class="gz-btn" href="${pageContext.request.contextPath}/login">I already have an account</a>
            </c:otherwise>
        </c:choose>
        <a class="gz-btn" href="${pageContext.request.contextPath}/feedback">Try data collection form</a>
        <a class="gz-btn" href="${pageContext.request.contextPath}/reports/feedback">View generated report</a>
    </div>
</section>

<section class="gz-features" aria-label="Features">
    <article class="gz-card">
        <span class="gz-tag">Collect</span>
        <h3>User Data Collection</h3>
        <p>Interactive forms capture expenses and citizen/admin feedback with role, priority, and detailed message fields.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">Process</span>
        <h3>Server-Side Processing</h3>
        <p>Spring MVC controllers and services validate user submissions, compute analytics, and trigger alert logic.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">Persist</span>
        <h3>JDBC Data Integrity</h3>
        <p>All features are backed by relational schema tables and JdbcTemplate repositories for consistent data storage.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">Reports</span>
        <h3>Automatic Report Generation</h3>
        <p>Generate monthly expense reports and feedback analytics reports to support functional requirements and evaluation demos.</p>
    </article>
</section>

<p class="gz-footer-note">Demo login after first boot: <strong>demo@local.dev</strong> / <strong>demo123</strong> (change in production).</p>
</body>
</html>
