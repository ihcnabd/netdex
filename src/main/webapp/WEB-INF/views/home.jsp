<%-- src/main/webapp/WEB-INF/views/home.jsp --%>
<%--
  Home page after login. Reached only through HomeServlet (JSPs under WEB-INF can't be opened directly),
  and only by logged-in users (AuthFilter). HomeServlet puts "deviceCount" on the request.
--%>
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
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<main class="wide">
    <%-- c:out escapes HTML: a username can never inject a <script> into the page (XSS) --%>
    <h1>Welcome, <c:out value="${sessionScope.currentUser.username}"/></h1>

    <div class="cards">
        <a class="card" href="${pageContext.request.contextPath}/devices">
            <span class="card-number"><c:out value="${deviceCount}"/></span>
            <span class="card-label">devices in the inventory</span>
        </a>
        <a class="card" href="${pageContext.request.contextPath}/devices/new">
            <span class="card-number">+</span>
            <span class="card-label">add a device</span>
        </a>
    </div>
</main>
</body>
</html>
