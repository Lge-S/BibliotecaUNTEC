<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Acceso denegado – Biblioteca UNTEC</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="login-page">
<div class="login-container">
    <div class="login-card" style="text-align:center">
        <div style="font-size:4rem; margin-bottom:1rem">🔒</div>
        <h2>Acceso denegado</h2>
        <p class="page-subtitle">No tienes permisos para realizar esta acción.</p>
        <br>
        <a href="${pageContext.request.contextPath}/libros" class="btn btn-primary">
            Volver al catálogo
        </a>
    </div>
</div>
</body>
</html>
