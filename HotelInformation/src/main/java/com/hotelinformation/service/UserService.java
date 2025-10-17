package com.hotelinformation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotelinformation.config.AppConsts;
import com.hotelinformation.entity.User;
import com.hotelinformation.mapper.UserMapper;
import com.hotelinformation.utils.UserFriendlyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ${author}
 * @since 2025-03-14
 */
@Service
public class UserService {

    @Autowired
    UserMapper userMapper;

    public User login(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getPassword, password));
        UserFriendlyException.throwException(user == null, "用户名或密码错误!");
        return user;
    }

    public Page<User> getUserList(Integer currentPage, Integer pageSize) {
        Page<User> userPage = new Page<>(currentPage, pageSize);
        return userMapper.selectPage(userPage, null);
    }


    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    public boolean ruleStr(String str) {
        return str.length() < 4;
    }

    public Page<User> addUser(User user) {
        //验证用户名密码
        UserFriendlyException.throwException(ruleStr(user.getUsername()), "用户名长度不能小于4!");
        //设置初始密码
        user.setPassword("123456");
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        UserFriendlyException.throwException(u != null, "此用户名已被注册，请重新输入!");
        userMapper.insert(user);
        Page<User> userPage = new Page<>(1, 5);
        return userMapper.selectPage(userPage, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public Page<User> deleteUser(Integer userId) {
        userMapper.deleteById(userId);

        //删除用户对应的信息

        Page<User> userPage = new Page<>(1, 5);
        return userMapper.selectPage(userPage, null);
    }

    public List<User> searchUser(String name, String phone) {
        QueryWrapper<User> w = new QueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            w.like("name", name);
        }
        if (StringUtils.isNotBlank(phone)) {
            w.eq("phone", phone);
        }
        return userMapper.selectList(w);
    }

    public Page<User> resetPassword(Integer userId) {
        User user = userMapper.selectById(userId);
        user.setPassword("123456");
        userMapper.updateById(user);
        Page<User> userPage = new Page<>(1, 5);
        return userMapper.selectPage(userPage, null);
    }

    public String uploadAvatar(MultipartFile file) {
        File fileDir = new File(AppConsts.IMAGE_PATH);
        if (!fileDir.exists()) {
            //如果没有目录应该创建目录
            fileDir.mkdirs();
        }
        //获取图片后缀
        String fileSuffix = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf("."));
        //生成随机的文件名称 防止重复
        String uuid = UUID.randomUUID().toString().replace("-", "");
        //生成文件保存位置名称
        String path = AppConsts.IMAGE_PATH + uuid + fileSuffix;
        //文件实现上传
        try {
            file.transferTo(new File(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
        //返回文件访问地址
        return AppConsts.ACCESS_PATH + uuid + fileSuffix;
    }

    public String updateMyAvatar(MultipartFile file, Integer userId) {
        String avatar = uploadAvatar(file);
        User user = userMapper.selectById(userId);
        user.setAvatar(avatar);
        userMapper.updateById(user);
        return avatar;
    }

    public void updateMyInfo(User user) {
        userMapper.updateById(user);
    }

    //用户注册
    public void register(User user) {
        //验证用户名密码
        UserFriendlyException.throwException(ruleStr(user.getUsername()), "用户名长度不能小于4!");
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        UserFriendlyException.throwException(u != null, "此用户名已被注册，请重新输入!");
        //设置初始密码
        user.setPassword("123456");
        //设置初始头像
        if (user.getSex() == 1) {
            user.setAvatar(AppConsts.NAN_IMAGE);
        } else {
            user.setAvatar(AppConsts.NV_IMAGE);
        }
        userMapper.insert(user);
    }

    public List<User> getAllUser() {
        return userMapper.selectList(null);
    }
}
