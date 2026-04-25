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
    <title>Create account — FlowSpend</title>
    <%@ include file="/WEB-INF/jsp/fragments/auth-base.jspf" %>
</head>
<body class="auth-body">
<div class="auth-wrap">
    <div class="auth-card">
        <div class="auth-brand">FlowSpend</div>
        <h1>Create account</h1>
        <p class="auth-sub">Six-character password minimum. You will set budget details next.</p>
        <c:if test="${not empty registerError}">
            <div class="auth-alert err"><c:out value="${registerError}"/></div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/perform-register" autocomplete="on">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <div class="auth-field">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" autocomplete="email" required
                       value="<c:out value='${emailValue}'/>"/>
            </div>
            <div class="auth-field">
                <label for="displayName">Display name (optional)</label>
                <input id="displayName" name="displayName" type="text" maxlength="80" placeholder="How we greet you"
                       value="<c:out value='${displayNameValue}'/>"/>
            </div>
            <div class="auth-field">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" autocomplete="new-password" required minlength="6"/>
            </div>
            <button type="submit" class="auth-btn">Create account</button>
        </form>
        <p class="auth-linkrow">Already have an account? <a href="${pageContext.request.contextPath}/login">Sign in</a> · <a href="${pageContext.request.contextPath}/">Home</a></p>
    </div>
</div>
</body>
</html>
