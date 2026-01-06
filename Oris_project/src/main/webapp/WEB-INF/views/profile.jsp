<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Мой профиль | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css">
</head>
<body>

<nav class="navbar">
  <div class="logo">
    <a href="${pageContext.request.contextPath}/main">EgeHelper</a>
  </div>
  <ul class="nav-links">
    <li><a href="${pageContext.request.contextPath}/trainer">Тренажёр</a></li>
    <li><a href="${pageContext.request.contextPath}/video">Видеоуроки</a></li>
  </ul>
  <div class="nav-auth">
    <c:choose>
      <c:when test="${not empty sessionScope.user}">
        <div class="user-profile">
          <span class="user-greeting">${user.email}</span>
          <div class="user-menu">
            <a href="${pageContext.request.contextPath}/profile" class="profile-link">👤 Профиль</a>
            <a href="${pageContext.request.contextPath}/logout" class="btn-logout">🚪 Выйти</a>
          </div>
        </div>
      </c:when>
      <c:otherwise>
        <div class="auth-buttons">
          <a href="${pageContext.request.contextPath}/login" class="btn-login">Войти</a>
          <a href="${pageContext.request.contextPath}/register" class="btn-register">Регистрация</a>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</nav>

<main class="profile-page">
  <div class="profile-container">
    <!-- Заголовок профиля -->
    <div class="profile-header">
      <div class="user-avatar">
        <div class="avatar-placeholder">
          ${fn:toUpperCase(fn:substring(user.email, 0, 1))}
        </div>
      </div>
      <div class="user-info">
        <h1>${user.email}</h1>
        <p class="user-email">${user.email}</p>
        <p class="member-since">Участник EgeHelper</p>
      </div>
    </div>

    <!-- Статистика пользователя -->
    <section class="user-stats">
      <h2>📊 Статистика</h2>
      <div class="stats-grid">
        <div class="stat-card">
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
            <div class="stat-label">Выполнено заданий</div>
            <div class="stat-subtitle">(все попытки)</div>
          </div>
        </div>
        <div class="stat-card">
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
            <div class="stat-label">Правильных ответов</div>
            <div class="stat-subtitle">
              из <c:out value="${progressStats.attempted != null ? progressStats.attempted : 0}" />
            </div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">🎯</div>
          <div class="stat-content">
            <div class="stat-number">
              <c:out value="${successRate != null ? successRate : 0}" />%
            </div>
            <div class="stat-label">Успешность</div>
            <div class="stat-subtitle">правильных ответов</div>
          </div>
        </div>
      </div>
    </section>

    <!-- Последние активности -->
    <section class="recent-activity">
      <h2>🕐 Последние завершенные задания</h2>
      <c:choose>
        <c:when test="${not empty recentProgress}">
          <div class="activity-list">
            <c:forEach var="progress" items="${recentProgress}">
              <div class="activity-item ${progress.isCorrect ? 'correct' : 'incorrect'}">
                <div class="activity-icon">
                  <c:choose>
                    <c:when test="${progress.isCorrect}">✅</c:when>
                    <c:otherwise>❌</c:otherwise>
                  </c:choose>
                </div>
                <div class="activity-content">
                  <div class="activity-title">
                    Задание #${progress.taskId}
                    <c:if test="${progress.score > 0}">
                      <span class="activity-score">+${progress.score} баллов</span>
                    </c:if>
                  </div>
                  <div class="activity-meta">
                    <c:if test="${not empty progress.completedAt}">
                      <span class="activity-time">
                        <!-- Безопасное отображение даты -->
                        ${fn:substring(progress.completedAt, 0, 16)}
                      </span>
                    </c:if>
                    <c:if test="${not empty progress.lastAttemptAt and empty progress.completedAt}">
                      <span class="activity-time">
                          ${fn:substring(progress.lastAttemptAt, 0, 16)}
                      </span>
                    </c:if>
                    <span class="activity-status ${progress.status}">
                      <c:choose>
                        <c:when test="${progress.status == 'completed'}">Завершено</c:when>
                        <c:otherwise>В процессе</c:otherwise>
                      </c:choose>
                    </span>
                  </div>
                  <c:if test="${not empty progress.userAnswer}">
                    <div class="activity-answer">
                      <strong>Ваш ответ:</strong> ${progress.userAnswer}
                    </div>
                  </c:if>
                </div>
              </div>
            </c:forEach>
          </div>
        </c:when>
        <c:otherwise>
          <div class="no-activity">
            <div class="no-activity-icon">📝</div>
            <h3>Пока нет завершенных заданий</h3>
            <p>Начните решать задания, чтобы отслеживать свой прогресс</p>
            <a href="${pageContext.request.contextPath}/trainer" class="btn-primary">Начать тренировку</a>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

    <!-- Быстрые действия -->
    <section class="quick-actions">
      <h2>🚀 Быстрые действия</h2>
      <div class="actions-grid">
        <a href="${pageContext.request.contextPath}/trainer" class="action-card">
          <div class="action-icon">🎯</div>
          <h3>Тренажёр</h3>
          <p>Продолжить тренировку</p>
        </a>
        <a href="${pageContext.request.contextPath}/video" class="action-card">
          <div class="action-icon">📺</div>
          <h3>Видеоуроки</h3>
          <p>Изучить новые темы</p>
        </a>
        <a href="${pageContext.request.contextPath}/main" class="action-card">
          <div class="action-icon">🏠</div>
          <h3>Главная</h3>
          <p>Вернуться на главную</p>
        </a>
      </div>
    </section>
  </div>
</main>

</body>
</html>