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
    <c:choose>
      <c:when test="${product != null}">
        <form method="post" action="${pageContext.request.contextPath}/products/update">
          <input type="hidden" name="id" value="${product.id}">
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/products">
      </c:otherwise>
    </c:choose>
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
    <p class="note">新增送到 <code>POST /products</code>，更新送到
       <code>POST /products/update</code>——各自對應 <code>ProductController</code>
       裡獨立的 <code>@PostMapping</code> 方法，不像 <code>legacy-jsp-servlet-crud</code>
       用同一個 URL 搭配隱藏欄位 <code>action</code> 判斷新增或更新。</p>
  </div>
</body>
</html>
