<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Unit 04 - 商品列表</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>商品列表（JSP 畫面，資料來自 Spring Data JPA）</h1>
    <div class="toolbar">
      <a class="btn" href="${pageContext.request.contextPath}/web/products/new">+ 新增商品</a>
    </div>
    <table>
      <thead>
        <tr><th>ID</th><th>名稱</th><th>價格</th><th></th></tr>
      </thead>
      <tbody>
        <c:forEach var="p" items="${products}">
          <tr>
            <td><c:out value="${p.id}"/></td>
            <td><c:out value="${p.name}"/></td>
            <td><c:out value="${p.price}"/></td>
            <td class="actions">
              <form method="post" action="${pageContext.request.contextPath}/web/products/${p.id}/delete">
                <button type="submit" class="btn btn-sm btn-danger">刪除</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p class="note">這個畫面跟 <code>GET /products</code> 這支 REST API 共用同一個
       <code>ProductService</code>，只是用 JSP 渲染成網頁，而不是回傳 JSON。</p>
  </div>
</body>
</html>
