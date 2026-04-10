<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Biblioteca Digital UNTEC – Ingresar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="login-page">

<div class="login-container">
    <div class="login-card">
        <div class="login-header">
            <div class="logo-icon">📚</div>
            <h1>Biblioteca Digital</h1>
            <p class="subtitle">Universidad UNTEC</p>
        </div>

        <%-- Mensaje de error con JSTL c:if --%>
        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <c:out value="${error}" />
            </div>
        </c:if>

        <c:if test="${param.error eq 'sesion'}">
            <div class="alert alert-warning">
                Tu sesión expiró. Por favor vuelve a iniciar sesión.
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" novalidate>
            <div class="form-group">
                <label for="email">Correo electrónico</label>
                <input type="email" id="email" name="email"
                       placeholder="usuario@untec.cl"
                       value="<c:out value='${param.email}'/>"
                       required autofocus>
            </div>

            <div class="form-group">
                <label for="password">Contraseña</label>
                <input type="password" id="password" name="password"
                       placeholder="••••••••" required>
            </div>

            <button type="submit" class="btn btn-primary btn-block">
                Ingresar al sistema
            </button>
        </form>

        <div class="login-hint">
            <p><strong>Cuentas de ejemplo:</strong></p>
            <p>Admin: admin@untec.cl / admin123</p>
            <p>Estudiante: maria@untec.cl / estudiante123</p>
        </div>
    </div>
</div>

</body>
</html>
