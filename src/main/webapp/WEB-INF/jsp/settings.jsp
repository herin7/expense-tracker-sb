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

<form method="post" action="${pageContext.request.contextPath}/settings/save">
    <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>

    <div class="panel">
        <div class="panel-h">Email notifications (Brevo)</div>
        <div class="panel-b">
            <p class="muted" style="margin-top:0;">Sends an HTML email when a CRITICAL alert fires. Requires a Brevo account and API key.</p>
            <label class="lbl">Brevo API key <c:if test="${brevoKeySet}"><span style="color:#006644;">&#10003; saved</span></c:if></label>
            <input class="inp" type="password" name="brevoApiKey" placeholder="${brevoKeySet ? '(already saved — paste to update)' : 'xkeysib-...'}"/>
            <label class="lbl">Recipient email</label>
            <input class="inp" type="email" name="recipientEmail" value="<c:out value='${recipientEmail}'/>" placeholder="you@example.com"/>
            <label class="lbl" style="margin-top:14px;">
                <input type="checkbox" name="emailEnabled" value="on" ${emailEnabled ? 'checked' : ''}/>&nbsp;Enable email notifications
            </label>
        </div>
    </div>

    <div class="panel">
        <div class="panel-h">AI / LLM keys <c:if test="${llmAvailable}"><span style="color:#006644;font-size:11px;font-weight:400;text-transform:none;">&#10003; active</span></c:if></div>
        <div class="panel-b">
            <p class="muted" style="margin-top:0;">Used by the floating chat and Purchase Advisor. Leave blank to keep the existing key. Only one key is needed.</p>
            <label class="lbl">OpenAI API key <c:if test="${openaiKeySet}"><span style="color:#006644;">&#10003; saved</span></c:if></label>
            <input class="inp" type="password" name="openaiApiKey" placeholder="${openaiKeySet ? '(already saved — paste to update)' : 'sk-...'}"/>
            <label class="lbl">Anthropic API key <c:if test="${anthropicKeySet}"><span style="color:#006644;">&#10003; saved</span></c:if></label>
            <input class="inp" type="password" name="anthropicApiKey" placeholder="${anthropicKeySet ? '(already saved — paste to update)' : 'sk-ant-api03-...'}"/>
        </div>
    </div>

    <button type="submit" class="btn btn-primary">Save settings</button>
</form>

<div class="panel" style="margin-top:20px;">
    <div class="panel-h">About this build</div>
    <div class="panel-b">
        <p class="muted" style="margin-top:0;">FlowSpend — Spring MVC + JSP + JDBC expense tracker with budget rules, alert engine, Brevo email, and AI chat via OpenAI / Anthropic.</p>
        <p class="muted">Alerts are shown in-app on the <a href="${pageContext.request.contextPath}/alerts">Alerts</a> page and can trigger email when a CRITICAL rule fires.</p>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
</body>
</html>
