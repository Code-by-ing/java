package org.example.mapper;

import org.apache.ibatis.annotations.Select;
import org.example.domain.entity.TbUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author author
 * @since 2025-12-05
 */
public interface TbUserMapper extends BaseMapper<TbUser> {

    @Select("select user_name from tb_user where id = #{userId}")
    String selectNameByid(Long userId);

    @Select("select id from tb_user where email = #{email}")
    Long selectIdByEmail(String email);
}
