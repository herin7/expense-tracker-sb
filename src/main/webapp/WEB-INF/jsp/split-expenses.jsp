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
    <div class="panel-h">Add group expense</div>
    <div class="panel-b">
        <form method="post" action="${pageContext.request.contextPath}/split-expenses">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <label class="lbl">Title</label>
            <input class="inp" type="text" name="title" placeholder="Dinner, Cab, Trip hotel" required/>
            <label class="lbl">Total amount (₹)</label>
            <input class="inp" type="number" min="1" step="0.01" name="totalAmount" required/>
            <label class="lbl">Paid by</label>
            <input class="inp" type="text" name="paidBy" placeholder="Amit" required/>
            <label class="lbl">Participants (comma-separated)</label>
            <input class="inp" type="text" name="participantsCsv" placeholder="Amit, Ravi, Neha" required/>
            <button type="submit" class="btn btn-primary" style="margin-top:12px;">Save split</button>
        </form>
    </div>
</div>

<div class="panel">
    <div class="panel-h">Settlement summary</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty settlementRows}">
                <p class="muted" style="padding:16px;">No split data available.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead><tr><th>Person</th><th>Status</th><th>Balance</th></tr></thead>
                    <tbody>
                    <c:forEach items="${settlementRows}" var="s">
                        <tr>
                            <td><c:out value="${s.name}"/></td>
                            <td><c:out value="${s.status}"/></td>
                            <td>₹<c:out value="${s.balance}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="panel">
    <div class="panel-h">Saved group expenses</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty rows}">
                <p class="muted" style="padding:16px;">No group expenses yet.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead><tr><th>Created at</th><th>Title</th><th>Total</th><th>Paid by</th><th>Participants</th></tr></thead>
                    <tbody>
                    <c:forEach items="${rows}" var="r">
                        <tr>
                            <td><c:out value="${r.createdAt}"/></td>
                            <td><c:out value="${r.title}"/></td>
                            <td>₹<c:out value="${r.totalAmount}"/></td>
                            <td><c:out value="${r.paidBy}"/></td>
                            <td><c:out value="${r.participantsCsv}"/></td>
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
