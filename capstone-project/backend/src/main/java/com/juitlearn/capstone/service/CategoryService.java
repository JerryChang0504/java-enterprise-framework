package com.juitlearn.capstone.service;

import com.juitlearn.capstone.dto.CategoryRequest;
import com.juitlearn.capstone.dto.CategoryResponse;
import com.juitlearn.capstone.entity.Category;
import com.juitlearn.capstone.exception.ConflictException;
import com.juitlearn.capstone.exception.NotFoundException;
import com.juitlearn.capstone.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 分類的查詢（公開）與後台管理。 */
@Service
public class CategoryService {

    /** 分類資料存取。 */
    private final CategoryRepository categories;

    /**
     * 建立服務。
     *
     * @param categories 分類資料存取
     */
    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    /**
     * 列出全部分類。
     *
     * @return 分類清單（依 id）
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categories.findAllByOrderByIdAsc().stream().map(CategoryResponse::from).toList();
    }

    /**
     * 後台：新增分類。
     *
     * @param req 分類資料
     * @return 新分類
     * @throws ConflictException 名稱已存在時
     */
    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        String name = req.getName().trim();
        if (categories.existsByName(name)) {
            throw new ConflictException("分類「" + name + "」已存在");
        }
        return CategoryResponse.from(categories.save(new Category(null, name)));
    }

    /**
     * 後台：修改分類名稱。
     *
     * @param id 分類 id
     * @param req 新名稱
     * @return 修改後分類
     * @throws NotFoundException 找不到分類時
     * @throws ConflictException 名稱已被別的分類使用時
     */
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest req) {
        Category c = categories.findById(id).orElseThrow(() -> new NotFoundException("找不到分類"));
        String name = req.getName().trim();
        if (categories.existsByNameAndIdNot(name, id)) {
            throw new ConflictException("分類「" + name + "」已存在");
        }
        c.setName(name);
        return CategoryResponse.from(c);
    }

    /**
     * 後台：刪除分類。使用中的分類也能刪，會先從所有商品上拿掉（商品本身不受影響）。
     *
     * @param id 分類 id
     * @throws NotFoundException 找不到分類時
     */
    @Transactional
    public void delete(Long id) {
        Category c = categories.findById(id).orElseThrow(() -> new NotFoundException("找不到分類"));
        categories.detachFromProducts(id);
        categories.delete(c);
    }
}
