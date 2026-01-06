<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Результаты проверки</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/result.css">
  <style>
    .solution-section {
      margin-top: 15px;
      padding: 15px;
      background: #f8f9fa;
      border-radius: 8px;
      border-left: 4px solid #009de0;
    }

    .solution-toggle {
      background: #009de0;
      color: white;
      border: none;
      padding: 10px 15px;
      border-radius: 5px;
      cursor: pointer;
      font-size: 14px;
      transition: background 0.3s;
    }

    .solution-toggle:hover {
      background: #0077b8;
    }

    .solution-content {
      margin-top: 15px;
      padding: 15px;
      background: white;
      border-radius: 5px;
      border: 1px solid #e0e0e0;
      display: none;
    }

    .solution-text {
      line-height: 1.6;
      color: #333;
    }

    .solution-content h4 {
      margin-top: 0;
      color: #009de0;
      border-bottom: 2px solid #009de0;
      padding-bottom: 5px;
    }
  </style>
  <script>
    function toggleSolution(index) {
      const solution = document.getElementById('solution-' + index);
      const button = document.querySelector(`button[onclick="toggleSolution(${index})"]`);

      if (solution.style.display === 'none' || solution.style.display === '') {
        solution.style.display = 'block';
        button.textContent = '📝 Скрыть решение';
      } else {
        solution.style.display = 'none';
        button.textContent = '📝 Показать решение';
      }
    }
  </script>
</head>
<body>
<div class="result-container">
  <header class="result-header">
    <h1>📊 Результаты проверки</h1>
    <div class="score-summary">
      <div class="score-card">
        <div class="score-number">${correctCount}/${totalCount}</div>
        <div class="score-label">Правильных ответов</div>
      </div>
      <div class="percentage">
        <c:if test="${totalCount > 0}">
          <c:set var="percentage" value="${(correctCount/totalCount)*100}"/>
          ${percentage.intValue()}%
        </c:if>
      </div>
    </div>
  </header>

  <div class="results-list">
    <c:forEach var="entry" items="${results}" varStatus="status">
      <c:set var="task" value="${entry.key}" />
      <c:set var="isCorrect" value="${entry.value}" />

      <div class="result-item ${isCorrect ? 'correct' : 'incorrect'}">
        <div class="item-header">
          <div class="task-number">Задание ${status.index + 1}</div>
          <div class="result-status">
            <c:choose>
              <c:when test="${isCorrect}">
                <span class="status-correct">✅ Верно</span>
              </c:when>
              <c:otherwise>
                <span class="status-incorrect">❌ Неверно</span>
              </c:otherwise>
            </c:choose>
          </div>
        </div>

        <div class="task-content">${task.content}</div>

        <div class="answer-comparison">
          <div class="answer-row">
            <span class="answer-label">Ваш ответ:</span>
            <span class="user-answer">
              <c:choose>
                <c:when test="${not empty param['answer_' += task.id]}">
                  ${param['answer_' += task.id]}
                </c:when>
                <c:otherwise>
                  <em>Ответ не предоставлен</em>
                </c:otherwise>
              </c:choose>
            </span>
          </div>
          <div class="answer-row">
            <span class="answer-label">Правильный ответ:</span>
            <span class="correct-answer">${task.correctAnswer}</span>
          </div>
        </div>

        <c:if test="${not empty task.solutionText}">
          <div class="solution-section">
            <button type="button" class="solution-toggle" onclick="toggleSolution(${status.index})">
              📝 Показать решение
            </button>
            <div class="solution-content" id="solution-${status.index}">
              <h4>Решение:</h4>
              <div class="solution-text">${task.solutionText}</div>
            </div>
          </div>
        </c:if>
      </div>
    </c:forEach>
  </div>

  <div class="result-actions">
    <a href="${pageContext.request.contextPath}/trainer" class="btn-primary">Новый вариант</a>
    <c:if test="${not empty sessionScope.user}">
      <a href="${pageContext.request.contextPath}/profile" class="btn-secondary">Мой профиль</a>
    </c:if>
    <a href="${pageContext.request.contextPath}/main" class="btn-outline">На главную</a>
  </div>

  <div class="result-tips">
    <h3>💡 Советы для улучшения результатов:</h3>
    <c:choose>
      <c:when test="${correctCount == totalCount}">
        <p>Отличный результат! Вы отлично справились со всеми заданиями! 🎉</p>
      </c:when>
      <c:when test="${correctCount >= totalCount * 0.7}">
        <p>Хороший результат! Продолжайте тренироваться для достижения совершенства.</p>
      </c:when>
      <c:when test="${correctCount >= totalCount * 0.5}">
        <p>Неплохо! Обратите внимание на задания, в которых допустили ошибки.</p>
      </c:when>
      <c:otherwise>
        <p>Не расстраивайтесь! Регулярные тренировки помогут улучшить результаты.</p>
      </c:otherwise>
    </c:choose>
  </div>
</div>
</body>
</html>