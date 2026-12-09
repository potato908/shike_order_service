package com.hope.runner;

import com.hope.common.util.SnowflakeUtil;
import com.hope.domain.Role;
import com.hope.domain.User;
import com.hope.domain.UserRole;
import com.hope.mapper.RoleMapper;
import com.hope.mapper.UserMapper;
import com.hope.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j
public class InitAdminRunner implements CommandLineRunner {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final SnowflakeUtil snowflakeUtil;

    @Override
    public void run(String... args) throws Exception {
        // 初始化三个基础角色
        initRole("ADMIN", "平台管理员");
        initRole("MERCHANT", "商家");
        initRole("USER", "普通用户");

        // 2. 初始化 admin 用户 + 绑定管理员角色
        String adminUsername = "admin";
        User existUser = userMapper.getUserByUsername(adminUsername);
        if (existUser == null) {
            Long adminId = snowflakeUtil.nextId();
            String pwdHash = passwordEncoder.encode("Admin@123");
            User admin = new User();
            admin.setId(adminId);
            admin.setUsername(adminUsername);
            admin.setPassword(pwdHash);
            admin.setNickname("超级管理员");
            admin.setStatus(1);
            admin.setIsDeleted(0);
            userMapper.insertUser(admin);

            // 获取 ADMIN 角色
            Long roleId = roleMapper.selectRoleIdByCode("ADMIN");
            // 插入用户角色关联
            UserRole ur = new UserRole();
            Long userRoleId = snowflakeUtil.nextId();
            ur.setUserId(admin.getId());
            ur.setRoleId(roleId);
            ur.setId(userRoleId);
            userRoleMapper.insertUserRole(ur);

            log.info(" 初始管理员账号创建成功：admin / Admin@123");
        }
    }

    private void initRole(String code, String name) {
        Role role = roleMapper.getByRoleCode(code);
        if (role == null) {
            Role r = new Role();
            Long roleId = snowflakeUtil.nextId();
            r.setRoleCode(code);
            r.setRoleName(name);
            r.setId(roleId);
            roleMapper.insert(r);
            log.info("初始化角色：{}", code);
        }
    }
}


