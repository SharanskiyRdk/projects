<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>EgeHelper - Подготовка к ЕГЭ</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<!-- Навигация -->
<nav class="navbar">
    <div class="logo">
        <a href="${pageContext.request.contextPath}/main">EgeHelper</a>
    </div>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/trainer">Тренажёр</a></li>
        <li><a href="${pageContext.request.contextPath}/video">Видеоуроки</a></li>
    </ul>
    <div class="nav-auth">
        <div class="user-info">
            <span class="user-email-display">${sessionScope.user.email}</span>
            <a href="${pageContext.request.contextPath}/logout" class="btn-login">Выйти</a>
        </div>
    </div>
</nav>
<!-- Статистика пользователя -->
<c:if test="${not empty sessionScope.user}">
    <section class="user-stats">
        <div class="stats-container">
            <div class="stat-card completed-tasks">
                <div class="stat-icon">📝</div>
                <div class="stat-content">
                    <div class="stat-number">
                        <c:choose>
                            <c:when test="${not empty progressStats and not empty progressStats.attempted}">
                                ${progressStats.attempted}
                            </c:when>
                            <c:otherwise>0</c:otherwise>
                        </c:choose>
                    </div>
                    <div class="stat-label">Выполнено</div>
                    <div class="stat-subtitle">заданий</div>
                </div>
            </div>

            <div class="stat-card correct-answers">
                <div class="stat-icon">✅</div>
                <div class="stat-content">
                    <div class="stat-number">
                        <c:choose>
                            <c:when test="${not empty progressStats and not empty progressStats.correct}">
                                ${progressStats.correct}
                            </c:when>
                            <c:otherwise>0</c:otherwise>
                        </c:choose>
                    </div>
                    <div class="stat-label">Правильных</div>
                    <div class="stat-subtitle">ответов</div>
                </div>
            </div>

            <div class="stat-card profile-link">
                <a href="${pageContext.request.contextPath}/profile" class="profile-link-btn">
                    <div class="stat-icon">📊</div>
                    <div class="stat-content">
                        <div class="stat-number">-></div>
                        <div class="stat-label">Мой профиль</div>
                        <div class="stat-subtitle">подробнее</div>
                    </div>
                </a>
            </div>
        </div>
    </section>
</c:if>

<main>
    <div class="intro">
        <h1>Готовься к ЕГЭ эффективно</h1>
        <p>Персональный помощник для подготовки к экзаменам с умной системой подбора заданий и видеоуроками</p>
    </div>

    <div class="features">
        <!-- Карточка тренажёра -->
        <div class="feature-card">
            <div class="feature-icon">🎯</div>
            <h3>Тренажёр заданий</h3>
            <p>Решайте задания по выбранным предметам с автоматической проверкой и подробными решениями</p>
            <a href="${pageContext.request.contextPath}/trainer" class="feature-btn">Начать тренировку</a>
        </div>
        <div class="feature-card">
            <div class="feature-icon">📺</div>
            <h3>Видеоуроки</h3>
            <p>Смотрите обучающие видео по сложным темам и разбирайте решения с опытными преподавателями</p>
            <a href="${pageContext.request.contextPath}/video" class="feature-btn">Смотреть видео</a>
        </div>

        <!-- Карточка вариантов -->
        <div class="feature-card">
            <div class="feature-icon">📝</div>
            <h3>Варианты ЕГЭ</h3>
            <p>Решайте полные варианты экзамена в условиях, приближенных к реальным</p>
            <a href="https://4ege.ru/novosti-ege/75349-demoversii-ege-2026-v2.html" class="feature-btn">Решить вариант</a>
        </div>
    </div>
    <section class="quick-access">
        <h2>🚀 Быстрый доступ</h2>
        <div class="subject-cards">
            <a href="${pageContext.request.contextPath}/trainer?subject=math" class="subject-card math">
                <span class="subject-icon">∫</span>
                <span class="subject-name">Математика</span>
                <span class="subject-desc">Профильный уровень</span>
            </a>
            <a href="${pageContext.request.contextPath}/trainer?subject=informatics" class="subject-card informatics">
                <span class="subject-icon">{ }</span>
                <span class="subject-name">Информатика</span>
                <span class="subject-desc">Программирование</span>
            </a>
            <a href="${pageContext.request.contextPath}/trainer?subject=russian" class="subject-card russian">
                <span class="subject-icon">А</span>
                <span class="subject-name">Русский язык</span>
                <span class="subject-desc">Теория и практика</span>
            </a>
            <a href="${pageContext.request.contextPath}/subjects" class="subject-card all-subjects">
                <span class="subject-icon">📚</span>
                <span class="subject-name">Все предметы</span>
                <span class="subject-desc">Полный список</span>
            </a>
        </div>
    </section>
</main>

<footer class="footer">
    <div class="footer-content">
        <p>&copy; 2025 EgeHelper. Помощь в подготовке к ЕГЭ</p>
        <div class="footer-links">
            <a href="${pageContext.request.contextPath}/about">О проекте</a>
            <a href="${pageContext.request.contextPath}/contacts">Контакты</a>
        </div>
    </div>
</footer>

</body>
</html>