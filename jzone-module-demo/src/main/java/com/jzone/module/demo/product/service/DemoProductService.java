package com.jzone.module.demo.product.service;

import com.jzone.common.pojo.PageResult;
import com.jzone.module.demo.product.dto.DemoProductDTO;
import com.jzone.module.demo.product.dto.DemoProductQueryDTO;
import com.jzone.module.demo.product.vo.DemoProductVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

public interface DemoProductService {

    PageResult<DemoProductVO> page(DemoProductQueryDTO query);

    DemoProductVO getById(Long id);

    void create(DemoProductDTO dto);

    void update(Long id, DemoProductDTO dto);

    void delete(Long id);

    void export(DemoProductQueryDTO query, HttpServletResponse response);

    void importExcel(MultipartFile file);

    void downloadTemplate(HttpServletResponse response);
}
