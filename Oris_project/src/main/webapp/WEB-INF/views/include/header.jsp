<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header>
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
            <span class="user-greeting">Привет, ${sessionScope.user.nickname}!</span>
            <div class="user-menu">
              <a href="${pageContext.request.contextPath}/profile" class="profile-link">👤 Профиль</a>
              <a href="${pageContext.request.contextPath}/logout" class="btn-logout">🚪 Выйти</a>
            </div>
          </div>
        </c:when>
        <c:otherwise>
          <div class="auth-buttons">
            <a href="${pageContext.request.contextPath}/login" class="btn-login">Войти</a>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </nav>
</header>