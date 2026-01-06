<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Выберите предмет | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<main class="video-select">
  <div class="subject-box">
    <h2>Выберите предмет</h2>
    <a href="${pageContext.request.contextPath}/video?subject=informatics" class="btn-blue">Информатика</a>
    <a href="${pageContext.request.contextPath}/video?subject=russian" class="btn-blue">Русский язык</a>
    <a href="${pageContext.request.contextPath}/video?subject=math" class="btn-blue">Математика</a>
  </div>
</main>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>
