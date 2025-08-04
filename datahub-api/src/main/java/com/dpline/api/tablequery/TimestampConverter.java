 package com.dpline.api.tablequery;

 import com.alibaba.excel.converters.Converter;
 import com.alibaba.excel.enums.CellDataTypeEnum;
 import com.alibaba.excel.metadata.GlobalConfiguration;
 import com.alibaba.excel.metadata.data.WriteCellData;
 import com.alibaba.excel.metadata.property.ExcelContentProperty;
 import com.dpline.common.utils.DateUtil;

 import java.sql.Timestamp;
 
 public class TimestampConverter implements Converter<Timestamp>
 {
   public Class<Timestamp> supportJavaTypeKey() {
     return Timestamp.class;
   }
 
   public CellDataTypeEnum supportExcelTypeKey() {
     return CellDataTypeEnum.STRING;
   }
 
   public WriteCellData<String> convertToExcelData(Timestamp timestamp, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
     return new WriteCellData(DateUtil.getString(timestamp));
   }
 }