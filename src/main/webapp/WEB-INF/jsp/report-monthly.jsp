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
    <div class="panel-h">Monthly report</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;"><c:out value="${month}"/> <c:out value="${year}"/></p>
        <div style="font-size:22px;font-weight:700;">₹<c:out value="${total}"/></div>
    </div>
</div>

<div class="panel">
    <div class="panel-h">By category</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty byCategory}">
                <p class="muted" style="padding:16px;">No categorized spend.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead><tr><th>Category</th><th>Amount</th></tr></thead>
                    <tbody>
                    <c:forEach items="${byCategory}" var="entry">
                        <tr>
                            <td><c:out value="${entry.key}"/></td>
                            <td>₹<c:out value="${entry.value}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="panel">
    <div class="panel-h">Line items</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty expenses}">
                <p class="muted" style="padding:16px;">No rows.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead><tr><th>Date</th><th>Title</th><th>Category</th><th>Amount</th></tr></thead>
                    <tbody>
                    <c:forEach items="${expenses}" var="e">
                        <tr>
                            <td><c:out value="${e.date}"/></td>
                            <td><c:out value="${e.title}"/></td>
                            <td><c:out value="${e.category}"/></td>
                            <td>₹<c:out value="${e.amount}"/></td>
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
