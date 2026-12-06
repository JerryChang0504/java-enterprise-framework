<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>新增客戶</title></head>
<body>
  <h1>新增客戶</h1>
  <form method="post" action="${pageContext.request.contextPath}/web/customers">
    <label>姓名 <input type="text" name="name" required></label><br/>
    <label>電話 <input type="text" name="phone"></label><br/>
    <button type="submit">送出</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/web/customers">回列表</a></p>
</body>
</html>
