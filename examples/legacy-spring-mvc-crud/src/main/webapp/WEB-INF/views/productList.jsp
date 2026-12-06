<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Classic Spring 範例 - 商品列表</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>商品列表（classic Spring Framework，非 Spring Boot）</h1>
    <div class="toolbar">
      <a class="btn" href="${pageContext.request.contextPath}/products/new">+ 新增商品</a>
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
              <a class="btn btn-sm" href="${pageContext.request.contextPath}/products/edit?id=${p.id}">編輯</a>
              <form method="post" action="${pageContext.request.contextPath}/products/delete">
                <input type="hidden" name="id" value="${p.id}">
                <button type="submit" class="btn btn-sm btn-danger">刪除</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p class="note">這支畫面由 <code>ProductController</code> 的
       <code>@GetMapping</code> 方法把 <code>products</code> 放進 <code>Model</code>，
       再由 <code>InternalResourceViewResolver</code> 轉發到這支 JSP——
       對照 <code>legacy-jsp-servlet-crud</code> 的同一支列表頁，那邊是
       <code>ProductServlet</code> 自己手動 <code>forward</code>；這裡路由、資料綁定
       都交給 Spring MVC。再往後對照 <code>unit-04-layering-jpa</code> 用
       Spring Boot + Spring Data JPA 寫的同一個 Product CRUD，感受連「容器怎麼啟動」
       都被自動化掉的差異。</p>
  </div>
</body>
</html>
