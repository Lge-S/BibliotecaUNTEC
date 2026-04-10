<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle"   value="Préstamos – UNTEC" scope="request" />
<c:set var="currentPage" value="prestamos"         scope="request" />

<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="page-header">
    <h2>🔖 Préstamos</h2>
    <p class="page-subtitle">
        <c:choose>
            <c:when test="${usuarioLogueado.admin}">Todos los préstamos registrados</c:when>
            <c:otherwise>Mis préstamos activos</c:otherwise>
        </c:choose>
    </p>
</div>

<div class="toolbar">
    <a href="${pageContext.request.contextPath}/libros" class="btn btn-secondary">
        ← Ver catálogo
    </a>
</div>

<c:choose>
    <c:when test="${empty prestamos}">
        <div class="empty-state">
            <p>📭 No hay préstamos registrados.</p>
            <a href="${pageContext.request.contextPath}/libros" class="btn btn-primary">
                Explorar catálogo
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-wrapper">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Libro</th>
                        <c:if test="${usuarioLogueado.admin}"><th>Usuario</th></c:if>
                        <th>Fecha préstamo</th>
                        <th>Devolución esperada</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${prestamos}" varStatus="s">
                        <tr class="${s.index % 2 == 0 ? 'row-par' : 'row-impar'}">
                            <td><c:out value="${p.id}" /></td>
                            <td class="td-titulo"><c:out value="${p.tituloLibro}" /></td>
                            <c:if test="${usuarioLogueado.admin}">
                                <td><c:out value="${p.nombreUsuario}" /></td>
                            </c:if>
                            <td><c:out value="${p.fechaPrestamo}" /></td>
                            <td><c:out value="${p.fechaDevolucion}" /></td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.estado eq 'ACTIVO'}">
                                        <span class="badge badge-activo">Activo</span>
                                    </c:when>
                                    <c:when test="${p.estado eq 'DEVUELTO'}">
                                        <span class="badge badge-devuelto">Devuelto</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-vencido">Vencido</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="td-actions">
                                <c:if test="${p.estado eq 'ACTIVO'}">
                                    <form action="${pageContext.request.contextPath}/prestamos"
                                          method="post" style="display:inline">
                                        <input type="hidden" name="accion"     value="devolver">
                                        <input type="hidden" name="prestamoId" value="${p.id}">
                                        <button type="submit" class="btn btn-sm btn-success"
                                                onclick="return confirm('¿Confirmar devolución?')">
                                            Devolver
                                        </button>
                                    </form>
                                </c:if>
                                <c:if test="${p.estado eq 'DEVUELTO'}">
                                    <span class="text-muted">— devuelto <c:out value="${p.fechaDevuelta}"/></span>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/footer.jsp" %>
