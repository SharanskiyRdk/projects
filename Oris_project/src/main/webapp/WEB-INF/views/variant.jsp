<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вариант ЕГЭ</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/variant.css">
</head>
<body>
<div class="variant-container">
    <header class="variant-header">
        <h1>Вариант ЕГЭ</h1>
        <c:if test="${not empty sessionScope.variantDifficultyMode}">
            <div class="variant-info">
                <span class="difficulty-mode">
                    Режим сложности:
                    <c:choose>
                        <c:when test="${sessionScope.variantDifficultyMode == 'easy'}">🟢 Тренировочный</c:when>
                        <c:when test="${sessionScope.variantDifficultyMode == 'balanced'}">🎯 Сбалансированный</c:when>
                        <c:when test="${sessionScope.variantDifficultyMode == 'hard'}">🔴 Сложный</c:when>
                    </c:choose>
                </span>
            </div>
        </c:if>
    </header>

    <c:set var="variantTasks" value="${variantTasks}" />
    <c:set var="currentSubject" value="${sessionScope.currentSubject}" />

    <c:if test="${empty variantTasks}">
        <div class="no-variant">
            <p>Нет активного варианта. Пожалуйста, создайте новый.</p>
            <div class="no-variant-actions">
                <a href="${pageContext.request.contextPath}/trainer?subject=${currentSubject}" class="btn-back">
                    Назад к тренажёру
                </a>
                <a href="${pageContext.request.contextPath}/main" class="btn-main">
                    На главную
                </a>
            </div>
        </div>
    </c:if>

    <c:if test="${not empty variantTasks}">
        <form action="${pageContext.request.contextPath}/check-variant" method="post" class="variant-form">
            <div class="variant-tasks">
                <c:forEach var="task" items="${variantTasks}" varStatus="status">
                    <div class="task">
                        <div class="task-header">
                            <h3>Задание ${status.index + 1}</h3>
                            <c:if test="${not empty task.difficultyLevel}">
                                <span class="task-difficulty difficulty-${task.difficultyLevel}">
                                    <c:choose>
                                        <c:when test="${task.difficultyLevel == 'easy'}">🟢 Легкое</c:when>
                                        <c:when test="${task.difficultyLevel == 'medium'}">🟡 Среднее</c:when>
                                        <c:when test="${task.difficultyLevel == 'hard'}">🔴 Сложное</c:when>
                                    </c:choose>
                                </span>
                            </c:if>
                        </div>

                        <div class="task-content">${task.content}</div>

                        <c:if test="${task.requiresFiles && not empty task.files}">
                            <div class="task-files">
                                <h4>Файлы для задания:</h4>
                                <div class="files-list">
                                    <c:forEach var="file" items="${task.files}">
                                        <div class="file-item">
                                            <a href="${pageContext.request.contextPath}/download-file?id=${file.id}"
                                               class="file-link" target="_blank" download="${file.fileName}">
                                                📎 ${file.fileName}
                                            </a>
                                            <c:if test="${not empty file.description}">
                                                <span class="file-description">- ${file.description}</span>
                                            </c:if>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:if>

                        <c:if test="${task.hasImage && not empty task.imageUrl}">
                            <div class="task-image-container">
                                <img src="${pageContext.request.contextPath}/images/${task.imageUrl}"
                                     alt="Изображение задания" class="task-image">
                            </div>
                        </c:if>

                        <div class="answer-field">
                            <label for="answer_${task.id}">Ваш ответ:</label>
                            <input type="text" id="answer_${task.id}" name="answer_${task.id}"
                                   placeholder="Введите ответ здесь..." class="answer-input">
                        </div>
                    </div>
                </c:forEach>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn-submit">Проверить ответы</button>
                <a href="${pageContext.request.contextPath}/trainer?subject=${currentSubject}" class="btn-back">
                    Вернуться к тренажёру
                </a>
                <a href="${pageContext.request.contextPath}/main" class="btn-main">
                    На главную
                </a>
            </div>
        </form>
    </c:if>
</div>
</body>
</html>