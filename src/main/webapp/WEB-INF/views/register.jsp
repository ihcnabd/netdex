<%-- src/main/webapp/WEB-INF/views/register.jsp --%>
<%--
  The registration form. Reached only through RegisterServlet. After a failed submit, the servlet sends:
    errors    Map field → message (one per wrong field)
    username, email   the values typed, to refill the form (passwords are never sent back)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · Create an account</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<main>
    <h1>Create an account</h1>

    <form method="post" action="${pageContext.request.contextPath}/register" novalidate>
        <label for="username">Username</label>
        <input id="username" name="username" value="<c:out value='${username}'/>" required>
        <%-- errors.username reads the "username" key of the errors map --%>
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

    <p class="switch">Already have an account? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
</main>
</body>
</html>
