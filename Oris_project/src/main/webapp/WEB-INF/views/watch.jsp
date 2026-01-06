<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>${video.title} | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/watch.css">

</head>
<body>

<jsp:include page="/WEB-INF/views/include/header.jsp"/>

<main class="watch-page">
  <div class="video-info">
    <h2>${video.title}</h2>
    <div class="video-meta">
      <strong>Предмет:</strong>
      <c:choose>
        <c:when test="${video.subject == 'math'}">📐 Математика</c:when>
        <c:when test="${video.subject == 'russian'}">📚 Русский язык</c:when>
        <c:when test="${video.subject == 'informatics'}">💻 Информатика</c:when>
        <c:otherwise>${video.subject}</c:otherwise>
      </c:choose>
      | <strong>Тема:</strong> ${video.topic}
    </div>
    <c:if test="${not empty video.description}">
      <div class="video-description">
          ${video.description}
      </div>
    </c:if>
  </div>

  <c:choose>
    <c:when test="${not empty video.videoUrl && video.videoUrl.contains('youtube.com/embed')}">
      <div class="video-player">
        <iframe
                src="${video.videoUrl}"
                title="${video.title}"
                frameborder="0"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                allowfullscreen>
        </iframe>
      </div>
    </c:when>
    <c:when test="${not empty video.videoUrl}">
      <div class="video-error">
        <h3>⚠️ Видео недоступно для встраивания</h3>
        <p>Данное видео нельзя просмотреть непосредственно на сайте.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="video-error">
        <h3>❌ Видео недоступно</h3>
        <p>Ссылка на видео не указана или повреждена.</p>
      </div>
    </c:otherwise>
  </c:choose>

  <!-- Уведомление о Яндекс.Диске -->
  <c:if test="${video.hasYandexDisk()}">
    <div class="yandex-notice">
      <h4>📁 Доступна облачная версия</h4>
      <p>Это видео также доступно на Яндекс.Диске - стабильное воспроизведение без рекламы и ограничений.</p>
    </div>
  </c:if>

  <div class="video-actions">
    <a href="${pageContext.request.contextPath}/video" class="btn-back">← Вернуться к видеоурокам</a>

    <!-- Кнопка Яндекс.Диск (если есть ссылка) -->
    <c:if test="${video.hasYandexDisk()}">
      <a href="${video.yandexDiskUrl}" target="_blank" class="btn-yandex">
        📁 Смотреть на Яндекс.Диске
      </a>
    </c:if>

    <!-- Кнопка YouTube -->
    <c:if test="${not empty video.videoUrl}">
      <c:choose>
        <c:when test="${video.videoUrl.contains('youtube.com/embed')}">
          <c:set var="youtubeUrl" value="${video.videoUrl.replace('embed/', 'watch?v=')}" />
          <a href="${youtubeUrl}" target="_blank" class="btn-youtube">📺 Открыть на YouTube</a>
        </c:when>
        <c:otherwise>
          <a href="${video.videoUrl}" target="_blank" class="btn-youtube">🌐 Перейти к ресурсу</a>
        </c:otherwise>
      </c:choose>
    </c:if>
  </div>
</main>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>

</body>
</html>