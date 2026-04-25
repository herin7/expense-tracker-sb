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
    <title>Onboarding — FlowSpend</title>
</head>
<body class="gz-page">
<header class="gz-nav">
    <a class="gz-logo" href="${pageContext.request.contextPath}/">FlowSpend</a>
    <span class="gz-btn" style="cursor:default;border-style:dashed;">Step 1 of 1</span>
</header>
<div class="gz-auth-wrap">
    <div class="gz-auth-card" style="max-width:480px;">
        <h1>Let’s tune your profile</h1>
        <p class="sub">Hey <c:out value="${displayName}"/> — these numbers power budgets, AI context, and alerts. You can change them later in Settings.</p>
        <form method="post" action="${pageContext.request.contextPath}/onboarding/complete">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <div class="gz-field">
                <label for="displayName">Display name</label>
                <input id="displayName" name="displayName" type="text" maxlength="80" value="<c:out value='${displayName}'/>" placeholder="What should we call you?"/>
            </div>
            <div class="gz-field">
                <label for="salary">Monthly take-home (₹)</label>
                <input id="salary" name="salary" type="number" step="100" min="0" required value="<c:out value='${salary}'/>"/>
            </div>
            <div class="gz-field">
                <label for="city">City (optional)</label>
                <input id="city" name="city" type="text" maxlength="120" value="<c:out value='${city}'/>" placeholder="Where you mostly spend"/>
            </div>
            <div class="gz-field">
                <label for="familySize">Household size</label>
                <input id="familySize" name="familySize" type="number" min="1" max="20" required value="<c:out value='${familySize}'/>"/>
            </div>
            <button type="submit" class="gz-btn gz-btn-primary" style="width:100%;margin-top:8px;border:none;cursor:pointer;">Save &amp; enter app</button>
        </form>
    </div>
</div>
</body>
</html>
