<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8"><title>Unit 06 - 會員列表</title>
  <style>
    body { font-family: sans-serif; margin: 2rem; }
    table { border-collapse: collapse; width: 100%; max-width: 640px; }
    th, td { border: 1px solid #ccc; padding: 0.5rem 0.75rem; text-align: left; }
  </style>
</head>
<body>
  <h1>會員列表（JSP 畫面）</h1>
  <p><a href="${pageContext.request.contextPath}/web/members/new">+ 新增會員</a></p>
  <table>
    <tr><th>ID</th><th>姓名</th><th>Email</th><th></th></tr>
    <c:forEach var="m" items="${members}">
      <tr>
        <td><c:out value="${m.id}"/></td>
        <td><c:out value="${m.name}"/></td>
        <td><c:out value="${m.email}"/></td>
        <td>
          <form method="post" action="${pageContext.request.contextPath}/web/members/${m.id}/delete" style="display:inline">
            <button type="submit">刪除</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>
  <p>這個畫面跟 <code>/api/members</code> 這組 RESTful API（unit-17 的 React
     範例就是串接這組 API）共用同一個 <code>MemberService</code>，只是這裡
     用 JSP 直接渲染成網頁。</p>
</body>
</html>
