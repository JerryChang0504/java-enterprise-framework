<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Unit 06 - 會員列表</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>會員列表（JSP 畫面）</h1>
    <div class="toolbar">
      <a class="btn" href="${pageContext.request.contextPath}/web/members/new">+ 新增會員</a>
    </div>
    <table>
      <thead>
        <tr><th>ID</th><th>姓名</th><th>Email</th><th></th></tr>
      </thead>
      <tbody>
        <c:forEach var="m" items="${members}">
          <tr>
            <td><c:out value="${m.id}"/></td>
            <td><c:out value="${m.name}"/></td>
            <td><c:out value="${m.email}"/></td>
            <td class="actions">
              <form method="post" action="${pageContext.request.contextPath}/web/members/${m.id}/delete">
                <button type="submit" class="btn btn-sm btn-danger">刪除</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
    <p class="note">這個畫面跟 <code>/api/members</code> 這組 RESTful API（unit-17 的 React
       範例就是串接這組 API）共用同一個 <code>MemberService</code>，只是這裡
       用 JSP 直接渲染成網頁。</p>
  </div>
</body>
</html>
