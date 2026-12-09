<%-- src/main/webapp/WEB-INF/views/login.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · Log in</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<main>
    <h1>Log in to netdex</h1>

    <c:if test="${not empty info}">
        <p class="success"><c:out value="${info}"/></p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="alert-error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
        <label for="username">Username</label>
        <input id="username" name="username" value="<c:out value='${username}'/>" required autofocus>

        <label for="password">Password</label>
        <input id="password" name="password" type="password" required>

        <button type="submit">Log in</button>
    </form>

    <p class="switch">No account yet? <a href="${pageContext.request.contextPath}/register">Create one</a></p>
</main>
</body>
</html>
