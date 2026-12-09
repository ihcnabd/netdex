<%-- src/main/webapp/WEB-INF/views/home.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · Home</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<main class="wide">
    <div class="topbar">
        <h1>netdex</h1>
        <form method="post" action="${pageContext.request.contextPath}/logout">
            <button type="submit" class="secondary">Log out</button>
        </form>
    </div>

    <p>Welcome, <strong><c:out value="${sessionScope.currentUser.username}"/></strong>.</p>
    <p>You are logged in. The device inventory comes with the next feature.</p>
</main>
</body>
</html>
