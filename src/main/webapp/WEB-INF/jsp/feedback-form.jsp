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

<c:if test="${not empty flashOk}"><div class="flash-ok"><c:out value="${flashOk}"/></div></c:if>
<c:if test="${not empty flashErr}"><div class="flash-err"><c:out value="${flashErr}"/></div></c:if>

<div class="panel">
    <div class="panel-h">Citizen/Admin data collection</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">
            Use this form to collect suggestions, complaints, or requirement notes from citizens and administrators.
        </p>
        <form method="post" action="${pageContext.request.contextPath}/feedback">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;">
                <div>
                    <label class="lbl">Name</label>
                    <input class="inp" type="text" name="submitterName" placeholder="Enter full name" required/>
                </div>
                <div>
                    <label class="lbl">Email</label>
                    <input class="inp" type="email" name="submitterEmail" placeholder="name@example.com" required/>
                </div>
                <div>
                    <label class="lbl">Role</label>
                    <select class="inp" name="roleType">
                        <option value="CITIZEN">Citizen</option>
                        <option value="ADMIN">Administrator</option>
                    </select>
                </div>
                <div>
                    <label class="lbl">Priority</label>
                    <select class="inp" name="priority">
                        <option value="LOW">Low</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HIGH">High</option>
                    </select>
                </div>
            </div>
            <div style="margin-top:12px;">
                <label class="lbl">Message</label>
                <textarea class="inp" name="message" rows="5" placeholder="Describe issue, suggestion, or requirement..." required style="width:100%;resize:vertical;"></textarea>
            </div>
            <div style="margin-top:14px;">
                <button class="btn btn-primary" type="submit">Submit feedback</button>
                <a class="btn btn-subtle" href="${pageContext.request.contextPath}/reports/feedback">View report</a>
            </div>
        </form>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
