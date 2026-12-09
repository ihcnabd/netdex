<%-- src/main/webapp/WEB-INF/views/register.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · Create an account</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f4f5f7; margin: 0; }
        main { max-width: 380px; margin: 60px auto; background: #fff; padding: 28px; border-radius: 8px;
               box-shadow: 0 1px 4px rgba(0, 0, 0, .12); }
        h1 { margin-top: 0; font-size: 1.4rem; }
        label { display: block; margin-top: 14px; font-weight: 600; font-size: .9rem; }
        input { width: 100%; box-sizing: border-box; padding: 8px; margin-top: 4px;
                border: 1px solid #c4c8cf; border-radius: 4px; }
        .error { color: #b3261e; font-size: .85rem; margin-top: 4px; }
        .success { background: #e5f4e4; color: #1e5b1d; padding: 10px; border-radius: 4px; }
        button { margin-top: 20px; width: 100%; padding: 10px; border: 0; border-radius: 4px;
                 background: #1f4e9c; color: #fff; font-weight: 600; cursor: pointer; }
    </style>
</head>
<body>
<main>
    <h1>Create an account</h1>

    <c:if test="${created}">
        <p class="success">Account created. You can now log in.</p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/register" novalidate>
        <label for="username">Username</label>
        <input id="username" name="username" value="<c:out value='${username}'/>" required>
        <c:if test="${not empty errors.username}">
            <div class="error"><c:out value="${errors.username}"/></div>
        </c:if>

        <label for="email">Email</label>
        <input id="email" name="email" type="email" value="<c:out value='${email}'/>" required>
        <c:if test="${not empty errors.email}">
            <div class="error"><c:out value="${errors.email}"/></div>
        </c:if>

        <label for="password">Password</label>
        <input id="password" name="password" type="password" required>
        <c:if test="${not empty errors.password}">
            <div class="error"><c:out value="${errors.password}"/></div>
        </c:if>

        <label for="confirmPassword">Confirm password</label>
        <input id="confirmPassword" name="confirmPassword" type="password" required>
        <c:if test="${not empty errors.confirmPassword}">
            <div class="error"><c:out value="${errors.confirmPassword}"/></div>
        </c:if>

        <button type="submit">Create account</button>
    </form>
</main>
</body>
</html>
