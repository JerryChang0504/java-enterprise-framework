<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>新增會員</title></head>
<body>
  <h1>新增會員</h1>
  <form method="post" action="${pageContext.request.contextPath}/web/members">
    <label>姓名 <input type="text" name="name" required></label><br/>
    <label>Email <input type="email" name="email" required></label><br/>
    <button type="submit">送出</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/web/members">回列表</a></p>
</body>
</html>
