<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Ошибка ${statusCode} | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/error.css">
</head>
<body>
<div class="error-container">
  <div class="error-content">
    <div class="error-icon">
      <c:choose>
        <c:when test="${statusCode == 404}">🔍</c:when>
        <c:when test="${statusCode == 500}">⚙️</c:when>
        <c:when test="${statusCode == 403}">🚫</c:when>
        <c:when test="${statusCode == 405}">🚫</c:when>
        <c:otherwise>❌</c:otherwise>
      </c:choose>
    </div>

    <h1 class="error-title">Ошибка ${statusCode}</h1>

    <div class="error-message">
      <c:choose>
        <c:when test="${statusCode == 404}">
          <p>Страница не найдена</p>
          <p>Возможно, вы перешли по устаревшей ссылке или страница была перемещена</p>
        </c:when>
        <c:when test="${statusCode == 500}">
          <p>Сервер не смог обработать ваш запрос</p>
          <p>Попробуйте обновить страницу или вернуться позже</p>
        </c:when>
        <c:when test="${statusCode == 405}">
          <p>Метод запроса не поддерживается сервером для данного ресурса</p>
          <p>Попробуйте обновить страницу или вернуться позже</p>
        </c:when>
        <c:when test="${statusCode == 403}">
          <p>Доступ запрещен</p>
          <p>У вас нет прав для просмотра этой страницы</p>
        </c:when>
        <c:otherwise>
          <p>Произошла непредвиденная ошибка</p>
          <p>Попробуйте повторить действие позже</p>
        </c:otherwise>
      </c:choose>
    </div>

    <c:if test="${not empty errorMessage}">
      <div class="error-details">
        <p><strong>Подробности:</strong> ${errorMessage}</p>
      </div>
    </c:if>

    <div class="error-actions">
      <a href="${pageContext.request.contextPath}/home" class="btn-primary">На главную</a>
      <a href="javascript:history.back()" class="btn-secondary">Назад</a>
      <c:if test="${statusCode == 500}">
        <button onclick="location.reload()" class="btn-outline">Обновить страницу</button>
      </c:if>
    </div>
  </div>
</div>
</body>
</html>