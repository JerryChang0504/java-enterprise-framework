<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head><meta charset="UTF-8"><title>商品表單</title></head>
<body>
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
    <label>名稱 <input type="text" name="name" value="${product.name}" required></label><br/>
    <label>價格 <input type="number" step="0.01" name="price" value="${product.price}" required></label><br/>
    <button type="submit">送出</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/products">回列表</a></p>
</body>
</html>
