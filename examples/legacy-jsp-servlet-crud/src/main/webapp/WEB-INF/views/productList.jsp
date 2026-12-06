<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>傳統 J2EE 範例 - 商品列表</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>商品列表（傳統 Servlet + JSP + 手寫 JDBC）</h1>
    <div class="toolbar">
      <a class="btn" href="${pageContext.request.contextPath}/products?action=new">+ 新增商品</a>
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
              <a class="btn btn-sm" href="${pageContext.request.contextPath}/products?action=edit&amp;id=${p.id}">編輯</a>
              <form method="post" action="${pageContext.request.contextPath}/products">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${p.id}">
                <button type="submit" class="btn btn-sm btn-danger">刪除</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p class="note">這支畫面全部由 <code>ProductServlet</code> 自己組裝資料、自己呼叫
       <code>ProductDao</code> 下 SQL 並手動 <code>forward</code> 到這支 JSP——
       沒有任何框架幫忙。對照後面 <code>examples/unit-04-layering-jpa</code>
       用 Spring MVC + Spring Data JPA 寫的同一個 Product CRUD，感受一下
       省掉了多少手動的事。</p>
  </div>
</body>
</html>
