<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle"   value="Catálogo de Libros – UNTEC" scope="request" />
<c:set var="currentPage" value="libros"                     scope="request" />

<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="page-header">
    <h2>📖 Catálogo de Libros</h2>
    <p class="page-subtitle">
        <c:out value="${fn:length(libros)}" default="0" /> libro(s) encontrado(s)
        <c:if test="${not empty busqueda}">
            para "<strong><c:out value='${busqueda}'/></strong>"
        </c:if>
    </p>
</div>

<!-- Barra de búsqueda -->
<div class="toolbar">
    <form action="${pageContext.request.contextPath}/libros" method="get" class="search-form">
        <input type="hidden" name="accion" value="buscar">
        <input type="text" name="q" placeholder="Buscar por título o autor…"
               value="<c:out value='${busqueda}'/>" class="search-input">
        <button type="submit" class="btn btn-secondary">Buscar</button>
        <c:if test="${not empty busqueda}">
            <a href="${pageContext.request.contextPath}/libros" class="btn btn-ghost">Limpiar</a>
        </c:if>
    </form>

    <%-- Formulario alta de libro: solo visible para ADMIN --%>
    <c:if test="${usuarioLogueado.admin}">
        <button onclick="toggleFormAgregar()" class="btn btn-primary">+ Agregar libro</button>
    </c:if>
</div>

<%-- Formulario para agregar libro (oculto por defecto) --%>
<c:if test="${usuarioLogueado.admin}">
<div id="form-agregar" class="form-panel" style="display:none">
    <h3>Nuevo libro</h3>
    <form action="${pageContext.request.contextPath}/libros" method="post">
        <input type="hidden" name="accion" value="agregar">
        <div class="form-row">
            <div class="form-group">
                <label>Título *</label>
                <input type="text" name="titulo" required maxlength="200">
            </div>
            <div class="form-group">
                <label>Autor *</label>
                <input type="text" name="autor" required maxlength="150">
            </div>
        </div>
        <div class="form-row">
            <div class="form-group">
                <label>ISBN</label>
                <input type="text" name="isbn" maxlength="20">
            </div>
            <div class="form-group">
                <label>Categoría</label>
                <input type="text" name="categoria" maxlength="80">
            </div>
            <div class="form-group">
                <label>Año</label>
                <input type="number" name="anio" min="1900" max="2099" value="2024">
            </div>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Guardar</button>
            <button type="button" onclick="toggleFormAgregar()" class="btn btn-ghost">Cancelar</button>
        </div>
    </form>
</div>
</c:if>

<!-- Tabla de libros con c:forEach -->
<c:choose>
    <c:when test="${empty libros}">
        <div class="empty-state">
            <p>📭 No se encontraron libros.</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-wrapper">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Título</th>
                        <th>Autor</th>
                        <th>Categoría</th>
                        <th>Año</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="libro" items="${libros}" varStatus="s">
                        <tr class="${s.index % 2 == 0 ? 'row-par' : 'row-impar'}">
                            <td><c:out value="${libro.id}" /></td>
                            <td class="td-titulo"><c:out value="${libro.titulo}" /></td>
                            <td><c:out value="${libro.autor}" /></td>
                            <td>
                                <span class="badge badge-categoria">
                                    <c:out value="${libro.categoria}" />
                                </span>
                            </td>
                            <td><c:out value="${libro.anioPublicacion}" /></td>
                            <td>
                                <c:choose>
                                    <c:when test="${libro.disponible}">
                                        <span class="badge badge-disponible">Disponible</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-prestado">Prestado</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="td-actions">
                                <%-- Botón prestar: estudiante y libro disponible --%>
                                <c:if test="${libro.disponible and not usuarioLogueado.admin}">
                                    <form action="${pageContext.request.contextPath}/prestamos"
                                          method="post" style="display:inline">
                                        <input type="hidden" name="accion"  value="prestar">
                                        <input type="hidden" name="libroId" value="${libro.id}">
                                        <button type="submit" class="btn btn-sm btn-primary"
                                                onclick="return confirm('¿Solicitar préstamo de este libro?')">
                                            Pedir prestado
                                        </button>
                                    </form>
                                </c:if>

                                <%-- Botón eliminar: solo ADMIN --%>
                                <c:if test="${usuarioLogueado.admin}">
                                    <form action="${pageContext.request.contextPath}/libros"
                                          method="post" style="display:inline">
                                        <input type="hidden" name="accion" value="eliminar">
                                        <input type="hidden" name="id"     value="${libro.id}">
                                        <button type="submit" class="btn btn-sm btn-danger"
                                                onclick="return confirm('¿Eliminar este libro?')">
                                            Eliminar
                                        </button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<script>
function toggleFormAgregar() {
    const f = document.getElementById('form-agregar');
    f.style.display = (f.style.display === 'none') ? 'block' : 'none';
}
</script>

<%@ include file="/WEB-INF/views/footer.jsp" %>
