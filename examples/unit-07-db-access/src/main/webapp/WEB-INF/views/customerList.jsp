<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Unit 07 - 客戶列表</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>客戶列表（JSP 畫面，資料來自手寫 JdbcTemplate SQL）</h1>
    <div class="toolbar">
      <a class="btn" href="${pageContext.request.contextPath}/web/customers/new">+ 新增客戶</a>
    </div>
    <table>
      <thead>
        <tr><th>ID</th><th>姓名</th><th>電話</th><th></th></tr>
      </thead>
      <tbody>
        <c:forEach var="c" items="${customers}">
          <tr>
            <td><c:out value="${c.id}"/></td>
            <td><c:out value="${c.name}"/></td>
            <td><c:out value="${c.phone}"/></td>
            <td class="actions">
              <form method="post" action="${pageContext.request.contextPath}/web/customers/${c.id}/delete">
                <button type="submit" class="btn btn-sm btn-danger">刪除</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p class="note">這個畫面跟 <code>GET /customers</code> 這支 REST API 共用同一個
       <code>CustomerRepository</code>（JdbcTemplate 手寫 SQL），只是這裡
       用 JSP 渲染成網頁。</p>
  </div>
</body>
</html>
