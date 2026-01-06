<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Контакты | EgeHelper</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/contacts.css">
</head>
<body>

<div class="page-container">
  <div class="page-content">
    <h1 class="page-title">📞 Контакты</h1>

    <p>Мы всегда рады помочь вам! Выберите удобный способ связи:</p>

    <div class="contact-item">
      <span class="contact-icon">📧</span>
      <strong>Электронная почта:</strong><br>
      <a href="mailto:support@egehelper.ru">almyrsaha@gmail.com</a>
    </div>

    <div class="contact-item">
      <span class="contact-icon">📱</span>
      <strong>Телефон:</strong><br>
      +7 (999) 132-57-50
    </div>

    <div class="contact-item">
      <span class="contact-icon">💬</span>
      <strong>Telegram:</strong><br>
      @sahapovq
    </div>

    <div class="contact-item">
      <span class="contact-icon">🕒</span>
      <strong>Время работы поддержки:</strong><br>
      Пн-Пт: 15:00 - 19:00<br>
      Сб-Вс: 10:00 - 20:00
    </div>

    <h3>📝 Форма обратной связи</h3>
    <form class="contact-form">
      <div class="form-group">
        <label for="name">Ваше имя:</label>
        <input type="text" id="name" name="name" required>
      </div>

      <div class="form-group">
        <label for="email">Email:</label>
        <input type="email" id="email" name="email" required>
      </div>

      <div class="form-group">
        <label for="message">Сообщение:</label>
        <textarea id="message" name="message" rows="5" required></textarea>
      </div>

      <button type="submit" class="submit-btn">Отправить сообщение</button>
    </form>

    <a href="${pageContext.request.contextPath}/main" class="back-btn">← На главную</a>
  </div>
</div>

<jsp:include page="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>