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
    <title>Sign in — FlowSpend</title>
    <%@ include file="/WEB-INF/jsp/fragments/auth-base.jspf" %>
</head>
<body class="auth-body">
<div class="auth-wrap">
    <div class="auth-card">
        <div class="auth-brand">FlowSpend</div>
        <h1>Sign in</h1>
        <p class="auth-sub">Use the email and password you registered with.</p>
        <c:if test="${not empty loginError}">
            <div class="auth-alert err"><c:out value="${loginError}"/></div>
        </c:if>
        <c:if test="${not empty registered}">
            <div class="auth-alert ok"><c:out value="${registered}"/></div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/perform-login" autocomplete="on">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <div class="auth-field">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" autocomplete="username" required placeholder="you@example.com"/>
            </div>
            <div class="auth-field">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" autocomplete="current-password" required/>
            </div>
            <button type="submit" class="auth-btn">Continue</button>
        </form>
        <p class="auth-linkrow">No account? <a href="${pageContext.request.contextPath}/register">Create one</a> · <a href="${pageContext.request.contextPath}/">Home</a></p>
    </div>
</div>
</body>
</html>
