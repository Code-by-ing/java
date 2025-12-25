package org.example.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.constant.MessageConstant;
import org.example.domain.dto.UserRegisterDTO;
import org.example.domain.dto.UserResetPassWordDTO;
import org.example.domain.entity.Category;
import org.example.domain.entity.Note;
import org.example.domain.vo.UserInfo;
import org.example.mapper.CategoryMapper;
import org.example.service.EmailService;
import org.example.service.ICategoryService;
import org.example.service.MinioService;
import org.example.util.JwtUtil;
import org.example.constant.JwtClaimsConstant;
import org.example.domain.dto.UserloginDTO;
import org.example.domain.entity.TbUser;
import org.example.mapper.TbUserMapper;
import org.example.result.Result;
import org.example.service.ITbUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.util.ThreadLocalUtil;
import org.example.util.TypeConversionUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author author
 * @since 2025-12-05
 */
@Service
@CacheConfig(cacheNames = "userCache")
public class TbUserServiceImpl extends ServiceImpl<TbUserMapper, TbUser> implements ITbUserService {

    @Autowired
    private TbUserMapper tbUserMapper;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private MinioService minioService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    @Override
    @CacheEvict(cacheNames = "userCache", allEntries = true)
    public Result uploadAvatar(String coverUrl) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Object userIdObj = map.get(JwtClaimsConstant.USER_ID);
        Long userId = TypeConversionUtil.toLong(userIdObj);

        TbUser user = tbUserMapper.selectById(userId);
        String userAvatar = user.getCoverUrl();
        if (userAvatar != null && !userAvatar.isEmpty()) {
            minioService.deleteFile(userAvatar);
        }
        if (coverUrl == null){
            return Result.error("头像为空");
        }

        System.out.println("coverUrl: " + coverUrl);
        System.out.println("userId: " + userId);

        LambdaUpdateWrapper<TbUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(TbUser::getCoverUrl, coverUrl)
                .eq(TbUser::getId, userId);

        int rows = tbUserMapper.update(null, updateWrapper);

        System.out.println(rows);
        if (rows > 0) {
            System.out.println("更新成功，影响行数：" + rows);
        } else {
            System.out.println("更新失败，未匹配到数据或SQL错误");
        }

        return Result.success(MessageConstant.UPDATE + MessageConstant.SUCCESS);

    }

    @Override
    public Result login(UserloginDTO userloginDTO) {
        TbUser user = tbUserMapper.selectOne(new QueryWrapper<TbUser>()
                .eq("email",userloginDTO.getEmail()));
        if(user == null){
            return Result.error("用户不存在");
        }
        if(DigestUtils.md5DigestAsHex(userloginDTO.getPassword().getBytes()).equals(user.getPassword())){
            Map<String,Object> claims = new HashMap<>();
            claims.put(JwtClaimsConstant.USER_ID, user.getId());
            claims.put(JwtClaimsConstant.USERNAME, user.getUserName());
            claims.put(JwtClaimsConstant.EMAIL, user.getEmail());

            String token = JwtUtil.generateToken(claims);

            stringRedisTemplate.opsForValue().set(token, token, 6, TimeUnit.HOURS);

            System.err.println(token);

            UserInfo userInfo = new UserInfo();
            BeanUtils.copyProperties(user, userInfo);
            userInfo.setToken(token);

            return Result.success(userInfo);
        }else {
            return Result.error("密码错误");
        }
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "userCache", allEntries = true)
    public Result register(UserRegisterDTO userRegisterDTO) {

        stringRedisTemplate.delete("verificationCode:" + userRegisterDTO.getEmail());

        TbUser userByUsername = tbUserMapper.selectOne(new QueryWrapper<TbUser>().eq("user_name", userRegisterDTO.getUsername()));
        if (userByUsername != null) {
            return Result.error(MessageConstant.USERNAME + MessageConstant.ALREADY_EXISTS);
        }

        TbUser userByEmail = tbUserMapper.selectOne(new QueryWrapper<TbUser>().eq("email", userRegisterDTO.getEmail()));
        if (userByEmail != null) {
            return Result.error(MessageConstant.EMAIL + MessageConstant.ALREADY_EXISTS);
        }

        String passwordMD5 = DigestUtils.md5DigestAsHex(userRegisterDTO.getPassword().getBytes());
        TbUser user = new TbUser();
        user.setUserName(userRegisterDTO.getUsername());
        user.setPassword(passwordMD5);
        user.setEmail(userRegisterDTO.getEmail());

        //判断昵称是否已存在
        QueryWrapper<TbUser> countWrapper = new QueryWrapper<>();
        countWrapper.eq("user_name", user.getId());
        long usernameCount = tbUserMapper.selectCount(countWrapper);

        if (usernameCount == 1) {
            return Result.error("昵称已被注册");
        }

        if (tbUserMapper.insert(user) == 0) {
            return Result.error(MessageConstant.REGISTER + MessageConstant.FAILED);
        }


        Long userId = tbUserMapper.selectIdByEmail(user.getEmail());
        Category category = new Category();
        category.setUserId(userId);
        System.out.println("userId: " + userId);
        category.setCategoryName("暂无分类");
        System.out.println("category: " + category);
        categoryService.addCategory(category);

        return Result.success(MessageConstant.REGISTER + MessageConstant.SUCCESS);
    }

    @Override
    public boolean verifyVerificationCode(String email, String verificationCode) {
        String storedCode = stringRedisTemplate.opsForValue().get("verificationCode:" + email);
        return storedCode != null && storedCode.equals(verificationCode);
    }

    @Override
    public Result sendVerificationCode(String email) {
        String verificationCode = emailService.sendVerificationCodeEmail(email);
        stringRedisTemplate.delete("verificationCode:" + email);
        if (verificationCode == null) {
            return Result.error(MessageConstant.EMAIL_SEND_FAILED);
        }

        // 将验证码存储到Redis中，设置过期时间为5分钟
        stringRedisTemplate.opsForValue().set("verificationCode:" + email, verificationCode, 5, TimeUnit.MINUTES);
        return Result.success(MessageConstant.EMAIL_SEND_SUCCESS);
    }

    @Override
    public Result saveInfo(TbUser tbUser) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Long userId = TypeConversionUtil.toLong(map.get(JwtClaimsConstant.USER_ID));
        tbUser.setId(userId);

        //判断昵称是否和原来相同
        String orginName = tbUserMapper.selectNameByid(userId);
        if (tbUser.getUserName().equals(orginName)) {
            tbUserMapper.updateById(tbUser);
            return Result.success();
        }

        //判断昵称是否已存在
        QueryWrapper<TbUser> countWrapper = new QueryWrapper<>();
        countWrapper.eq("user_name", tbUser.getUserName());
        long usernameCount = tbUserMapper.selectCount(countWrapper);

        if (usernameCount == 1) {
            return Result.error("昵称已被注册");
        }

        tbUserMapper.updateById(tbUser);
        return Result.success();
    }

    @Override
    public Result<List<String>> getLocationStat() {
        List<String> locationList = tbUserMapper.selectObjs(
                        new QueryWrapper<TbUser>()
                                .select("DISTINCT province_name")
                                .isNotNull("province_name")
                ).stream()
                .map(obj -> (String) obj)               // 转换为String
                .collect(Collectors.toList());

        return Result.success(locationList);
    }

    @Override
    public Result logout(String token) {
        // 注销token
        Boolean result = stringRedisTemplate.delete(token);
        if (result != null && result) {
            return Result.success(MessageConstant.LOGOUT + MessageConstant.SUCCESS);
        } else {
            return Result.error(MessageConstant.LOGOUT + MessageConstant.FAILED);
        }
    }

    @Override
    public Result resetPassword(UserResetPassWordDTO userResetPassWordDTO) {
         stringRedisTemplate.delete("verificationCode:" + userResetPassWordDTO.getEmail());

         String passwordMD5 = DigestUtils.md5DigestAsHex(userResetPassWordDTO.getNewPassword().getBytes());
         TbUser user = new TbUser();
         user.setPassword(passwordMD5);
         user.setEmail(userResetPassWordDTO.getEmail());
         if (tbUserMapper.update(user, new QueryWrapper<TbUser>().eq("email", user.getEmail())) == 1) {
             return Result.success();
         } else {
             return Result.error();
         }
    }


}
