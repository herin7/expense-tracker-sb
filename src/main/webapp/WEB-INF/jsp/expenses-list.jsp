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
    <div style="display:flex;justify-content:flex-end;margin-bottom:16px;">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/expenses/new">Add expense</a>
    </div>
    <div class="panel">
        <div class="panel-h">All expenses</div>
        <div class="panel-b" style="padding:0;">
            <c:choose>
                <c:when test="${empty expenses}">
                    <p class="muted" style="padding:16px;">No expenses.</p>
                </c:when>
                <c:otherwise>
                    <table class="data">
                        <thead><tr><th>Title</th><th>Amount</th><th>Category</th><th>Date</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach items="${expenses}" var="e">
                            <tr>
                                <td><c:out value="${e.title}"/></td>
                                <td>₹<c:out value="${e.amount}"/></td>
                                <td><c:out value="${e.category}"/></td>
                                <td><c:out value="${e.date}"/></td>
                                <td style="text-align:right;">
                                    <form method="post" action="${pageContext.request.contextPath}/expenses/delete/${e.id}" style="display:inline;">
                                        <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
                                        <button type="submit" class="btn btn-danger" style="padding:4px 10px;font-size:12px;">Delete</button>
                                    </form>
                                </td>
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
