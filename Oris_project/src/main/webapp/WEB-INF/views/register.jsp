<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Регистрация — EGE Helper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>

<div class="auth-container">
  <div class="auth-card">
    <h1>Регистрация</h1>

    <c:if test="${not empty error}">
      <div class="error-messages">
        <div class="error-message">${error}</div>
      </div>
    </c:if>

    <c:if test="${not empty errors}">
      <div class="error-messages">
        <c:forEach var="error" items="${errors}">
          <div class="error-message">
            <c:out value="${error}" />
          </div>
        </c:forEach>
      </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="post" class="auth-form">
      <div class="form-group">
        <label for="email">Email:</label>
        <input type="email" id="email" name="email" value="${param.email}" required
               placeholder="Введите ваш email">
      </div>

      <div class="form-group">
        <label for="password">Пароль:</label>
        <input type="password" id="password" name="password" required
               placeholder="Пароль (минимум 6 символов)" minlength="6">
      </div>

      <div class="form-group">
        <label for="confirmPassword">Подтвердите пароль:</label>
        <input type="password" id="confirmPassword" name="confirmPassword" required
               placeholder="Повторите пароль">
      </div>

      <div class="form-group">
        <label for="nickname">Никнейм:</label>
        <input type="text" id="nickname" name="nickname" value="${param.nickname}" required
               placeholder="Введите ваш никнейм">
      </div>

      <button type="submit" class="btn-primary">Зарегистрироваться</button>
    </form>

    <div class="auth-links">
      <p>Уже есть аккаунт? <a href="${pageContext.request.contextPath}/login">Войти</a></p>
      <p><a href="${pageContext.request.contextPath}/main">Вернуться на главную</a></p>
    </div>
  </div>
</div>

</body>
</html>