package org.example.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Select;
import org.example.domain.entity.Category;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
public interface CategoryMapper extends BaseMapper<Category> {

    @Select("select id,category_name from category where user_id = #{id}")
    List<Category> listById(Long id);

}
