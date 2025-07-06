 package com.dpline.api.utils;

 import com.alibaba.excel.EasyExcel;
 import com.alibaba.excel.ExcelWriter;
 import com.alibaba.excel.write.metadata.WriteSheet;
 import com.alibaba.excel.write.metadata.style.WriteCellStyle;
 import com.alibaba.excel.write.metadata.style.WriteFont;
 import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
 import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
 import com.dpline.api.tablequery.DateConverter;
 import com.dpline.api.tablequery.OriginResultSet;
 import com.dpline.api.tablequery.SqlColumnInfo;
 import com.dpline.api.tablequery.TimestampConverter;
 import com.dpline.common.enums.FileType;
 import com.dpline.common.utils.Asserts;
 import com.dpline.common.utils.JSONUtils;
 import com.google.common.collect.Lists;
 import org.apache.poi.ss.usermodel.HorizontalAlignment;
 import org.apache.poi.ss.usermodel.VerticalAlignment;
 import org.slf4j.Logger;
 import org.slf4j.LoggerFactory;

 import javax.servlet.ServletOutputStream;
 import javax.servlet.http.HttpServletResponse;
 import java.io.IOException;
 import java.io.OutputStream;
 import java.io.UnsupportedEncodingException;
 import java.net.URLEncoder;
 import java.nio.charset.StandardCharsets;
 import java.util.ArrayList;
 import java.util.List;
 import java.util.Objects;
 import java.util.Optional;
 import java.util.stream.Collectors;

 public class SqlQueryDownloadTool {
   private static final Logger log = LoggerFactory.getLogger(SqlQueryDownloadTool.class);
   public static void doDownloadSqlQuery(HttpServletResponse response, OriginResultSet resultSet, String fileName, FileType type, long fileBytesLimit) throws Exception {
     switch (type){
       case JSON:
         doDownloadSqlQueryByJson(response, resultSet, fileName, fileBytesLimit);
         break;
       case XLSX:
         doDownloadSqlQueryByExcel(response, resultSet, fileName);
         break;
       default:
         doDownloadSqlQueryByCsv(response, resultSet, fileName, fileBytesLimit);
     }
   }

   
   public static void doDownloadProfile(HttpServletResponse response, String profile, String fileName) throws IOException {
     ServletOutputStream servletOutputStream = null;
     OutputStream outputStream = null;
     try {
       response.reset();
       response.setContentType("application/octet-stream");
       response.setCharacterEncoding("utf-8");
       try {
         response.setHeader("Content-Disposition", "attachment;filename=" + 
             URLEncoder.encode(fileName, "UTF-8"));
       } catch (UnsupportedEncodingException e) {
         log.info("不支持的编码", e);
       } 
       response.setCharacterEncoding("UTF-8");
       servletOutputStream = response.getOutputStream();
       servletOutputStream.write(profile.getBytes(StandardCharsets.UTF_8));
     } finally {
       if (Objects.nonNull(servletOutputStream)) {
         servletOutputStream.close();
       }
     } 
   }

   public static void doDownloadSqlQueryByExcel(HttpServletResponse response, OriginResultSet resultSet, String fileName) throws Exception {
     ServletOutputStream servletOutputStream = null;
     try {
       response.reset();
       response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
       response.setCharacterEncoding("utf-8");
       try {
         response.setHeader("Content-Disposition", "attachment;filename=" + 
             URLEncoder.encode(fileName, "UTF-8"));
       } catch (UnsupportedEncodingException e) {
         log.info("不支持的编码", e);
       } 
       response.setCharacterEncoding("UTF-8");
       resultSet.getColumns();
       List<List<String>> headers = resultSet.getColumns().stream().map(columnInfo -> {
         return Lists.newArrayList(columnInfo.getColumnName());
       }).collect(Collectors.toList());

       servletOutputStream = response.getOutputStream();

       WriteSheet writeSheet = EasyExcel.writerSheet()
               .registerWriteHandler(writeCellStyle())
               .registerConverter(new TimestampConverter())
               .registerConverter(new DateConverter())
               .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).build();
       ExcelWriter excelWriter = EasyExcel.write(servletOutputStream)
               .head(headers)
               .build();
       
       int flushLine = 0;
       while (resultSet.next()) {
         flushLine++;
         List<List<Object>> datas = new ArrayList<>();
         List<Object> data = resultSet.getRowData();
         datas.add(data);
         
         excelWriter.write(datas, writeSheet);
         
         if (flushLine > 10) {
           servletOutputStream.flush();
           flushLine = 0;
         } 
       } 
       excelWriter.finish();
     } catch (Exception e) {
       log.error("doDownloadSqlQueryByExcel error", e);
     } finally {
       if (Asserts.isNotNull(servletOutputStream)) {
         servletOutputStream.close();
       }
     } 
   }
   public static void doDownloadSqlQueryByJson(HttpServletResponse response, OriginResultSet resultSetOp, String fileName, long fileBytesLimit) throws Exception {
     OutputStreamWrapper outputStream = null;
     try {
       response.reset();
       response.setContentType("application/octet-stream");
       response.setCharacterEncoding("utf-8");
       try {
         response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
       } catch (UnsupportedEncodingException e) {
         log.info("不支持的编码", e);
       } 
       response.setCharacterEncoding("UTF-8");
       outputStream = new OutputStreamWrapper(response.getOutputStream());
 
       
       outputStream.write("{".getBytes(StandardCharsets.UTF_8));
       outputStream.write("\"columns\":".getBytes(StandardCharsets.UTF_8));
       
       List<SqlColumnInfo> heads = resultSetOp.getColumns();
       outputStream.write(JSONUtils.toJsonString(heads).getBytes(StandardCharsets.UTF_8));
       
       outputStream.write(",\"datas\":[".getBytes(StandardCharsets.UTF_8));
       
       while (resultSetOp.next()) {
         List<Object> data = resultSetOp.getRowData();
         outputStream.write(JSONUtils.toJsonString(data).getBytes(StandardCharsets.UTF_8));
         if (!resultSetOp.isLast()) {
           outputStream.write(",".getBytes(StandardCharsets.UTF_8));
         }
         if (outputStream.wroteBytes >= fileBytesLimit) {
           break;
         }
       } 
       outputStream.write("]}".getBytes(StandardCharsets.UTF_8));
     } finally {
       if (outputStream != null) {
         outputStream.close();
       }
     } 
   }
 
 
 
   public static void doDownloadSqlQueryByCsv(HttpServletResponse response, OriginResultSet resultSetOp, String fileName, long fileBytesLimit) throws Exception {
     OutputStreamWrapper out = null;
     try {
       out = new OutputStreamWrapper(response.getOutputStream());
       response.reset();
       response.setContentType("text/csv;charset=UTF-8");
       try {
         response.setHeader("Content-Disposition", "attachment;filename=" + 
             URLEncoder.encode(fileName, "UTF-8"));
       } catch (UnsupportedEncodingException e) {
         log.info("不支持的编码", e);
       }
       String colNamesContent = resultSetOp.getColumns().stream().map(SqlColumnInfo::getColumnName).collect(Collectors.joining(","));
       colNamesContent = colNamesContent + "\n";
       out.write(colNamesContent.getBytes(StandardCharsets.UTF_8));
       while (resultSetOp.next()) {
         String rowContent = resultSetOp.getRowData().stream().map(e -> Optional.ofNullable(e).map(Object::toString).orElse(""))
                 .collect(Collectors.joining(","));
         rowContent = rowContent + "\n";
         out.write(rowContent.getBytes(StandardCharsets.UTF_8));
         if (out.wroteBytes >= fileBytesLimit) {
           break;
         }
       } 
     } catch (Exception e) {
       log.error("doDownloadSqlQueryByCsv error", e);
     } finally {
       if (out != null)
         out.close(); 
     } 
   }

   public static HorizontalCellStyleStrategy writeCellStyle() throws Exception {
     // 表头单元格风格
     WriteCellStyle headWriteCellStyle = new WriteCellStyle();
     WriteFont headWriteFont = new WriteFont();

     headWriteFont.setFontHeightInPoints(Short.valueOf((short)14));
     headWriteFont.setBold(Boolean.TRUE);
     headWriteCellStyle.setWriteFont(headWriteFont);

     // 表体单元格风格
     WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
     WriteFont contentWriteFont = new WriteFont();

     contentWriteFont.setFontHeightInPoints(Short.valueOf((short)14));
     contentWriteCellStyle.setWriteFont(contentWriteFont);
     contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
     contentWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
     HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
     return horizontalCellStyleStrategy;
   }
   
   private static class OutputStreamWrapper {
     ServletOutputStream delegate;
     long wroteBytes = 0L;
     private long curBuffer = 0L;
     private final int bufferSize = 16384;
     
     public OutputStreamWrapper(ServletOutputStream out) {
       this.delegate = out;
     }
     
     public void write(byte[] b) throws IOException {
       this.delegate.write(b);
       this.wroteBytes += b.length;
       this.curBuffer += b.length;
       if (this.curBuffer >= 16384L) {
         this.delegate.flush();
         this.curBuffer = 0L;
       } 
     }
     
     public void close() throws IOException {
       this.delegate.flush();
       this.delegate.close();
     }
   }
}
