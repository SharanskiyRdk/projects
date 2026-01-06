<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Подготовка к ЕГЭ — Главная</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<!-- Навигация -->
<nav class="navbar">
    <div class="logo">
        <a href="${pageContext.request.contextPath}/">EgeHelper</a>
    </div>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/about">О сайте</a></li>
        <li><a href="${pageContext.request.contextPath}/subjects-info">Предметы</a></li>
    </ul>
    <div class="nav-auth">
        <a href="${pageContext.request.contextPath}/login" class="btn-login">Войти</a>
    </div>
</nav>

<main class="welcome">
    <section class="intro">
        <h1>Добро пожаловать!</h1>
        <p>
            Это бесплатная платформа для подготовки к ЕГЭ.
            Здесь собраны материалы по информатике, русскому языку
            и математике (профильной).
        </p>
    </section>

    <section class="features">
        <div class="feature-card">
            <h3>Платформа</h3>
            <p>Все в одном месте</p>
        </div>
        <div class="feature-card">
            <h3>Видео-уроки</h3>
            <p>Полезные видео для подготовки</p>
        </div>
        <div class="feature-card">
            <h3>Тренажёр</h3>
            <p>Сборник задач из открытого банка ФИПИ</p>
        </div>
    </section>
</main>

<footer class="footer">
    <p>© 2025 EgeHelper | Бесплатная подготовка к ЕГЭ</p>
</footer>
</body>
</html>