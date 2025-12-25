package org.example.service;

import org.example.domain.entity.Category;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.result.Result;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
public interface ICategoryService extends IService<Category> {


    Result<List<Category>> showList(Long id);


    Result delete(Long id, Long userId);

    Result addCategory(Category category);
}
