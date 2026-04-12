<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head>
    <title>Expense Tracker</title>

    <style>
        body {
            font-family: 'Segoe UI', sans-serif;
            margin: 0;
            background: linear-gradient(135deg, #667eea, #764ba2);
        }

        .container {
            max-width: 850px;
            margin: 40px auto;
            background: white;
            padding: 30px;
            border-radius: 20px;
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
            animation: fadeIn 0.8s ease-in-out;
        }

        h1 {
            text-align: center;
            margin-bottom: 25px;
        }

        .form-row {
            display: flex;
            justify-content: space-between;
        }

        input {
            padding: 12px;
            margin: 8px;
            border-radius: 10px;
            border: 1px solid #ddd;
            width: 48%;
        }

        input:focus {
            outline: none;
            border: 2px solid #667eea;
            box-shadow: 0 0 10px rgba(102,126,234,0.5);
        }

        button {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: white;
            padding: 12px 25px;
            border: none;
            border-radius: 12px;
            cursor: pointer;
            margin: 10px;
            transition: 0.3s;
        }

        button:hover {
            transform: scale(1.05);
            box-shadow: 0 10px 20px rgba(0,0,0,0.2);
        }

        .expense {
            background: #f9f9f9;
            padding: 15px;
            margin-top: 15px;
            border-radius: 12px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            transition: 0.3s;
        }

        .expense:hover {
            transform: translateY(-5px);
            background: #f1f3ff;
        }

        .amount {
            color: green;
            font-weight: bold;
        }

        .delete-btn {
            background: #ff4d4d;
        }

        .total {
            text-align: right;
            font-size: 18px;
            font-weight: bold;
            margin-top: 20px;
        }

        .alert {
            text-align: center;
            margin: 15px 0;
            padding: 10px;
            border-radius: 10px;
            font-weight: bold;
        }

        .alert.success {
            background: #e6ffe6;
            color: #2e7d32;
        }

        .alert.danger {
            background: #ffe6e6;
            color: #d32f2f;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
    </style>

    <script>
        function showSuccess() {
            alert("✅ Expense Added Successfully!");
        }
    </script>

</head>

<body>

<div class="container">

    <h1>💰 Expense Tracker</h1>

    <div class="alert ${alertType}">
        ${alert}
    </div>

    <!-- FORM -->
    <form action="/expenses" method="post" onsubmit="showSuccess()">

        <div class="form-row">
            <input type="text" name="title" placeholder="Title" required>
            <input type="number" name="amount" placeholder="Amount" required>
        </div>

        <div class="form-row">
            <input type="text" name="category" placeholder="Category" required>
            <input type="date" name="date" required>
        </div>

        <button type="submit">➕ Add Expense</button>
    </form>

    <%
        java.util.List expenses = (java.util.List) request.getAttribute("expenses");

        if (expenses != null && !expenses.isEmpty()) {
            for (Object obj : expenses) {
                com.finance.expense_tracker.Expense e =
                        (com.finance.expense_tracker.Expense) obj;
    %>

    <div class="expense">
        <div>
            <strong><%= e.getTitle() %></strong><br>
            <%= e.getCategory() %> | <%= e.getDate() %>
        </div>

        <div>
            <div class="amount">₹<%= e.getAmount() %></div>

            <form action="/expenses/delete/<%= e.getId() %>" method="post">
                <button class="delete-btn">Delete</button>
            </form>
        </div>
    </div>

    <%
        }
    } else {
    %>

    <p style="text-align:center; color:gray;">No expenses yet 😴</p>

    <%
        }
    %>

    <div class="total">
        Monthly Total: ₹${monthlyTotal}
    </div>


    <!-- ✅ CATEGORY BREAKDOWN START -->
    <h3 style="margin-top:25px;">📊 Category Breakdown</h3>

    <%
        java.util.Map categorySummary =
                (java.util.Map) request.getAttribute("categorySummary");

        if (categorySummary != null && !categorySummary.isEmpty()) {
            for (Object key : categorySummary.keySet()) {
    %>

    <div class="expense">
        <div>
            <strong><%= key %></strong>
        </div>

        <div class="amount">
            ₹<%= categorySummary.get(key) %>
        </div>
    </div>

    <%
        }
    } else {
    %>

    <p style="text-align:center; color:gray;">No category data</p>

    <%
        }
    %>

</div>

</body>
</html>