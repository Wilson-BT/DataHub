 package com.dpline.api.tablequery;

 import com.alibaba.excel.converters.Converter;
 import com.alibaba.excel.enums.CellDataTypeEnum;
 import com.alibaba.excel.metadata.GlobalConfiguration;
 import com.alibaba.excel.metadata.data.WriteCellData;
 import com.alibaba.excel.metadata.property.ExcelContentProperty;
 import com.dpline.common.utils.DateUtil;

 import java.sql.Date;

 public class DateConverter
   implements Converter<Date>
 {
   public Class<Date> supportJavaTypeKey() {
     return Date.class;
   }


   public CellDataTypeEnum supportExcelTypeKey() {
     return CellDataTypeEnum.STRING;
   }



   public WriteCellData<String> convertToExcelData(Date date, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
     return new WriteCellData(DateUtil.getString(date));
   }
 }