<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8"><title>Unit 08 - 轉帳與交易回滾示範</title>
  <style>
    body { font-family: sans-serif; margin: 2rem; }
    table { border-collapse: collapse; width: 100%; max-width: 480px; }
    th, td { border: 1px solid #ccc; padding: 0.5rem 0.75rem; text-align: left; }
    .ok { color: green; } .err { color: red; }
    fieldset { max-width: 420px; margin-top: 1.5rem; }
  </style>
</head>
<body>
  <h1>帳戶列表與轉帳（JSP 畫面）</h1>

  <c:if test="${not empty message}">
    <p class="ok"><c:out value="${message}"/></p>
  </c:if>
  <c:if test="${not empty error}">
    <p class="err"><c:out value="${error}"/></p>
  </c:if>

  <table>
    <tr><th>Owner</th><th>Balance</th></tr>
    <c:forEach var="a" items="${accounts}">
      <tr>
        <td><c:out value="${a.owner}"/></td>
        <td><c:out value="${a.balance}"/></td>
      </tr>
    </c:forEach>
  </table>

  <fieldset>
    <legend>轉帳</legend>
    <form method="post" action="${pageContext.request.contextPath}/web/accounts/transfer">
      <label>從 <input type="text" name="fromOwner" value="alice" required></label><br/>
      <label>到 <input type="text" name="toOwner" value="bob" required></label><br/>
      <label>金額 <input type="number" name="amount" value="100" required></label><br/>
      <label><input type="checkbox" name="simulateFailure" value="true"> 模擬轉帳中途失敗（觀察是否回滾）</label><br/>
      <button type="submit">送出轉帳</button>
    </form>
  </fieldset>

  <p>這個畫面示範的是 <code>@Transactional</code> 的核心重點：勾選「模擬中途
     失敗」送出後，扣款與入帳應該<strong>一起回滾</strong>，餘額會維持不變，
     而不是只有扣款生效。跟 <code>GET /accounts</code>、<code>POST /transfer</code>
     這兩支 REST API 共用同一個 <code>TransferService</code>。</p>
</body>
</html>
