<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>登入</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="login-page">
    <div class="container login-card">
      <h1>登入</h1>
      <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
      </c:if>
      <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="form-group">
          <label for="username">帳號</label>
          <input id="username" type="text" name="username">
        </div>
        <div class="form-group">
          <label for="password">密碼</label>
          <input id="password" type="password" name="password">
        </div>
        <div class="form-actions">
          <button type="submit" class="btn">登入</button>
        </div>
      </form>
      <p class="note">示範帳密：<code>aaa</code> / <code>111</code></p>
    </div>
  </div>
</body>
</html>
