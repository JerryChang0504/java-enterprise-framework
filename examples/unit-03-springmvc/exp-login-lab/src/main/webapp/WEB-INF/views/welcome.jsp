<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>歡迎</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="login-page">
    <div class="container login-card">
      <h1>歡迎，<c:out value="${username}"/>！</h1>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout">登出</a>
    </div>
  </div>
</body>
</html>
