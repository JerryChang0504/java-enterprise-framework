package com.juitlearn.example.legacyspring.controller;

import com.juitlearn.example.legacyspring.model.Product;
import com.juitlearn.example.legacyspring.service.ProductService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 商品 CRUD 的 Web 層控制器，回傳的字串是邏輯視圖名稱，交由
 * dispatcher-servlet.xml 設定的 {@code InternalResourceViewResolver}
 * 轉成實際的 JSP 路徑。
 *
 * <p>對照 legacy-jsp-servlet-crud 的 {@code ProductServlet}：那邊只有一支
 * Servlet，路由靠自己手寫的 {@code if/else} 判斷 {@code action} 參數
 * （{@code new}/{@code edit}/{@code delete}/{@code update}）；這裡每個操作
 * 都是獨立的、宣告式的 {@code @GetMapping}/{@code @PostMapping}，URL 路徑本身
 * 就說明了這支方法在做什麼，不需要額外的 action 參數分派邏輯。</p>
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    /** 商品業務邏輯層，由 Spring 容器注入。 */
    private final ProductService productService;

    /**
     * 建構子注入 {@link ProductService}。
     *
     * @param productService 由容器注入的商品 Service
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 顯示商品列表頁。
     *
     * @param model 視圖資料容器，Spring MVC 會自動注入
     * @return 邏輯視圖名稱 {@code productList}
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "productList";
    }

    /**
     * 顯示「新增商品」表單（空白表單）。
     *
     * @return 邏輯視圖名稱 {@code productForm}
     */
    @GetMapping("/new")
    public String newForm() {
        return "productForm";
    }

    /**
     * 顯示「編輯商品」表單，帶入既有資料。
     *
     * @param id    要編輯的商品主鍵
     * @param model 視圖資料容器
     * @return 邏輯視圖名稱 {@code productForm}
     */
    @GetMapping("/edit")
    public String editForm(@RequestParam Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "productForm";
    }

    /**
     * 新增商品。{@code @ModelAttribute} 會把表單欄位（name、price）自動綁定到
     * {@link Product}，不用像 legacy-jsp-servlet-crud 自己呼叫
     * {@code request.getParameter(...)} 逐一取值再手動 set。
     *
     * @param product 從表單綁定出的商品資料
     * @return 重導向到商品列表（PRG：Post/Redirect/Get，避免重新整理時重複送出表單）
     */
    @PostMapping
    public String create(@ModelAttribute Product product) {
        productService.create(product);
        return "redirect:/products";
    }

    /**
     * 更新商品。
     *
     * @param product 從表單綁定出的商品資料（須含有效的 id）
     * @return 重導向到商品列表
     */
    @PostMapping("/update")
    public String update(@ModelAttribute Product product) {
        productService.update(product);
        return "redirect:/products";
    }

    /**
     * 刪除商品。
     *
     * @param id 要刪除的商品主鍵
     * @return 重導向到商品列表
     */
    @PostMapping("/delete")
    public String delete(@RequestParam Long id) {
        productService.delete(id);
        return "redirect:/products";
    }
}
