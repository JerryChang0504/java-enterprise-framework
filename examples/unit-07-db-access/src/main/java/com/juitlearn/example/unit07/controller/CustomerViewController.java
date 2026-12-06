package com.juitlearn.example.unit07.controller;

import com.juitlearn.example.unit07.repository.CustomerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 瀏覽器可直接操作的 JSP 畫面，跟 {@link CustomerController}（REST API，
 * 路徑 /customers）並存，共用同一個以 JdbcTemplate 實作的 CustomerRepository。
 */
@Controller
public class CustomerViewController {

    /** 客戶資料存取物件，與 {@link CustomerController} 共用同一份實例。 */
    private final CustomerRepository customerRepository;

    /**
     * 以建構子注入 {@link CustomerRepository}。
     *
     * @param customerRepository 客戶資料存取物件
     */
    public CustomerViewController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * 顯示客戶列表畫面。
     *
     * @param model 用來把資料傳給 JSP 的 Model
     * @return 視圖名稱 customerList（對應 customerList.jsp）
     */
    @GetMapping("/web/customers")
    String list(Model model) {
        model.addAttribute("customers", customerRepository.findAll());
        return "customerList";
    }

    /**
     * 顯示新增客戶的表單畫面。
     *
     * @return 視圖名稱 customerForm（對應 customerForm.jsp）
     */
    @GetMapping("/web/customers/new")
    String newForm() {
        return "customerForm";
    }

    /**
     * 處理表單送出的新增客戶請求，完成後導回列表頁（Post/Redirect/Get）。
     *
     * @param name  表單輸入的客戶姓名
     * @param phone 表單輸入的客戶電話
     * @return 重新導向到客戶列表頁
     */
    @PostMapping("/web/customers")
    String create(@RequestParam String name, @RequestParam String phone) {
        customerRepository.insert(name, phone);
        return "redirect:/web/customers";
    }

    /**
     * 刪除指定 id 的客戶，完成後導回列表頁。
     *
     * @param id 要刪除的客戶 id
     * @return 重新導向到客戶列表頁
     */
    @PostMapping("/web/customers/{id}/delete")
    String delete(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return "redirect:/web/customers";
    }
}
