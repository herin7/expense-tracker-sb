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

<div class="grid-kpi">
    <div class="kpi">
        <div class="lbl">Total submissions</div>
        <div class="val"><c:out value="${totalSubmissions}"/></div>
    </div>
    <c:forEach items="${priorityCounts}" var="entry">
        <div class="kpi">
            <div class="lbl"><c:out value="${entry.key}"/> priority</div>
            <div class="val"><c:out value="${entry.value}"/></div>
        </div>
    </c:forEach>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-h">Recent feedback records</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty rows}">
                <p class="muted" style="padding:16px;">No feedback submitted yet.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead>
                    <tr>
                        <th>Submitted at</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Priority</th>
                        <th>Message</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${rows}" var="r">
                        <tr>
                            <td><c:out value="${r.createdAt}"/></td>
                            <td><c:out value="${r.submitterName}"/></td>
                            <td><c:out value="${r.submitterEmail}"/></td>
                            <td><c:out value="${r.roleType}"/></td>
                            <td><c:out value="${r.priority}"/></td>
                            <td><c:out value="${r.message}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
