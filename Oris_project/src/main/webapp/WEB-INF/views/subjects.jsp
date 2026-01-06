<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Выбор предмета — EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/subjects.css">
</head>
<body>

<div class="subject-selection-page">
  <div class="decoration decoration-1"></div>
  <div class="decoration decoration-2"></div>

  <a href="${pageContext.request.contextPath}/main" class="back-btn">На главную</a>

  <div class="subjects-card">
    <h1 class="page-title">Выберите предмет</h1>
    <p class="page-subtitle">Начните подготовку к ЕГЭ с выбора предмета для тренировки</p>

    <a href="${pageContext.request.contextPath}/trainer?subject=math" class="subject-btn">
      <span class="subject-icon">📐</span>
      <div class="subject-text">
        Математика профильная
        <div class="subject-desc">19 заданий • 3 часа 55 минут • 32 балла</div>
      </div>
    </a>

    <a href="${pageContext.request.contextPath}/trainer?subject=russian" class="subject-btn">
      <span class="subject-icon">📚</span>
      <div class="subject-text">
        Русский язык
        <div class="subject-desc">27 заданий • 3 часа 55 минут • 50 баллов</div>
      </div>
    </a>

    <a href="${pageContext.request.contextPath}/trainer?subject=informatics" class="subject-btn">
      <span class="subject-icon">💻</span>
      <div class="subject-text">
        Информатика
        <div class="subject-desc">27 заданий • 3 часа 55 мин • 29 баллов</div>
      </div>
    </a>
  </div>
</div>
</body>
</html>
