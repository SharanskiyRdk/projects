<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>О проекте | EgeHelper</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/about.css">
</head>
<body>

<div class="page-container">
    <div class="page-content">
        <h1 class="page-title">О проекте EgeHelper</h1>

        <!-- Информация об авторизации -->
        <c:if test="${not empty sessionScope.user}">
            <div class="user-info">
                ✅ Вы авторизованы как: <strong>${sessionScope.user.nickname}</strong>
            </div>
        </c:if>

        <p><strong>EgeHelper</strong> - это современная образовательная платформа, созданная для помощи школьникам в подготовке к ЕГЭ.</p>

        <h3>🎯 Наша миссия</h3>
        <p>Сделать подготовку к экзаменам доступной, эффективной и интересной для каждого ученика.</p>

        <h3>✨ Основные возможности</h3>
        <ul class="features-list">
            <li>📚 Тренажёр заданий с автоматической проверкой</li>
            <li>🎥 Видеоуроки по сложным темам</li>
            <li>🎯 Персональные рекомендации</li>
        </ul>

        <c:choose>
            <%-- Если пользователь авторизован - ведем на /main --%>
            <c:when test="${not empty sessionScope.user}">
                <a href="${pageContext.request.contextPath}/main" class="back-btn">← На главную</a>
            </c:when>
            <%-- Если есть параметр from=main - ведем на /main --%>
            <c:when test="${not empty param.from && param.from == 'main'}">
                <a href="${pageContext.request.contextPath}/main" class="back-btn">← На главную</a>
            </c:when>
            <%-- Если пришли с главной (по Referer) - ведем на /main --%>
            <c:when test="${not empty header.referer && header.referer.contains('main')}">
                <a href="${pageContext.request.contextPath}/main" class="back-btn">← На главную</a>
            </c:when>
            <%-- Во всех остальных случаях - ведем на корень / --%>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/" class="back-btn">← На главную</a>
            </c:otherwise>
        </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>