<%-- src/main/webapp/WEB-INF/views/login.jsp --%>
<%--
  The login form (the "V" of MVC). It lives under WEB-INF, so the browser can't open it directly:
  only LoginServlet forwards here. Data from LoginServlet: info (friendly message), error, username.
--%>
<%-- contentType: this page sends HTML in UTF-8. taglib: load the JSTL "core" tags under the prefix c --%>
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

    <%-- ${...} is EL (Expression Language): reads a request attribute; missing = empty, never an error.
         c:if shows the block only when the test is true. c:out prints with HTML escaping (blocks XSS). --%>
    <c:if test="${not empty info}">
        <p class="success"><c:out value="${info}"/></p>
    </c:if>
    <c:if test="${not empty error}">
        <p class="alert-error"><c:out value="${error}"/></p>
    </c:if>

    <%-- contextPath = "/netdex", never hard-coded. novalidate: the server's checks are the real ones. --%>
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
