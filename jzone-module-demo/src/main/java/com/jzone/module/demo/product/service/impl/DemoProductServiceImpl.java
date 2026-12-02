package com.jzone.module.demo.product.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jzone.common.exception.BusinessException;
import com.jzone.common.pojo.PageResult;
import com.jzone.framework.excel.ExcelUtils;
import com.jzone.module.demo.product.convert.DemoProductConvert;
import com.jzone.module.demo.product.dto.DemoProductDTO;
import com.jzone.module.demo.product.dto.DemoProductQueryDTO;
import com.jzone.module.demo.product.entity.DemoProductPO;
import com.jzone.module.demo.product.excel.DemoProductExcelVO;
import com.jzone.module.demo.product.mapper.DemoProductMapper;
import com.jzone.module.demo.product.service.DemoProductService;
import com.jzone.module.demo.product.vo.DemoProductVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DemoProductServiceImpl implements DemoProductService {

    private static final int EXPORT_BATCH_SIZE = 1000;

    private final DemoProductMapper productMapper;
    private final DemoProductConvert productConvert;

    @Override
    public PageResult<DemoProductVO> page(DemoProductQueryDTO query) {
        Page<DemoProductPO> page = query.toPage();
        productMapper.selectPage(page, buildQueryWrapper(query));
        return PageResult.of(page, productConvert.toVOList(page.getRecords()));
    }

    @Override
    public DemoProductVO getById(Long id) {
        DemoProductPO product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return productConvert.toVO(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(DemoProductDTO dto) {
        ensureProductCodeUnique(null, dto.getProductCode());
        productMapper.insert(productConvert.toEntity(dto));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, DemoProductDTO dto) {
        DemoProductPO product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        ensureProductCodeUnique(id, dto.getProductCode());
        productConvert.updateEntity(dto, product);
        productMapper.updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        DemoProductPO product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        productMapper.deleteById(id);
    }

    @Override
    public void export(DemoProductQueryDTO query, HttpServletResponse response) {
        try {
            ExcelUtils.exportWithBatch(response, "商品数据", DemoProductExcelVO.class, EXPORT_BATCH_SIZE,
                    (pageNum, batch) -> {
                        Page<DemoProductPO> page = new Page<>(pageNum, EXPORT_BATCH_SIZE);
                        productMapper.selectPage(page, buildQueryWrapper(query));
                        batch.addAll(productConvert.toExcelVOList(page.getRecords()));
                    });
        } catch (IOException e) {
            throw new BusinessException("商品导出失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)
                || !(filename.endsWith(".xlsx") || filename.endsWith(".xls"))) {
            throw new BusinessException("仅支持 Excel 文件");
        }

        List<DemoProductExcelVO> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(DemoProductExcelVO.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            throw new BusinessException("文件读取失败：" + e.getMessage());
        }

        if (CollectionUtils.isEmpty(rows)) {
            throw new BusinessException("导入数据为空");
        }

        Set<String> importCodes = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            DemoProductExcelVO row = rows.get(i);
            DemoProductPO product = toProduct(row, i + 2);
            if (!importCodes.add(product.getProductCode())) {
                throw new BusinessException("第" + (i + 2) + "行商品编号在导入文件中重复：" + product.getProductCode());
            }
            ensureProductCodeUnique(null, product.getProductCode());
            productMapper.insert(product);
        }
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        DemoProductExcelVO sample = new DemoProductExcelVO();
        sample.setProductCode("P001");
        sample.setProductName("示例商品");
        sample.setCategory("数码外设");
        sample.setPrice(new BigDecimal("99.90"));
        sample.setStock(100);
        sample.setStatusName("上架");
        sample.setRemark("示例备注");
        try {
            ExcelUtils.export(response, "商品导入模板", DemoProductExcelVO.class, List.of(sample));
        } catch (IOException e) {
            throw new BusinessException("模板下载失败：" + e.getMessage());
        }
    }

    private LambdaQueryWrapper<DemoProductPO> buildQueryWrapper(DemoProductQueryDTO query) {
        return new LambdaQueryWrapper<DemoProductPO>()
                .like(StringUtils.hasText(query.getProductName()), DemoProductPO::getProductName, query.getProductName())
                .like(StringUtils.hasText(query.getProductCode()), DemoProductPO::getProductCode, query.getProductCode())
                .eq(StringUtils.hasText(query.getCategory()), DemoProductPO::getCategory, query.getCategory())
                .eq(query.getStatus() != null, DemoProductPO::getStatus, query.getStatus())
                .orderByDesc(DemoProductPO::getCreateTime);
    }

    private DemoProductPO toProduct(DemoProductExcelVO row, int rowNum) {
        String productCode = trimToNull(row.getProductCode());
        String productName = trimToNull(row.getProductName());
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(productName)) {
            throw new BusinessException("第" + rowNum + "行商品编号或名称不能为空");
        }
        if (row.getPrice() != null && row.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("第" + rowNum + "行价格不能为负数");
        }
        if (row.getStock() != null && row.getStock() < 0) {
            throw new BusinessException("第" + rowNum + "行库存不能为负数");
        }

        DemoProductPO product = new DemoProductPO();
        product.setProductCode(productCode);
        product.setProductName(productName);
        product.setCategory(trimToNull(row.getCategory()));
        product.setPrice(row.getPrice());
        product.setStock(row.getStock());
        product.setStatus(parseStatus(row.getStatusName()));
        product.setRemark(trimToNull(row.getRemark()));
        return product;
    }

    private Integer parseStatus(String statusName) {
        String value = trimToNull(statusName);
        if ("下架".equals(value) || "0".equals(value)) {
            return 0;
        }
        return 1;
    }

    private void ensureProductCodeUnique(Long currentId, String productCode) {
        Long count = productMapper.selectCount(new LambdaQueryWrapper<DemoProductPO>()
                .eq(DemoProductPO::getProductCode, productCode)
                .ne(currentId != null, DemoProductPO::getId, currentId));
        if (count > 0) {
            throw new BusinessException("商品编号已存在");
        }
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
