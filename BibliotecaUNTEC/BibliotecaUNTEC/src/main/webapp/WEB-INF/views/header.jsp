<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'Biblioteca Digital UNTEC'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>

<nav class="navbar">
    <div class="nav-brand">
        <span class="nav-logo">📚</span>
        <span class="nav-title">Biblioteca UNTEC</span>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/libros"
           class="${currentPage eq 'libros' ? 'active' : ''}">Catálogo</a>
        <a href="${pageContext.request.contextPath}/prestamos"
           class="${currentPage eq 'prestamos' ? 'active' : ''}">Préstamos</a>
    </div>
    <div class="nav-user">
        <span class="user-badge ${usuarioLogueado.admin ? 'badge-admin' : 'badge-estudiante'}">
            <c:out value="${usuarioLogueado.rol}" />
        </span>
        <span><c:out value="${usuarioLogueado.nombre}" /></span>
        <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Salir</a>
    </div>
</nav>

<main class="main-content">

<%-- Mensajes flash de sesión --%>
<c:if test="${not empty sessionScope.mensaje}">
    <div class="alert alert-success">
        <c:out value="${sessionScope.mensaje}" />
    </div>
    <c:remove var="mensaje" scope="session" />
</c:if>

<c:if test="${not empty sessionScope.error}">
    <div class="alert alert-error">
        <c:out value="${sessionScope.error}" />
    </div>
    <c:remove var="error" scope="session" />
</c:if>
