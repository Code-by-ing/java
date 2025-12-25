package org.example.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.constant.MessageConstant;
import org.example.domain.entity.Category;
import org.example.mapper.CategoryMapper;
import org.example.result.Result;
import org.example.service.ICategoryService;
import org.example.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ICategoryService iCategoryService;

    @GetMapping("/list")
    public Result<List<Category>> list(@RequestParam Long id) {
        return iCategoryService.showList(id);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Category category) {
        return iCategoryService.addCategory(category);
    }


    @DeleteMapping()
    public Result delete(
            @RequestParam Long id,
            @RequestParam Long userId
    ) {

       return iCategoryService.delete(id, userId);
    }

    @PutMapping("/update")
    public Result update(@RequestBody Category category) {
        int update = categoryMapper.updateById(category);
        if (update == 1) {
            return Result.success();
        }
        return Result.error();
    }

    @GetMapping("/getName/{id}")
    public Result<String> getName(@PathVariable Long id) {
        Category category = categoryMapper.selectById(id);
        return Result.success(MessageConstant.SUCCESS,category.getCategoryName());
    }
}
