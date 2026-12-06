<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>商品表單</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>
      <c:choose>
        <c:when test="${product != null}">編輯商品</c:when>
        <c:otherwise>新增商品</c:otherwise>
      </c:choose>
    </h1>
    <form method="post" action="${pageContext.request.contextPath}/products">
      <c:if test="${product != null}">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="${product.id}">
      </c:if>
      <div class="form-group">
        <label for="name">名稱</label>
        <input id="name" type="text" name="name" value="${product.name}" required>
      </div>
      <div class="form-group">
        <label for="price">價格</label>
        <input id="price" type="number" step="0.01" name="price" value="${product.price}" required>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn">送出</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/products">回列表</a>
      </div>
    </form>
  </div>
</body>
</html>
