<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8"><title>Unit 07 - 客戶列表</title>
  <style>
    body { font-family: sans-serif; margin: 2rem; }
    table { border-collapse: collapse; width: 100%; max-width: 640px; }
    th, td { border: 1px solid #ccc; padding: 0.5rem 0.75rem; text-align: left; }
  </style>
</head>
<body>
  <h1>客戶列表（JSP 畫面，資料來自手寫 JdbcTemplate SQL）</h1>
  <p><a href="${pageContext.request.contextPath}/web/customers/new">+ 新增客戶</a></p>
  <table>
    <tr><th>ID</th><th>姓名</th><th>電話</th><th></th></tr>
    <c:forEach var="c" items="${customers}">
      <tr>
        <td><c:out value="${c.id}"/></td>
        <td><c:out value="${c.name}"/></td>
        <td><c:out value="${c.phone}"/></td>
        <td>
          <form method="post" action="${pageContext.request.contextPath}/web/customers/${c.id}/delete" style="display:inline">
            <button type="submit">刪除</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>
  <p>這個畫面跟 <code>GET /customers</code> 這支 REST API 共用同一個
     <code>CustomerRepository</code>（JdbcTemplate 手寫 SQL），只是這裡
     用 JSP 渲染成網頁。</p>
</body>
</html>
