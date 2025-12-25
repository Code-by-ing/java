package org.example.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.domain.entity.Category;
import org.example.domain.entity.Note;
import org.example.mapper.CategoryMapper;
import org.example.mapper.NoteMapper;
import org.example.result.Result;
import org.example.service.ICategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    @Autowired
    private CategoryMapper categoryMapper;


    @Autowired
    private NoteMapper noteMapper;

    @Override
    public Result<List<Category>> showList(Long id) {
        if(id == null){
            return Result.error();
        }
        List<Category> categoryList = categoryMapper.listById(id);
        return Result.success(categoryList);
    }


    @Override
    @Transactional
    public Result delete(Long id, Long userId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getId, id)
                .eq(Category::getUserId, userId);

        LambdaQueryWrapper<Note> note = new LambdaQueryWrapper<>();
        note.eq(Note::getUserId, userId).eq(Note::getTypeId, id);

        System.out.println(noteMapper.selectCount(note));
        if(noteMapper.selectCount(note) >= 1){
            return Result.error("删除失败，该分类下还存在云记");
        }

        int remove = categoryMapper.delete(wrapper);
        if (remove == 1) {
            return Result.success();
        }
        return Result.error();
    }

    @Override
    public Result addCategory(Category category) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getCategoryName, category.getCategoryName());
        wrapper.eq(Category::getUserId, category.getUserId());

        if (categoryMapper.selectCount(wrapper) >= 1){
            return Result.error("添加失败，该分类已存在");
        }

        int save = categoryMapper.insert(category);
        if (save == 1) {
            return Result.success();
        }
        return Result.error();
    }
}
