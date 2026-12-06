<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8"><title>Unit 04 - 商品列表</title>
  <style>
    body { font-family: sans-serif; margin: 2rem; }
    table { border-collapse: collapse; width: 100%; max-width: 640px; }
    th, td { border: 1px solid #ccc; padding: 0.5rem 0.75rem; text-align: left; }
  </style>
</head>
<body>
  <h1>商品列表（JSP 畫面，資料來自 Spring Data JPA）</h1>
  <p><a href="${pageContext.request.contextPath}/web/products/new">+ 新增商品</a></p>
  <table>
    <tr><th>ID</th><th>名稱</th><th>價格</th><th></th></tr>
    <c:forEach var="p" items="${products}">
      <tr>
        <td><c:out value="${p.id}"/></td>
        <td><c:out value="${p.name}"/></td>
        <td><c:out value="${p.price}"/></td>
        <td>
          <form method="post" action="${pageContext.request.contextPath}/web/products/${p.id}/delete" style="display:inline">
            <button type="submit">刪除</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>
  <p>這個畫面跟 <code>GET /products</code> 這支 REST API 共用同一個
     <code>ProductService</code>，只是用 JSP 渲染成網頁，而不是回傳 JSON。</p>
</body>
</html>
