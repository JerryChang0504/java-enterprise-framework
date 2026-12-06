<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Unit 03 - SpringMVC (JSP)</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>哈囉，<c:out value="${name}"/>！</h1>
    <p>這個頁面是 Controller 回傳「view 名稱」，由 Spring MVC 找到對應的
       <code>WEB-INF/views/greeting.jsp</code> 樣板渲染出來的，不是直接回字串。
       這是傳統 Spring MVC + JSP 的做法。</p>
  </div>
</body>
</html>
