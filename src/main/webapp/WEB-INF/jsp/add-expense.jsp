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
    <div class="panel-h">New expense</div>
    <div class="panel-b">
        <form method="post" action="${pageContext.request.contextPath}/expenses" style="max-width:420px;">
            <%@ include file="/WEB-INF/jsp/fragments/csrf-hidden.jspf" %>
            <label class="lbl">Title</label>
            <input class="inp" name="title" required placeholder="Groceries"/>
            <label class="lbl">Amount (₹)</label>
            <input class="inp" name="amount" type="number" step="0.01" min="0" required/>
            <label class="lbl">Category</label>
            <input class="inp" name="category" list="cats" required placeholder="Food"/>
            <datalist id="cats">
                <option>Food</option>
                <option>Transport</option>
                <option>electronics</option>
                <option>Rent</option>
            </datalist>
            <label class="lbl">Date</label>
            <input class="inp" name="date" type="date" required id="dexp"/>
            <div style="margin-top:16px;display:flex;gap:8px;">
                <button type="submit" class="btn btn-primary">Save</button>
                <a class="btn btn-subtle" href="${pageContext.request.contextPath}/expenses">Cancel</a>
            </div>
        </form>
    </div>
</div>

</div>
</div>
</div>
<%@ include file="/WEB-INF/jsp/fragments/jira-chat.jspf" %>
<script>
(function () {
    var d = new Date();
    var el = document.getElementById('dexp');
    if (el && !el.value) {
        el.value = d.getFullYear() + '-' + String(d.getMonth()+1).padStart(2,'0') + '-' + String(d.getDate()).padStart(2,'0');
    }
})();
</script>
</body>
</html>
