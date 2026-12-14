package com.hope.mapper;

import com.hope.domain.UserAddress;
import com.hope.vo.UserAddressVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收货地址
 */
@Mapper
public interface UserAddressMapper {

    List<UserAddressVO> selectByUserId(@Param("userId") Long userId);

    UserAddress selectById(@Param("id") Long id);

    int countByUserId(@Param("userId") Long userId);

    int insert(UserAddress address);

    int update(UserAddress address);

    /** 逻辑删除 */
    int softDelete(@Param("id") Long id, @Param("userId") Long userId);

    /** 清除该用户所有默认标记 */
    int clearDefault(@Param("userId") Long userId);

    /** 设置单条为默认 */
    int setDefault(@Param("id") Long id, @Param("userId") Long userId);

    /** 把某一条设为默认（用于删掉默认地址后自动接管） */
    int setFirstAsDefault(@Param("userId") Long userId);
}
