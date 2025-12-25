package org.example.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.example.constant.JwtClaimsConstant;
import org.example.constant.MessageConstant;
import org.example.domain.dto.UserRegisterDTO;
import org.example.domain.dto.UserResetPassWordDTO;
import org.example.domain.dto.UserloginDTO;
import org.example.domain.entity.Category;
import org.example.domain.entity.Note;
import org.example.domain.entity.TbUser;
import org.example.domain.vo.LocationVO;
import org.example.domain.vo.UserInfo;
import org.example.mapper.TbUserMapper;
import org.example.result.Result;
import org.example.service.ICategoryService;
import org.example.service.ITbUserService;
import org.example.service.MinioService;
import org.example.util.ThreadLocalUtil;
import org.example.util.TypeConversionUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author author
 * @since 2025-12-05
 */
@RestController
@RequestMapping("/user")
public class TbUserController {

    @Autowired
    private ITbUserService tbUserService;

    @Autowired
    private MinioService minioService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private TbUserMapper tbUserMapper;

    @PostMapping("/uploadCover")
    public Result uploadAvatar(@RequestParam("cover") MultipartFile coverUrl) {
        String cover = minioService.uploadFile(coverUrl, "cover");
        return tbUserService.uploadAvatar(cover);
    }

    @PostMapping("/login")
    public Result login(@RequestBody UserloginDTO userloginDTO) {
        return tbUserService.login(userloginDTO);
    }

    @PostMapping("/register")
    public Result register(@RequestBody @Valid UserRegisterDTO userRegisterDTO) {
        // 验证验证码是否正确
        boolean isCodeValid = tbUserService.verifyVerificationCode(userRegisterDTO.getEmail(), userRegisterDTO.getVerificationCode());
        if (!isCodeValid) {
            return Result.error(MessageConstant.VERIFICATION_CODE + MessageConstant.INVALID);
        }

        Long userId = tbUserMapper.selectIdByEmail(userRegisterDTO.getEmail());

        return tbUserService.register(userRegisterDTO);
    }
    @GetMapping("/sendRegisterCode")
    public Result sendVerificationCode(@RequestParam @Email String email) {
        return tbUserService.sendVerificationCode(email);
    }

    @GetMapping("/getUserInfo")
    public Result<UserInfo> getUserInfo() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Object userIdObj = map.get(JwtClaimsConstant.USER_ID);
        Long userId = TypeConversionUtil.toLong(userIdObj);
        TbUser user = tbUserMapper.selectById(userId);
        UserInfo userVO = new UserInfo();
        BeanUtils.copyProperties(user, userVO);

        return Result.success(userVO);
    }

    @PostMapping("/save")
    public Result save(@RequestBody TbUser tbUser) {
        return tbUserService.saveInfo(tbUser);
    }

    @GetMapping("/location/stat")
    public Result<List<String>> getLocationStat() {
        return tbUserService.getLocationStat();
    }


    @PostMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String token) {
        return tbUserService.logout(token);
    }

    @PostMapping("/resetPassword")
    public Result resetPassword(@RequestBody UserResetPassWordDTO userResetPassWordDTO) {
        // 验证验证码是否正确
        boolean isCodeValid = tbUserService.verifyVerificationCode(userResetPassWordDTO.getEmail(), userResetPassWordDTO.getVerificationCode());
        if (!isCodeValid) {
            return Result.error(MessageConstant.VERIFICATION_CODE + MessageConstant.INVALID);
        }

        Long userId = tbUserMapper.selectIdByEmail(userResetPassWordDTO.getEmail());
        return tbUserService.resetPassword(userResetPassWordDTO);
    }

}
