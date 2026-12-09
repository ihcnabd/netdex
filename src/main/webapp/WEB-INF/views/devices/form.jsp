<%-- src/main/webapp/WEB-INF/views/devices/form.jsp --%>
<%--
  ONE page for both "Add device" and "Edit device".
  Data from DeviceServlet.showForm():
    form            DeviceForm   the values to show (empty, from the database, or what the user typed)
    deviceId        Integer      null = add, a number = edit that device
    errors          Map          field name → error message (only after a failed submit)
    deviceTypes, deviceStatuses  the dropdown choices

  This form is the brief's "form with as many data types as possible":
    text (name, vendor, serial, location), choice lists (type, status), IP address, MAC address,
    number (ports), dates (purchase, warranty), email (contact), long text (notes).
  Every field is checked AGAIN on the server (DeviceService): the browser's checks can be skipped
  by anyone (Postman, curl), so they're only a convenience.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="editing" value="${deviceId != null}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · ${editing ? 'Edit device' : 'Add device'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<main class="wide">
    <p><a href="${pageContext.request.contextPath}/devices">&larr; All devices</a></p>
    <h1>${editing ? 'Edit device' : 'Add device'}</h1>

    <c:if test="${not empty errors}">
        <p class="alert-error">Some fields need fixing. See the messages below.</p>
    </c:if>

    <%-- Where the form is sent: /devices/new (create) or /devices/edit?id=N (update) --%>
    <c:choose>
        <c:when test="${editing}">
            <c:url var="formAction" value="/devices/edit"><c:param name="id" value="${deviceId}"/></c:url>
        </c:when>
        <c:otherwise>
            <c:url var="formAction" value="/devices/new"/>
        </c:otherwise>
    </c:choose>

    <form method="post" action="${formAction}" class="grid-form">

        <%-- Text, required --%>
        <div class="field">
            <label for="name">Name *</label>
            <input id="name" name="name" type="text" maxlength="100" required
                   value="<c:out value='${form.name}'/>" placeholder="core-sw-01">
            <c:if test="${not empty errors.name}"><div class="error"><c:out value="${errors.name}"/></div></c:if>
        </div>

        <%-- Choice list (enum) --%>
        <div class="field">
            <label for="deviceType">Type *</label>
            <select id="deviceType" name="deviceType" required>
                <option value="">Choose…</option>
                <c:forEach var="t" items="${deviceTypes}">
                    <%-- compare names as text: works even if the submitted value was invalid --%>
                    <option value="${t.name()}" <c:if test="${form.deviceType == t.name()}">selected</c:if>>${t.label}</option>
                </c:forEach>
            </select>
            <c:if test="${not empty errors.deviceType}"><div class="error"><c:out value="${errors.deviceType}"/></div></c:if>
        </div>

        <%-- IP address: plain text input (HTML has no IP type); the server validates IPv4/IPv6 --%>
        <div class="field">
            <label for="ipAddress">IP address *</label>
            <input id="ipAddress" name="ipAddress" type="text" maxlength="45" required class="mono"
                   value="<c:out value='${form.ipAddress}'/>" placeholder="192.168.1.10">
            <c:if test="${not empty errors.ipAddress}"><div class="error"><c:out value="${errors.ipAddress}"/></div></c:if>
        </div>

        <%-- MAC address: any common notation is accepted, stored as AA:BB:CC:DD:EE:FF --%>
        <div class="field">
            <label for="macAddress">MAC address *</label>
            <input id="macAddress" name="macAddress" type="text" maxlength="17" required class="mono"
                   value="<c:out value='${form.macAddress}'/>" placeholder="00:1A:2B:3C:4D:5E">
            <c:if test="${not empty errors.macAddress}"><div class="error"><c:out value="${errors.macAddress}"/></div></c:if>
        </div>

        <div class="field">
            <label for="status">Status *</label>
            <select id="status" name="status" required>
                <c:forEach var="s" items="${deviceStatuses}">
                    <option value="${s.name()}" <c:if test="${form.status == s.name()}">selected</c:if>>${s.label}</option>
                </c:forEach>
            </select>
            <c:if test="${not empty errors.status}"><div class="error"><c:out value="${errors.status}"/></div></c:if>
        </div>

        <%-- Number --%>
        <div class="field">
            <label for="portCount">Number of ports</label>
            <input id="portCount" name="portCount" type="number" min="0" max="4096" step="1"
                   value="<c:out value='${form.portCount}'/>" placeholder="24">
            <c:if test="${not empty errors.portCount}"><div class="error"><c:out value="${errors.portCount}"/></div></c:if>
        </div>

        <div class="field">
            <label for="vendor">Vendor</label>
            <input id="vendor" name="vendor" type="text" maxlength="100"
                   value="<c:out value='${form.vendor}'/>" placeholder="Cisco">
            <c:if test="${not empty errors.vendor}"><div class="error"><c:out value="${errors.vendor}"/></div></c:if>
        </div>

        <div class="field">
            <label for="serialNumber">Serial number</label>
            <input id="serialNumber" name="serialNumber" type="text" maxlength="60"
                   value="<c:out value='${form.serialNumber}'/>">
            <c:if test="${not empty errors.serialNumber}"><div class="error"><c:out value="${errors.serialNumber}"/></div></c:if>
        </div>

        <div class="field">
            <label for="location">Location</label>
            <input id="location" name="location" type="text" maxlength="100"
                   value="<c:out value='${form.location}'/>" placeholder="Building A, rack 2">
            <c:if test="${not empty errors.location}"><div class="error"><c:out value="${errors.location}"/></div></c:if>
        </div>

        <%-- Dates: type="date" shows a calendar and sends yyyy-MM-dd --%>
        <div class="field">
            <label for="purchaseDate">Purchase date</label>
            <input id="purchaseDate" name="purchaseDate" type="date" value="<c:out value='${form.purchaseDate}'/>">
            <c:if test="${not empty errors.purchaseDate}"><div class="error"><c:out value="${errors.purchaseDate}"/></div></c:if>
        </div>

        <div class="field">
            <label for="warrantyExpiry">Warranty until</label>
            <input id="warrantyExpiry" name="warrantyExpiry" type="date" value="<c:out value='${form.warrantyExpiry}'/>">
            <c:if test="${not empty errors.warrantyExpiry}"><div class="error"><c:out value="${errors.warrantyExpiry}"/></div></c:if>
        </div>

        <%-- Email --%>
        <div class="field">
            <label for="contactEmail">Contact email</label>
            <input id="contactEmail" name="contactEmail" type="email" maxlength="120"
                   value="<c:out value='${form.contactEmail}'/>" placeholder="it-team@company.dz">
            <c:if test="${not empty errors.contactEmail}"><div class="error"><c:out value="${errors.contactEmail}"/></div></c:if>
        </div>

        <%-- Long text --%>
        <div class="field full">
            <label for="notes">Notes</label>
            <textarea id="notes" name="notes" rows="4" maxlength="2000"><c:out value="${form.notes}"/></textarea>
            <c:if test="${not empty errors.notes}"><div class="error"><c:out value="${errors.notes}"/></div></c:if>
        </div>

        <div class="field full">
            <button type="submit">${editing ? 'Save changes' : 'Add device'}</button>
        </div>
    </form>
</main>
</body>
</html>
