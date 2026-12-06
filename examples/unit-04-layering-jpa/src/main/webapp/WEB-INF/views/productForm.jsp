<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>新增商品</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>新增商品</h1>
    <form method="post" action="${pageContext.request.contextPath}/web/products">
      <div class="form-group">
        <label for="name">名稱</label>
        <input id="name" type="text" name="name" required>
      </div>
      <div class="form-group">
        <label for="price">價格</label>
        <input id="price" type="number" step="0.01" name="price" required>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn">送出</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/web/products">回列表</a>
      </div>
    </form>
  </div>
</body>
</html>
