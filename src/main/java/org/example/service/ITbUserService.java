package org.example.service;

import org.example.domain.dto.UserRegisterDTO;
import org.example.domain.dto.UserResetPassWordDTO;
import org.example.domain.dto.UserloginDTO;
import org.example.domain.entity.Note;
import org.example.domain.entity.TbUser;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.domain.vo.LocationVO;
import org.example.result.Result;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author author
 * @since 2025-12-05
 */
public interface ITbUserService extends IService<TbUser> {

    Result uploadAvatar(String coverUrl);

    Result login(UserloginDTO userloginDTO);

    Result register(UserRegisterDTO userRegisterDTO);

    boolean verifyVerificationCode(String email, String verificationCode);

    Result sendVerificationCode(String email);

    Result saveInfo(TbUser tbUser);


    Result<List<String>> getLocationStat();

    Result logout(String token);

    Result resetPassword(UserResetPassWordDTO userResetPassWordDTO);
}
