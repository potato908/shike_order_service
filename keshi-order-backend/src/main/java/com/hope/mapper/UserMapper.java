package com.hope.mapper;

import com.hope.domain.User;
import com.hope.dto.PageMerchantDTO;
import com.hope.dto.UserPageDTO;
import com.hope.vo.MerchantVO;
import com.hope.vo.UserAdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    /**
     * 通过用户名查找用户是否存在
     *
     * @param username
     * @return count
     */
    int countByUsername(String username);


    /**
     * 新增用户
     *
     * @param user
     * @return 影响行数
     */
    int insertUser(User user);

    /**
     * 通过用户名获取用户信息
     *
     * @param username
     * @return User
     */
    User getUserByUsername(String username);


    /**
     * 更新最后一次成功登录的时间
     *
     * @param userId
     * @param lastLoginTime
     * @return 影响行数
     */
    int updateLastLoginTime(Long userId, LocalDateTime lastLoginTime);

    /**
     * 根据用户id获取用户
     *
     * @param userId
     * @return User
     */
    User getUserById(Long userId);

    /**
     * 更新当前用户密码
     *
     * @param passwordHash
     */
    void updatePwd(Long userId, String passwordHash);

    /**
     * 根据用户id更新状态
     *
     * @param userId
     * @param status
     */
    void updateUserStatusById(Long userId, Integer status);


    /**
     * 根据指定信息获取商家列表
     *
     * @param pageMerchantDTO
     * @return ArrayList<Merchant>
     */
    List<MerchantVO> selectMerchantPage(PageMerchantDTO pageMerchantDTO);

    /**
     * 统计满足条件的商家数
     *
     * @param pageMerchantDTO
     * @return count
     */
    Integer countMerchantPage(PageMerchantDTO pageMerchantDTO);

    /**
     * 根据用户id获取商家的信息
     *
     * @param userId
     * @return
     */
    MerchantVO getMerchantDetailById(Long userId);

    /**
     * 获取用户列表
     *
     * @param userPageDTO
     * @param offset
     * @return List<UserAdminVO>
     */
    List<UserAdminVO> selectAdminUserPage(
            @Param("dto") UserPageDTO userPageDTO,
            @Param("offset") Integer offset
    );

    /**
     * 统计符合要求的普通用户数量
     *
     * @param userPageDTO
     * @return
     */
    Integer countAdminUserPage(UserPageDTO userPageDTO);

    /**
     * 获取普通用户的详细信息
     * @param userId
     * @return UserAdminVO
     */
    UserAdminVO selectAdminUserDetailById(Long userId);

    /**
     * 查询未被删除的用户
     * @param userId
     * @return
     */
    User selectUserByIdNotDeleted(Long userId);
}
