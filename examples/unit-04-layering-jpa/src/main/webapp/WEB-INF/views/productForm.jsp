<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>新增商品</title></head>
<body>
  <h1>新增商品</h1>
  <form method="post" action="${pageContext.request.contextPath}/web/products">
    <label>名稱 <input type="text" name="name" required></label><br/>
    <label>價格 <input type="number" step="0.01" name="price" required></label><br/>
    <button type="submit">送出</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/web/products">回列表</a></p>
</body>
</html>
