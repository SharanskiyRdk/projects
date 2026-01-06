<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Тренажёр ЕГЭ по ${subject}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/trainer.css">
    <script src="${pageContext.request.contextPath}/js/trainer.js"></script>
    <style>
        .form-actions {
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 20px;
            margin-top: 30px;
            padding-top: 20px;
            border-top: 1px solid #e0e0e0;
            flex-wrap: wrap;
        }

        .btn-create {
            background: #009de0;
            color: white;
            padding: 12px 24px;
            border: none;
            border-radius: 6px;
            font-weight: 600;
            cursor: pointer;
            font-size: 16px;
            transition: background 0.3s;
        }

        .btn-create:hover {
            background: #0077b8;
        }

        .btn-main {
            background: #28a745;
            color: white;
            padding: 12px 24px;
            border-radius: 6px;
            font-weight: 600;
            text-decoration: none;
            display: inline-block;
            transition: background 0.3s;
            font-size: 16px;
        }

        .btn-main:hover {
            background: #218838;
        }

        .total-counter {
            background: #f8f9fa;
            padding: 12px 20px;
            border-radius: 6px;
            border: 1px solid #e0e0e0;
            font-size: 14px;
        }

        @media (max-width: 768px) {
            .form-actions {
                flex-direction: column;
                gap: 15px;
            }

            .btn-create, .btn-main {
                width: 100%;
                max-width: 300px;
                text-align: center;
            }
        }
    </style>
</head>
<body>
<main class="trainer-page">
    <div class="page-header">
        <h1>Тренажёр ЕГЭ</h1>
        <div class="subject-badge">${subject}</div>
    </div>

    <c:if test="${not empty errors}">
        <div class="error-messages">
            <c:forEach var="error" items="${errors}">
                <div class="error-message">⚠️ ${error}</div>
            </c:forEach>
        </div>
    </c:if>

    <div class="stats-section">
        <h3>📊 Статистика по предмету</h3>
        <div class="stats-grid">
            <div class="stat-card easy">
                <div class="stat-label">Легкие задания</div>
                <div class="stat-number">${overallStats.easy}</div>
                <div class="stat-desc">в базе</div>
            </div>
            <div class="stat-card medium">
                <div class="stat-label">Средние задания</div>
                <div class="stat-number">${overallStats.medium}</div>
                <div class="stat-desc">в базе</div>
            </div>
            <div class="stat-card hard">
                <div class="stat-label">Сложные задания</div>
                <div class="stat-number">${overallStats.hard}</div>
                <div class="stat-desc">в базе</div>
            </div>
            <div class="stat-card total">
                <div class="stat-label">Всего заданий</div>
                <div class="stat-number">${overallStats.easy + overallStats.medium + overallStats.hard}</div>
                <div class="stat-desc">доступно</div>
            </div>
        </div>
    </div>

    <form id="trainerForm" action="${pageContext.request.contextPath}/trainer" method="post">
        <input type="hidden" name="subject" value="${subject}">

        <div class="tasks-section">
            <h3>🎯 Выберите задания для варианта</h3>

            <div class="tasks-list">
                <c:forEach var="task" items="${tasks}">
                    <div class="task-row" data-max-count="${task.exerciseCount}">
                        <div class="task-info">
                            <div class="task-header">
                                <span class="task-number">${task.number}</span>
                                <span class="task-topic">${task.topic}</span>
                                <span class="max-score-badge">до ${task.maxScore} баллов</span>
                            </div>
                            <div class="task-meta">
                                <span class="task-count">${task.exerciseCount} заданий в базе</span>
                                <div class="difficulty-info">
                                    <span class="difficulty-badge difficulty-${mostFrequentDifficulty[task.id]}">
                                        <c:choose>
                                            <c:when test="${mostFrequentDifficulty[task.id] == 'easy'}">🎯 В основном легкие</c:when>
                                            <c:when test="${mostFrequentDifficulty[task.id] == 'medium'}">🎯 В основном средние</c:when>
                                            <c:when test="${mostFrequentDifficulty[task.id] == 'hard'}">🎯 В основном сложные</c:when>
                                            <c:otherwise>🎯 Разная сложность</c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div class="task-controls">
                            <button type="button" class="btn-minus" onclick="decrementCount(${task.id})">−</button>
                            <input type="number"
                                   id="count_${task.id}"
                                   name="count_${task.id}"
                                   value="0"
                                   min="0"
                                   max="${task.exerciseCount}"
                                   class="count-input"
                                   onchange="updateTotalCount()">
                            <button type="button" class="btn-plus" onclick="incrementCount(${task.id})">+</button>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>

        <%-- Настройки сложности --%>
        <div class="difficulty-settings">
            <h3>⚙️ Настройки сложности варианта</h3>
            <div class="difficulty-options">
                <label class="difficulty-option">
                    <input type="radio" name="difficultyMode" value="balanced"
                    ${selectedDifficultyMode == 'balanced' or empty selectedDifficultyMode ? 'checked' : ''}>
                    <span class="radio-label">
                        <span class="option-title">🎯 Сбалансированный вариант</span>
                        <span class="option-desc">Рекомендуется для реалистичной подготовки</span>
                    </span>
                </label>
                <label class="difficulty-option">
                    <input type="radio" name="difficultyMode" value="easy"
                    ${selectedDifficultyMode == 'easy' ? 'checked' : ''}>
                    <span class="radio-label">
                        <span class="option-title">🟢 Тренировочный вариант</span>
                        <span class="option-desc">Больше легких заданий для начинающих</span>
                    </span>
                </label>
                <label class="difficulty-option">
                    <input type="radio" name="difficultyMode" value="hard"
                    ${selectedDifficultyMode == 'hard' ? 'checked' : ''}>
                    <span class="radio-label">
                        <span class="option-title">🔴 Сложный вариант</span>
                        <span class="option-desc">Больше сложных заданий для продвинутых</span>
                    </span>
                </label>
            </div>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn-create">
                🚀 Создать вариант
            </button>
            <a href="${pageContext.request.contextPath}/main" class="btn-main">
                🏠 На главную
            </a>
            <div class="total-counter">
                <span>Всего выбрано: <strong id="totalCount">0</strong> заданий</span>
            </div>
        </div>
    </form>
</main>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>

</body>
</html>