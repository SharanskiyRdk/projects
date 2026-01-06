<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/views/include/header.jsp"/>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Видеоуроки | EgeHelper</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/video.css">
    <script src="${pageContext.request.contextPath}/js/video.js"></script>
</head>
<body>

<main class="topics-page" style="padding: 40px 20px;">
    <h1 style="text-align: center; color: #004f75; margin-bottom: 40px;">Видеоуроки по предметам</h1>

    <div class="subjects-container">
        <!-- Математика -->
        <div class="subject-section">
            <h2 class="subject-title">📐 Математика</h2>
            <div class="topics-list">
                <c:set var="hasMathVideos" value="false" />
                <c:forEach var="video" items="${videos}">
                    <c:if test="${video.subject == 'math'}">
                        <c:set var="hasMathVideos" value="true" />
                        <div class="topic-item">
                            <a href="${pageContext.request.contextPath}/watch?id=${video.id}">
                                    ${video.topic}
                            </a>
                        </div>
                    </c:if>
                </c:forEach>
                <c:if test="${empty videos || !hasMathVideos}">
                    <div class="no-videos">Видеоуроки по математике пока не добавлены</div>
                </c:if>
            </div>
        </div>

        <!-- Информатика -->
        <div class="subject-section">
            <h2 class="subject-title">💻 Информатика</h2>
            <div class="topics-list">
                <c:set var="hasInformaticsVideos" value="false" />
                <c:forEach var="video" items="${videos}">
                    <c:if test="${video.subject == 'informatics'}">
                        <c:set var="hasInformaticsVideos" value="true" />
                        <div class="topic-item">
                            <a href="${pageContext.request.contextPath}/watch?id=${video.id}">
                                    ${video.topic}
                            </a>
                        </div>
                    </c:if>
                </c:forEach>
                <c:if test="${empty videos || !hasInformaticsVideos}">
                    <div class="no-videos">Видеоуроки по информатике пока не добавлены</div>
                </c:if>
            </div>
        </div>

        <!-- Русский язык -->
        <div class="subject-section">
            <h2 class="subject-title">📚 Русский язык</h2>
            <div class="topics-list">
                <c:set var="hasRussianVideos" value="false" />
                <c:forEach var="video" items="${videos}">
                    <c:if test="${video.subject == 'russian'}">
                        <c:set var="hasRussianVideos" value="true" />
                        <div class="topic-item">
                            <a href="${pageContext.request.contextPath}/watch?id=${video.id}">
                                    ${video.topic}
                            </a>
                        </div>
                    </c:if>
                </c:forEach>
                <c:if test="${empty videos || !hasRussianVideos}">
                    <div class="no-videos">Видеоуроки по русскому языку пока не добавлены</div>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Подсказка -->
    <div class="hint-box" id="hintBox">
        <p><strong>Подсказка</strong><br>Вы можете выбрать видеоматериал по любой теме</p>
        <button class="close-btn" onclick="closeHint()">✕</button>
    </div>
</main>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>