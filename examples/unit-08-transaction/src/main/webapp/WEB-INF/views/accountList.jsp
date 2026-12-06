<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Unit 08 - 轉帳與交易回滾示範</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <div class="container">
    <h1>帳戶列表與轉帳（JSP 畫面）</h1>

    <c:if test="${not empty message}">
      <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <table>
      <thead>
        <tr><th>Owner</th><th>Balance</th></tr>
      </thead>
      <tbody>
        <c:forEach var="a" items="${accounts}">
          <tr>
            <td><c:out value="${a.owner}"/></td>
            <td><c:out value="${a.balance}"/></td>
          </tr>
        </c:forEach>
      </tbody>
    </table>

    <fieldset>
      <legend>轉帳</legend>
      <form method="post" action="${pageContext.request.contextPath}/web/accounts/transfer">
        <div class="form-group">
          <label for="fromOwner">從</label>
          <input id="fromOwner" type="text" name="fromOwner" value="alice" required>
        </div>
        <div class="form-group">
          <label for="toOwner">到</label>
          <input id="toOwner" type="text" name="toOwner" value="bob" required>
        </div>
        <div class="form-group">
          <label for="amount">金額</label>
          <input id="amount" type="number" name="amount" value="100" required>
        </div>
        <label class="checkbox-row">
          <input type="checkbox" name="simulateFailure" value="true"> 模擬轉帳中途失敗（觀察是否回滾）
        </label>
        <div class="form-actions">
          <button type="submit" class="btn">送出轉帳</button>
        </div>
      </form>
    </fieldset>

    <p class="note">這個畫面示範的是 <code>@Transactional</code> 的核心重點：勾選「模擬中途
       失敗」送出後，扣款與入帳應該<strong>一起回滾</strong>，餘額會維持不變，
       而不是只有扣款生效。跟 <code>GET /accounts</code>、<code>POST /transfer</code>
       這兩支 REST API 共用同一個 <code>TransferService</code>。</p>
  </div>
</body>
</html>
