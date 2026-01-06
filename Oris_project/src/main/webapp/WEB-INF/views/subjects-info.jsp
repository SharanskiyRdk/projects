<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Предметы | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/subjects-info.css">
</head>
<body>

<div class="page-container">
  <h1 class="page-title">📚 Предметы для подготовки</h1>

  <div class="subjects-grid">
    <!-- Математика -->
    <div class="subject-card">
      <div class="subject-icon">📐</div>
      <h3>Математика</h3>
      <p><strong>Профильный уровень ЕГЭ</strong></p>
      <p>Подготовка к заданиям повышенной сложности с подробными решениями.</p>

      <div class="subject-stats">
        <strong>📊 Статистика:</strong><br>
        • 19 заданий в ЕГЭ<br>
        • 32 первичных баллов<br>
        • 3 часа 55 минут на выполнение
      </div>

      <strong>🎯 Основные темы:</strong>
      <ul class="task-list">
        <li>Алгебра и начала анализа</li>
        <li>Геометрия</li>
        <li>Уравнения и неравенства</li>
        <li>Теория вероятностей</li>
        <li>Экономические задачи</li>
      </ul>
    </div>

    <!-- Информатика -->
    <div class="subject-card">
      <div class="subject-icon">💻</div>
      <h3>Информатика</h3>
      <p><strong>Современные технологии</strong></p>
      <p>Изучение программирования, алгоритмов и компьютерных наук.</p>

      <div class="subject-stats">
        <strong>📊 Статистика:</strong><br>
        • 27 заданий в ЕГЭ<br>
        • 29 первичных баллов<br>
        • 3 часа 55 минут на выполнение
      </div>

      <strong>🎯 Основные темы:</strong>
      <ul class="task-list">
        <li>Программирование (Python/Pascal)</li>
        <li>Алгоритмы и структуры данных</li>
        <li>Логические выражения</li>
      </ul>
    </div>
    <div class="subject-card">
      <div class="subject-icon">📚</div>
      <h3>Русский язык</h3>
      <p><strong>Обязательный экзамен</strong></p>
      <p>Подготовка к тестовой части и написанию сочинения.</p>

      <div class="subject-stats">
        <strong>📊 Статистика:</strong><br>
        • 27 заданий в ЕГЭ<br>
        • 50 первичных баллов<br>
        • 3 часа 55 минут на выполнение
      </div>

      <strong>🎯 Основные темы:</strong>
      <ul class="task-list">
        <li>Орфография и пунктуация</li>
        <li>Лексические нормы</li>
        <li>Синтаксис и морфология</li>
        <li>Анализ текста</li>
        <li>Сочинение (задание 27)</li>
      </ul>
    </div>
  </div>

  <div class="subject-card">
    <h3>🎓 Советы по подготовке</h3>
    <ul class="task-list">
      <li>📅 <strong>Регулярность:</strong> Занимайтесь ежедневно по 1-2 часа (или больше)</li>
      <li>📝 <strong>Практика:</strong> Решайте как можно больше заданий</li>
      <li>⏱️ <strong>Время:</strong> Учитесь укладываться в отведенное время</li>
      <li>🔍 <strong>Анализ:</strong> Разбирайте ошибки и слабые места</li>
      <li>💪 <strong>Системность:</strong> Составьте план подготовки и старайтесь следовать ему</li>
    </ul>
  </div>

  <a href="${pageContext.request.contextPath}/" class="back-btn">← На главную</a>
</div>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>