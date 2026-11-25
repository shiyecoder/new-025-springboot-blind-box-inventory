package com.blindbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindbox.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/** SysRole Mapper（单表 CRUD 由 MyBatis-Plus 提供，复杂查询见各 Service） */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}
