<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>新增會員</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>新增會員</h1>
    <form method="post" action="${pageContext.request.contextPath}/web/members">
      <div class="form-group">
        <label for="name">姓名</label>
        <input id="name" type="text" name="name" required>
      </div>
      <div class="form-group">
        <label for="email">Email</label>
        <input id="email" type="email" name="email" required>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn">送出</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/web/members">回列表</a>
      </div>
    </form>
  </div>
</body>
</html>
