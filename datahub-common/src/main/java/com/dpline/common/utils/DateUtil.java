 package com.dpline.common.utils;

 import java.sql.Timestamp;
 import java.text.ParseException;
 import java.text.SimpleDateFormat;
 import java.time.Instant;
 import java.time.LocalDateTime;
 import java.time.ZoneId;
 import java.time.ZoneOffset;
 import java.time.format.DateTimeFormatter;
 import java.util.Date;
 import java.util.regex.Pattern;

 public class DateUtil {
   private static final Pattern TIMEZONE_OFFSET_FORMAT_REG = Pattern.compile("^[+-]?\\d{1,2}:\\d{2}$");

   private static final String TIMEZONE_OFFSET_PREFIX = "GMT";

   private static ThreadLocal<DateTimeFormatter> dateTimeFormatterThreadLocal = ThreadLocal.withInitial(() -> DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));


   private static ThreadLocal<SimpleDateFormat> simpleDateFormatThreadLocal1 = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyyMMddHHmmss"));


   private static ThreadLocal<SimpleDateFormat> simpleDateFormatThreadLocal2 = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));


   private static ThreadLocal<SimpleDateFormat> simpleDateFormatThreadLocal3 = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));


   private static ThreadLocal<SimpleDateFormat> simpleDateFormatThreadLocal4 = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH_mm_ss"));


   public static String getString(LocalDateTime localDateTime) {
     return dateTimeFormatterThreadLocal.get().format(localDateTime);
   }

   public static Date getDateByYyyyMMddHHmmssThreadLocal(String time) throws ParseException {
     return simpleDateFormatThreadLocal1.get().parse(time);
   }

   public static String getString(Date time) {
     return simpleDateFormatThreadLocal2.get().format(time);
   }

   public static String getString(Timestamp time) {
     return simpleDateFormatThreadLocal3.get().format(time);
   }





   public static Long getTimeStampByZeroTimeZone(String time) {
     Instant instant = Instant.parse(time);
     return Long.valueOf(instant.toEpochMilli());
   }

   public static Date getDate(String time) {
     try {
       return simpleDateFormatThreadLocal3.get().parse(time);
     } catch (Exception e) {
       return new Date();
     }
   }

   public static String getStringByDate(Date date) {
     return simpleDateFormatThreadLocal3.get().format(date);
   }

   public static String getDateAndTimeZone(Date date) {
     String dateStr = simpleDateFormatThreadLocal4.get().format(date);
     ZoneOffset offset = ZoneOffset.systemDefault().getRules().getOffset(LocalDateTime.now());
     String timeZoneStr = offset.toString().replace(":", "_");
     return dateStr + timeZoneStr;
   }

   public static Instant getInstantByTime(String time) {
     try {
       return Instant.ofEpochMilli(simpleDateFormatThreadLocal3.get().parse(time).getTime());
     } catch (Exception e) {
       return Instant.now();
     }
   }

   public static Instant getInstantByTime(Date time) {
     try {
       return Instant.ofEpochMilli(time.getTime());
     } catch (Exception e) {
       return Instant.now();
     }
   }

   public static LocalDateTime getLocalDateTimeByDate(Date date) {
     ZoneId zoneId = ZoneId.systemDefault();
     return LocalDateTime.ofInstant(date.toInstant(), zoneId);
   }
 }