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
    <h1>Spend smarter.<br/><span>Stress never.</span></h1>
    <p>
        FlowSpend is your AI-assisted expense HQ: log purchases, see live budgets,
        get purchase verdicts, and chat with a copilot that actually knows your numbers.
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
    </div>
</section>

<section class="gz-features" aria-label="Features">
    <article class="gz-card">
        <span class="gz-tag">Live</span>
        <h3>Per-user data</h3>
        <p>Every profile, expense, and alert is scoped to you. Share the app with roommates or your study group — nobody sees anyone else’s rows.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">MVC</span>
        <h3>Dashboard insights</h3>
        <p>Month-to-date totals, a simple forecast, risk hints from your own data — no external APIs required for the course demo.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">Control</span>
        <h3>Budgets &amp; alerts</h3>
        <p>Category caps, monthly guardrails, and automatic nudges when spending patterns go off the rails — without the boring spreadsheet energy.</p>
    </article>
    <article class="gz-card">
        <span class="gz-tag">Reports</span>
        <h3>Monthly breakdowns</h3>
        <p>Slice any month by category, spot drift early, and walk into payday with receipts (metaphorically — we’re not printing paper).</p>
    </article>
</section>

<p class="gz-footer-note">Demo login after first boot: <strong>demo@local.dev</strong> / <strong>demo123</strong> (change in production).</p>
</body>
</html>
