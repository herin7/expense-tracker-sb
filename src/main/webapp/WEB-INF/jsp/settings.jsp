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
    <div class="panel-h">About this build</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">This mini-project build keeps the stack focused on <strong>Spring MVC + JSP + JDBC</strong>: forms, server-side processing, alerts, and report pages. External API keys, chat, and duplicate REST layers were removed so the app is faster to run and easier to submit.</p>
        <p class="muted">Alerts are shown in-app on the <a href="${pageContext.request.contextPath}/alerts">Alerts</a> page.</p>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
