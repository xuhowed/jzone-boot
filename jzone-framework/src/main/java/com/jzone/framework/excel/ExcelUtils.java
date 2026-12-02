package com.jzone.framework.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * EasyExcel 工具类
 *
 * 大数据量导出使用 writeWithBatch，分批写入防止 OOM。
 * 每批建议 1000~5000 条，由调用方通过 batchFetcher 控制。
 */
@Slf4j
public class ExcelUtils {

    /**
     * 简单导出（数据量 < 5000 条时使用）
     */
    public static <T> void export(HttpServletResponse response,
                                  String fileName,
                                  Class<T> clazz,
                                  List<T> data) throws IOException {
        setResponseHeader(response, fileName);
        EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("Sheet1")
                .doWrite(data);
    }

    /**
     * 分批流式导出（大数据量，防 OOM）
     *
     * @param batchFetcher (pageNum, pageSize) -> List<T>，返回空列表时停止
     */
    public static <T> void exportWithBatch(HttpServletResponse response,
                                           String fileName,
                                           Class<T> clazz,
                                           int batchSize,
                                           BiConsumer<Integer, List<T>> batchFetcher) throws IOException {
        setResponseHeader(response, fileName);
        try (var excelWriter = EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .build()) {
            var sheet = EasyExcel.writerSheet("Sheet1").build();
            int pageNum = 1;
            while (true) {
                List<T> batch = new java.util.ArrayList<>();
                batchFetcher.accept(pageNum, batch);
                if (batch.isEmpty()) break;
                excelWriter.write(batch, sheet);
                if (batch.size() < batchSize) break;
                pageNum++;
            }
        }
    }

    private static void setResponseHeader(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedName + ".xlsx");
    }
}
