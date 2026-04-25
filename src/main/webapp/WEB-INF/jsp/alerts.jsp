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
    <div class="panel-h">Stored alerts</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">REST: <code>/api/alerts</code> — same data as below.</p>
        <pre class="api" id="apiPreview">Loading…</pre>
    </div>
</div>

<c:forEach items="${alerts}" var="a">
    <div class="panel <c:choose><c:when test="${a.severity eq 'CRITICAL'}">decision-DENY</c:when><c:when test="${a.severity eq 'WARN'}">decision-DELAY</c:when><c:otherwise>decision-ALLOW</c:otherwise></c:choose>">
        <div class="panel-b">
            <div style="font-size:11px;font-weight:700;text-transform:uppercase;color:#5e6c84;"><c:out value="${a.severity}"/></div>
            <p style="margin:8px 0 0;"><c:out value="${a.message}"/></p>
            <p class="muted" style="margin:4px 0 0;font-size:12px;"><c:out value="${a.createdAt}"/></p>
            <c:if test="${!a.acknowledged}">
                <form method="post" action="${pageContext.request.contextPath}/alerts/ack" style="margin-top:12px;">
                    <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
                    <input type="hidden" name="id" value="${a.id}"/>
                    <button type="submit" class="btn btn-subtle">Acknowledge</button>
                </form>
            </c:if>
        </div>
    </div>
</c:forEach>
<c:if test="${empty alerts}">
    <p class="muted">No alerts.</p>
</c:if>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
<script>
fetch('${pageContext.request.contextPath}/api/alerts?limit=20').then(function (r) { return r.json(); }).then(function (d) {
    document.getElementById('apiPreview').textContent = JSON.stringify(d, null, 2);
}).catch(function (e) { document.getElementById('apiPreview').textContent = String(e); });
</script>
</body>
</html>
