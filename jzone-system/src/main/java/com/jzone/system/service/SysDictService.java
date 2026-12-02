package com.jzone.system.service;

import com.jzone.common.pojo.PageResult;
import com.jzone.system.dto.SysDictItemDTO;
import com.jzone.system.dto.SysDictTypeDTO;
import com.jzone.system.dto.SysDictTypeQueryDTO;
import com.jzone.system.vo.SysDictItemVO;
import com.jzone.system.vo.SysDictTypeVO;

import java.util.List;

public interface SysDictService {

    PageResult<SysDictTypeVO> pageType(SysDictTypeQueryDTO query);

    void createType(SysDictTypeDTO dto);

    void updateType(Long id, SysDictTypeDTO dto);

    void deleteType(Long id);

    List<SysDictItemVO> listItemsByType(String dictType);

    List<SysDictItemVO> listEnabledItemsByType(String dictType);

    void createItem(SysDictItemDTO dto);

    void updateItem(Long id, SysDictItemDTO dto);

    void deleteItem(Long id);

    void refreshDictCache(String dictType);
}
