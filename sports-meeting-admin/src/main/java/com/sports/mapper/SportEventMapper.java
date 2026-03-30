package com.sports.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sports.entity.SportEvent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SportEventMapper extends BaseMapper<SportEvent> {
}