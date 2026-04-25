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

<div class="banner ${bannerType}">
    <c:out value="${banner}"/>
</div>

<div class="grid-kpi">
    <div class="kpi">
        <div class="lbl">Monthly spend</div>
        <div class="val">₹<c:out value="${dash.monthlySpend}"/></div>
    </div>
    <div class="kpi">
        <div class="lbl">Budget cap</div>
        <div class="val">₹<c:out value="${dash.budget}"/></div>
    </div>
    <div class="kpi">
        <div class="lbl">Forecast (EoM)</div>
        <div class="val">₹<c:out value="${dash.forecast}"/></div>
    </div>
    <div class="kpi">
        <div class="lbl">Risk</div>
        <div class="val risk-<c:out value="${dash.risk}"/>"><c:out value="${dash.risk}"/></div>
    </div>
</div>

<div class="panel" style="margin-top:16px;">
    <div class="panel-h">Insights</div>
    <div class="panel-b">
        <p style="margin:0 0 8px;"><c:out value="${dash.copilotWarning}"/></p>
        <p class="muted" style="margin:0;"><c:out value="${dash.copilotAction}"/></p>
    </div>
</div>

<div class="panel">
    <div class="panel-h">This month</div>
    <div class="panel-b">
        <div class="lbl">Recorded this month</div>
        <div class="val" style="font-size:20px;">₹<c:out value="${monthlyTotal}"/></div>
    </div>
</div>

<div class="panel">
    <div class="panel-h">Recent expenses</div>
    <div class="panel-b" style="padding:0;">
        <c:choose>
            <c:when test="${empty expenses}">
                <p class="muted" style="padding:16px;">No expenses yet. <a href="${pageContext.request.contextPath}/expenses/new">Add one</a>.</p>
            </c:when>
            <c:otherwise>
                <table class="data">
                    <thead><tr><th>Title</th><th>Category</th><th>Date</th><th style="text-align:right;">Amount</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach items="${expenses}" var="e">
                        <tr>
                            <td><strong><c:out value="${e.title}"/></strong></td>
                            <td><c:out value="${e.category}"/></td>
                            <td><c:out value="${e.date}"/></td>
                            <td style="text-align:right;">₹<c:out value="${e.amount}"/></td>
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

<div class="panel">
    <div class="panel-h">Category mix</div>
    <div class="panel-b">
        <c:choose>
            <c:when test="${empty categorySummary}">
                <p class="muted">No category data.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${categorySummary}" var="entry">
                    <c:set var="pct" value="${categorySpendTotal > 0 ? (entry.value / categorySpendTotal) * 100 : 0}"/>
                    <div style="margin-bottom:12px;">
                        <div style="display:flex;justify-content:space-between;font-size:14px;">
                            <span><c:out value="${entry.key}"/></span>
                            <span>₹<c:out value="${entry.value}"/></span>
                        </div>
                        <div class="bar"><i style="width:<c:out value="${pct}"/>%;"></i></div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/expenses/new" style="margin-top:8px;">Add expense</a>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
