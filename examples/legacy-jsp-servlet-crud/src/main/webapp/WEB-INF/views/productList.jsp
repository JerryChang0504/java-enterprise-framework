<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8"><title>傳統 J2EE 範例 - 商品列表</title>
  <style>
    body { font-family: sans-serif; margin: 2rem; }
    table { border-collapse: collapse; width: 100%; max-width: 640px; }
    th, td { border: 1px solid #ccc; padding: 0.5rem 0.75rem; text-align: left; }
  </style>
</head>
<body>
  <h1>商品列表（傳統 Servlet + JSP + 手寫 JDBC）</h1>
  <p><a href="${pageContext.request.contextPath}/products?action=new">+ 新增商品</a></p>
  <table>
    <tr><th>ID</th><th>名稱</th><th>價格</th><th></th></tr>
    <c:forEach var="p" items="${products}">
      <tr>
        <td><c:out value="${p.id}"/></td>
        <td><c:out value="${p.name}"/></td>
        <td><c:out value="${p.price}"/></td>
        <td>
          <a href="${pageContext.request.contextPath}/products?action=edit&amp;id=${p.id}">編輯</a>
          <form method="post" action="${pageContext.request.contextPath}/products" style="display:inline">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${p.id}">
            <button type="submit">刪除</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>
  <p>這支畫面全部由 <code>ProductServlet</code> 自己組裝資料、自己呼叫
     <code>ProductDao</code> 下 SQL 並手動 <code>forward</code> 到這支 JSP——
     沒有任何框架幫忙。對照後面 <code>examples/unit-04-layering-jpa</code>
     用 Spring MVC + Spring Data JPA 寫的同一個 Product CRUD，感受一下
     省掉了多少手動的事。</p>
</body>
</html>
