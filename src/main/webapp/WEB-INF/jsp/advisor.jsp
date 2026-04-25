<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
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
    <div class="panel-h">Purchase Advisor</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">Enter a planned purchase and get a rule-based ALLOW / DELAY / DENY recommendation.<c:if test="${llmAvailable}"> AI commentary is enabled.</c:if><c:if test="${!llmAvailable}"> Add an API key in <a href="${pageContext.request.contextPath}/settings">Settings</a> to enable AI commentary.</c:if></p>
        <form method="post" action="${pageContext.request.contextPath}/advisor/evaluate">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <label class="lbl">Item / description</label>
            <input class="inp" type="text" name="item" value="<c:out value='${item}'/>" placeholder="e.g. New laptop" required/>
            <label class="lbl">Price (₹)</label>
            <input class="inp" type="number" name="price" value="<c:out value='${price}'/>" min="1" step="0.01" required/>
            <label class="lbl">Notes <span class="muted">(optional)</span></label>
            <input class="inp" type="text" name="notes" value="<c:out value='${notes}'/>" placeholder="e.g. Work expense, urgent"/>
            <button type="submit" class="btn btn-primary" style="margin-top:14px;">Evaluate</button>
        </form>
    </div>
</div>

<c:if test="${not empty decision}">
<div class="panel decision-${decision}">
    <div class="panel-h">Result</div>
    <div class="panel-b">
        <p style="margin:0 0 6px;font-size:20px;font-weight:700;">
            <c:choose>
                <c:when test="${decision eq 'ALLOW'}"><span style="color:#006644;">&#10003; ALLOW</span></c:when>
                <c:when test="${decision eq 'DELAY'}"><span style="color:#974f00;">&#9201; DELAY</span></c:when>
                <c:otherwise><span style="color:#de350b;">&#10007; DENY</span></c:otherwise>
            </c:choose>
        </p>
        <p style="margin:0 0 8px;"><c:out value="${reason}"/></p>
        <p class="muted" style="margin:0;">This purchase would account for ~<c:out value="${savingsImpact}"/>% of last month's total spend.</p>
        <c:if test="${not empty llmAdvice}">
            <div style="margin-top:14px;padding:12px;background:#f4f5f7;border-radius:3px;border-left:3px solid #0052cc;">
                <div style="font-size:11px;font-weight:600;text-transform:uppercase;color:#5e6c84;margin-bottom:6px;">AI Commentary</div>
                <p style="margin:0;font-size:14px;"><c:out value="${llmAdvice}"/></p>
            </div>
        </c:if>
    </div>
</div>

<c:if test="${not empty summary}">
<div class="panel">
    <div class="panel-h">Your spending context</div>
    <div class="panel-b">
        <div class="grid-kpi">
            <div class="kpi"><div class="lbl">This month</div><div class="val">₹<c:out value="${summary.thisMonthTotal}"/></div></div>
            <div class="kpi"><div class="lbl">Last month</div><div class="val">₹<c:out value="${summary.lastMonthTotal}"/></div></div>
            <div class="kpi"><div class="lbl">MoM change</div><div class="val"><c:out value="${summary.momChangePercent}"/>%</div></div>
            <div class="kpi"><div class="lbl">Top category</div><div class="val" style="font-size:15px;"><c:out value="${summary.topCategory}"/></div></div>
        </div>
    </div>
</div>
</c:if>
</c:if>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
