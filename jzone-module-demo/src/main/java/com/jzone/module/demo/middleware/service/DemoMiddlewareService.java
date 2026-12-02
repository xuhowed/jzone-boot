package com.jzone.module.demo.middleware.service;

import com.jzone.module.demo.middleware.dto.DemoCacheDTO;
import com.jzone.module.demo.middleware.dto.DemoMqMessageDTO;
import com.jzone.module.demo.middleware.vo.DemoCacheVO;
import com.jzone.module.demo.middleware.vo.DemoConsoleLinkVO;
import com.jzone.module.demo.middleware.vo.DemoFileUploadVO;
import com.jzone.module.demo.middleware.vo.DemoMqMessageVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DemoMiddlewareService {

    List<DemoConsoleLinkVO> listConsoles();

    DemoMqMessageVO sendMqMessage(DemoMqMessageDTO dto);

    List<DemoMqMessageVO> listReceivedMqMessages();

    void clearReceivedMqMessages();

    DemoFileUploadVO uploadFile(MultipartFile file, String folderPath);

    void putCache(DemoCacheDTO dto);

    DemoCacheVO getCache(String cacheKey);

    void evictCache(String cacheKey);
}
