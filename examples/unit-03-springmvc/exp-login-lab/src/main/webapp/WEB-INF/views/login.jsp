<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>登入</title></head>
<body>
  <h1>登入</h1>
  <c:if test="${not empty error}">
    <p style="color:red"><c:out value="${error}"/></p>
  </c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <label>帳號 <input type="text" name="username"></label><br/>
    <label>密碼 <input type="password" name="password"></label><br/>
    <button type="submit">登入</button>
  </form>
  <p>示範帳密：<code>aaa</code> / <code>111</code></p>
</body>
</html>
