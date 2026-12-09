<%-- src/main/webapp/WEB-INF/views/devices/list.jsp --%>
<%--
  The device list: search box, filters, one table row per device, pagination.
  Data put on the request by DeviceServlet.showList():
    filter          DeviceFilter  what the user searched (to refill the search form)
    result          PageResult    result.items = the devices of this page, plus page numbers
    deviceTypes     DeviceType[]  values for the "type" dropdown
    deviceStatuses  DeviceStatus[]
    info            String        optional message after a redirect ("Device deleted.")
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>netdex · Devices</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/netdex.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<main class="wide">
    <div class="title-row">
        <h1>Devices</h1>
        <a class="button" href="${pageContext.request.contextPath}/devices/new">Add device</a>
    </div>

    <c:if test="${not empty info}">
        <p class="success"><c:out value="${info}"/></p>
    </c:if>

    <%-- Search form: method GET, so the search ends up in the URL (it can be bookmarked or shared,
         and the Back button works). It never changes data, so GET is the right method. --%>
    <form class="filters" method="get" action="${pageContext.request.contextPath}/devices">
        <input name="q" value="<c:out value='${filter.query}'/>" placeholder="Search name, IP, MAC, location, vendor, serial">
        <select name="type">
            <option value="">All types</option>
            <c:forEach var="t" items="${deviceTypes}">
                <%-- t.name() = the enum constant (sent in the URL), t.label = the text shown --%>
                <option value="${t.name()}" <c:if test="${filter.type == t}">selected</c:if>>${t.label}</option>
            </c:forEach>
        </select>
        <select name="status">
            <option value="">All statuses</option>
            <c:forEach var="s" items="${deviceStatuses}">
                <option value="${s.name()}" <c:if test="${filter.status == s}">selected</c:if>>${s.label}</option>
            </c:forEach>
        </select>
        <button type="submit" class="inline">Search</button>
        <c:if test="${filter.active}">
            <a href="${pageContext.request.contextPath}/devices">Clear</a>
        </c:if>
    </form>

    <c:choose>
        <%-- No device matches: one friendly line instead of an empty table --%>
        <c:when test="${empty result.items}">
            <p class="empty">
                <c:choose>
                    <c:when test="${filter.active}">No device matches this search.</c:when>
                    <c:otherwise>No devices yet. <a href="${pageContext.request.contextPath}/devices/new">Add the first one</a>.</c:otherwise>
                </c:choose>
            </p>
        </c:when>

        <c:otherwise>
            <table class="data">
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Type</th>
                    <th>IP address</th>
                    <th>MAC address</th>
                    <th>Location</th>
                    <th>Status</th>
                </tr>
                </thead>
                <tbody>
                <%-- c:forEach repeats the row for each Device of the page --%>
                <c:forEach var="d" items="${result.items}">
                    <tr>
                        <td>
                            <c:url var="viewUrl" value="/devices/view"><c:param name="id" value="${d.id}"/></c:url>
                            <a href="${viewUrl}"><c:out value="${d.name}"/></a>
                        </td>
                        <td>${d.deviceType.label}</td>
                        <td class="mono"><c:out value="${d.ipAddress}"/></td>
                        <td class="mono"><c:out value="${d.macAddress}"/></td>
                        <td><c:out value="${d.location}"/></td>
                        <td><span class="badge badge-${d.status}">${d.status.label}</span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <%-- Pagination. c:url builds each link and c:param URL-encodes the values,
                 so a search with spaces or symbols stays correct. The search and filters
                 are repeated in every link so changing page keeps them. --%>
            <div class="pager">
                <span>Showing ${result.firstItemNumber}–${result.lastItemNumber} of ${result.totalItems}</span>
                <span class="pager-links">
                    <c:if test="${result.hasPrevious}">
                        <c:url var="prevUrl" value="/devices">
                            <c:param name="q" value="${filter.query}"/>
                            <c:param name="type" value="${filter.type == null ? '' : filter.type.name()}"/>
                            <c:param name="status" value="${filter.status == null ? '' : filter.status.name()}"/>
                            <c:param name="page" value="${result.page - 1}"/>
                        </c:url>
                        <a href="${prevUrl}">&larr; Previous</a>
                    </c:if>
                    <span>Page ${result.page} of ${result.totalPages}</span>
                    <c:if test="${result.hasNext}">
                        <c:url var="nextUrl" value="/devices">
                            <c:param name="q" value="${filter.query}"/>
                            <c:param name="type" value="${filter.type == null ? '' : filter.type.name()}"/>
                            <c:param name="status" value="${filter.status == null ? '' : filter.status.name()}"/>
                            <c:param name="page" value="${result.page + 1}"/>
                        </c:url>
                        <a href="${nextUrl}">Next &rarr;</a>
                    </c:if>
                </span>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
