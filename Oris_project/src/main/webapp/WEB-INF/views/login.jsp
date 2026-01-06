<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вход | EgeHelper</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>

<div class="auth-container">
    <div class="auth-card">
        <h1>Вход в EgeHelper</h1>

        <!-- Сообщения об ошибках -->
        <c:if test="${not empty errors}">
            <div class="error-messages">
                <c:forEach var="error" items="${errors}">
                    <div class="error-message">
                        <!-- Используем message вместо defaultMessage -->
                        <c:choose>
                            <c:when test="${not empty error.message}">
                                <c:if test="${not empty error.field}">
                                    <strong>${error.field}:</strong>
                                </c:if>
                                ${error.message}
                            </c:when>
                            <c:otherwise>
                                ${error}
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <!-- Сообщения об успехе -->
        <c:if test="${not empty successMessage}">
            <div class="success-message">
                    ${successMessage}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" class="auth-form">
            <div class="form-group">
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" value="${param.email}" required
                       placeholder="Введите ваш email">
            </div>

            <div class="form-group">
                <label for="password">Пароль:</label>
                <input type="password" id="password" name="password" required
                       placeholder="Введите ваш пароль">
            </div>

            <button type="submit" class="btn-primary">Войти</button>
        </form>

        <div class="auth-links">
            <p>Нет аккаунта?
                <a href="${pageContext.request.contextPath}/register">Зарегистрироваться</a>
            </p>
            <p>
                <a href="${pageContext.request.contextPath}/home">Вернуться на главную</a>
            </p>
        </div>
    </div>
</div>

</body>
</html>