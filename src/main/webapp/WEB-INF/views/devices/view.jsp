<%-- src/main/webapp/WEB-INF/views/devices/view.jsp --%>
<%--
  One device with all its fields, plus Edit and Delete.
  Data from DeviceServlet.showDetail(): device (Device), info (optional message after a redirect).
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · <c:out value="${device.name}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<main class="wide">
    <p><a href="${pageContext.request.contextPath}/devices">&larr; All devices</a></p>

    <c:if test="${not empty info}">
        <p class="success"><c:out value="${info}"/></p>
    </c:if>

    <div class="title-row">
        <h1><c:out value="${device.name}"/></h1>
        <span class="badge badge-${device.status}">${device.status.label}</span>
    </div>

    <%-- A definition list: label (dt) / value (dd) pairs. Every value typed by a user goes through c:out. --%>
    <dl class="details">
        <dt>Type</dt>               <dd>${device.deviceType.label}</dd>
        <dt>IP address</dt>         <dd class="mono"><c:out value="${device.ipAddress}"/></dd>
        <dt>MAC address</dt>        <dd class="mono"><c:out value="${device.macAddress}"/></dd>
        <dt>Vendor</dt>             <dd><c:out value="${device.vendor}" default="—"/></dd>
        <dt>Serial number</dt>      <dd><c:out value="${device.serialNumber}" default="—"/></dd>
        <dt>Location</dt>           <dd><c:out value="${device.location}" default="—"/></dd>
        <dt>Ports</dt>              <dd><c:out value="${device.portCount}" default="—"/></dd>
        <dt>Purchase date</dt>      <dd><c:out value="${device.purchaseDate}" default="—"/></dd>
        <dt>Warranty until</dt>
        <dd>
            <c:out value="${device.warrantyExpiry}" default="—"/>
            <c:if test="${device.warrantyExpired}"><span class="badge badge-INACTIVE">expired</span></c:if>
        </dd>
        <dt>Contact email</dt>      <dd><c:out value="${device.contactEmail}" default="—"/></dd>
        <dt>Notes</dt>              <dd class="notes"><c:out value="${device.notes}" default="—"/></dd>
        <dt>Added</dt>              <dd>${device.createdAtText}</dd>
        <dt>Last change</dt>        <dd>${device.updatedAtText}</dd>
    </dl>

    <div class="actions">
        <c:url var="editUrl" value="/devices/edit"><c:param name="id" value="${device.id}"/></c:url>
        <a class="button" href="${editUrl}">Edit</a>

        <%-- Delete changes data, so it's a POST form (never a link). The browser asks for confirmation first. --%>
        <form method="post" action="${pageContext.request.contextPath}/devices/delete"
              onsubmit="return confirm('Delete this device? This cannot be undone.');">
            <input type="hidden" name="id" value="${device.id}">
            <button type="submit" class="danger">Delete</button>
        </form>
    </div>
</main>
</body>
</html>
