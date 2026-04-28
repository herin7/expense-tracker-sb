<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<%@ include file="/WEB-INF/jsp/fragments/jira-head.jspf" %>
<body class="jira-app">
<div class="layout">
<%@ include file="/WEB-INF/jsp/fragments/jira-sidebar.jspf" %>
<div class="layout-main">
<%@ include file="/WEB-INF/jsp/fragments/jira-topbar.jspf" %>
<div class="layout-scroll">

<div class="panel">
    <div class="panel-h">Claude-powered AI Tax Consultant</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">
            Ask tax-saving and filing questions. This page uses Anthropic Claude API with your configured key.
            <c:if test="${!anthropicConfigured}">
                <br/>Anthropic key is missing. Add it in <a href="${pageContext.request.contextPath}/settings">Settings</a>.
            </c:if>
        </p>
        <form method="post" action="${pageContext.request.contextPath}/tax-consultant/ask">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <label class="lbl">Your tax question</label>
            <textarea class="inp" name="question" rows="4" style="width:100%;max-width:900px;resize:vertical;" placeholder="Example: I am a salaried employee, should I choose old or new regime for FY 2025-26?" required><c:out value="${question}"/></textarea>
            <button class="btn btn-primary" type="submit" style="margin-top:12px;">Ask consultant</button>
        </form>
    </div>
</div>

<c:if test="${not empty error}">
    <div class="flash-err"><c:out value="${error}"/></div>
</c:if>

<c:if test="${not empty answer}">
    <div class="panel">
        <div class="panel-h">Consultant response</div>
        <div class="panel-b">
            <pre class="api" style="white-space:pre-wrap;"><c:out value="${answer}"/></pre>
        </div>
    </div>
</c:if>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
