<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>歡迎</title></head>
<body>
  <h1>歡迎，<c:out value="${username}"/>！</h1>
  <a href="${pageContext.request.contextPath}/logout">登出</a>
</body>
</html>
