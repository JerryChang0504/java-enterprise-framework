package com.juitlearn.example.legacy.servlet;

import com.juitlearn.example.legacy.dao.ProductDao;
import com.juitlearn.example.legacy.model.Product;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 商品 CRUD 的前端控制器（Front Controller）。
 * 這是傳統 J2EE 很常見的寫法：一支 Servlet 根據 {@code action} 參數分派到不同的
 * 處理邏輯，再用 {@link RequestDispatcher#forward} 轉給對應的 JSP 畫面——跟
 * {@code web.xml} 裡宣告式的 {@code <servlet-mapping>} 搭配使用，不像 Spring MVC
 * 可以用 {@code @GetMapping}/{@code @PostMapping} 直接在方法上宣告路由。
 */
public class ProductServlet extends HttpServlet {

    /** 商品的資料存取物件，沒有容器幫忙注入，直接自己 new 一個。 */
    private final ProductDao productDao = new ProductDao();

    /**
     * 處理所有 GET 請求：依 {@code action} 參數分派到「顯示列表」「顯示新增表單」
     * 「顯示編輯表單」三種情境。
     *
     * @param request  HTTP 請求
     * @param response HTTP 回應
     * @throws ServletException 轉發畫面或查詢資料庫發生錯誤時拋出
     * @throws IOException      輸出入發生錯誤時拋出
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("new".equals(action)) {
                showForm(request, response, null);
            } else if ("edit".equals(action)) {
                Long id = Long.valueOf(request.getParameter("id"));
                Product product = productDao.findById(id);
                showForm(request, response, product);
            } else {
                showList(request, response);
            }
        } catch (Exception e) {
            throw new ServletException("查詢商品失敗", e);
        }
    }

    /**
     * 處理所有 POST 請求：依 {@code action} 參數分派到「新增」「更新」「刪除」，
     * 完成寫入後一律用 {@code sendRedirect} 導回列表頁（Post/Redirect/Get，避免
     * 使用者重新整理網頁時重複送出表單）。
     *
     * @param request  HTTP 請求
     * @param response HTTP 回應
     * @throws ServletException 寫入資料庫發生錯誤時拋出
     * @throws IOException      輸出入發生錯誤時拋出
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                Long id = Long.valueOf(request.getParameter("id"));
                productDao.deleteById(id);
            } else if ("update".equals(action)) {
                Product product = new Product();
                product.setId(Long.valueOf(request.getParameter("id")));
                product.setName(request.getParameter("name"));
                product.setPrice(Double.valueOf(request.getParameter("price")));
                productDao.update(product);
            } else {
                Product product = new Product();
                product.setName(request.getParameter("name"));
                product.setPrice(Double.valueOf(request.getParameter("price")));
                productDao.insert(product);
            }
        } catch (Exception e) {
            throw new ServletException("寫入商品失敗", e);
        }
        response.sendRedirect(request.getContextPath() + "/products");
    }

    /**
     * 查出所有商品，放進 request 屬性後轉發給列表頁 JSP。
     *
     * @param request  HTTP 請求，查詢結果會放進它的 {@code products} 屬性
     * @param response HTTP 回應
     * @throws Exception 查詢或轉發過程發生的任何例外
     */
    private void showList(HttpServletRequest request, HttpServletResponse response) throws Exception {
        request.setAttribute("products", productDao.findAll());
        request.getRequestDispatcher("/WEB-INF/views/productList.jsp").forward(request, response);
    }

    /**
     * 轉發到新增／編輯共用的表單頁。
     *
     * @param request  HTTP 請求，{@code product} 屬性會決定表單顯示「新增」還是「編輯」
     * @param response HTTP 回應
     * @param product  要編輯的商品；新增時傳入 {@code null}
     * @throws ServletException 轉發畫面發生錯誤時拋出
     * @throws IOException      輸出入發生錯誤時拋出
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Product product)
            throws ServletException, IOException {
        request.setAttribute("product", product);
        request.getRequestDispatcher("/WEB-INF/views/productForm.jsp").forward(request, response);
    }
}
