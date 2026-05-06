package com.daiwenhao.innovationcreditbackend.utils;

import com.daiwenhao.innovationcreditbackend.entity.Activity;
import com.daiwenhao.innovationcreditbackend.entity.ActivityParticipant;
import com.daiwenhao.innovationcreditbackend.entity.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类，用于解析Excel文件
 */
public class ExcelUtils {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    public static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return DATE_FORMAT.format(cell.getDateCellValue());
                } else {
                    long longValue = (long) cell.getNumericCellValue();
                    if (longValue == cell.getNumericCellValue()) {
                        return String.valueOf(longValue);
                    } else {
                        return String.valueOf(cell.getNumericCellValue());
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            case BLANK:
            case _NONE:
            case ERROR:
            default:
                return null;
        }
    }

    public static Long getCellLongValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return (long) cell.getNumericCellValue();
            case STRING:
                try {
                    return Long.parseLong(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return null;
                }
            case BOOLEAN:
                return cell.getBooleanCellValue() ? 1L : 0L;
            case FORMULA:
                try {
                    return (long) cell.getNumericCellValue();
                } catch (Exception e) {
                    try {
                        return Long.parseLong(cell.getStringCellValue().trim());
                    } catch (Exception e2) {
                        return null;
                    }
                }
            case BLANK:
            case _NONE:
            case ERROR:
            default:
                return null;
        }
    }

    public static Double getCellDoubleValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return null;
                }
            case BOOLEAN:
                return cell.getBooleanCellValue() ? 1.0 : 0.0;
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (Exception e) {
                    try {
                        return Double.parseDouble(cell.getStringCellValue().trim());
                    } catch (Exception e2) {
                        return null;
                    }
                }
            case BLANK:
            case _NONE:
            case ERROR:
            default:
                return null;
        }
    }

    /**
     * 解析活动Excel文件
     * @param inputStream Excel文件输入流
     * @return 活动列表
     * @throws IOException IO异常
     * @throws ParseException 日期解析异常
     */
    public static List<Activity> parseActivityExcel(InputStream inputStream) throws IOException, ParseException {
        List<Activity> activities = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 从第二行开始读取（第一行为标题）
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Activity activity = new Activity();
            
            // 活动名称
            activity.setName(getCellStringValue(row.getCell(0)));
            
            // 活动类型
            activity.setType(getCellStringValue(row.getCell(1)));
            
            // 级别
            activity.setLevel(getCellStringValue(row.getCell(2)));
            
            // 主办方
            activity.setOrganizer(getCellStringValue(row.getCell(3)));
            
            // 开始时间
            if (row.getCell(4) != null) {
                if (row.getCell(4).getCellType() == CellType.NUMERIC) {
                    activity.setStartTime(row.getCell(4).getDateCellValue());
                } else if (row.getCell(4).getCellType() == CellType.STRING) {
                    try {
                        activity.setStartTime(DATE_FORMAT.parse(getCellStringValue(row.getCell(4))));
                    } catch (ParseException e) {
                        // 日期解析失败，忽略
                    }
                }
            }
            
            // 结束时间
            if (row.getCell(5) != null) {
                if (row.getCell(5).getCellType() == CellType.NUMERIC) {
                    activity.setEndTime(row.getCell(5).getDateCellValue());
                } else if (row.getCell(5).getCellType() == CellType.STRING) {
                    try {
                        activity.setEndTime(DATE_FORMAT.parse(getCellStringValue(row.getCell(5))));
                    } catch (ParseException e) {
                        // 日期解析失败，忽略
                    }
                }
            }
            
            // 所属学院ID
            activity.setCollegeId(getCellLongValue(row.getCell(6)));
            
            // 活动详情
            activity.setDetails(getCellStringValue(row.getCell(7)));
            
            // 报名方式
            activity.setApplicationMethod(getCellStringValue(row.getCell(8)));
            
            // 参与要求
            activity.setParticipationRequirements(getCellStringValue(row.getCell(9)));
            
            // 报名截止时间
            if (row.getCell(10) != null) {
                if (row.getCell(10).getCellType() == CellType.NUMERIC) {
                    activity.setApplicationDeadline(row.getCell(10).getDateCellValue());
                } else if (row.getCell(10).getCellType() == CellType.STRING) {
                    try {
                        activity.setApplicationDeadline(DATE_FORMAT.parse(getCellStringValue(row.getCell(10))));
                    } catch (ParseException e) {
                        // 日期解析失败，忽略
                    }
                }
            }
            
            // 设置默认状态
            activity.setPublishStatus(0); // 未发布
            activity.setEntryStatus(0); // 待录入
            
            activities.add(activity);
        }
        
        workbook.close();
        return activities;
    }

    /**
     * 解析活动参与者Excel文件
     * @param inputStream Excel文件输入流
     * @param activityId 活动ID
     * @return 活动参与者列表
     * @throws IOException IO异常
     */
    public static List<ActivityParticipant> parseActivityParticipantExcel(InputStream inputStream, Long activityId) throws IOException {
        List<ActivityParticipant> participants = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 从第二行开始读取（第一行为标题）
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            ActivityParticipant participant = new ActivityParticipant();
            participant.setActivityId(activityId);
            
            // 学生学号
            participant.setStudentId(getCellStringValue(row.getCell(0)));
            
            // 学生姓名
            participant.setStudentName(getCellStringValue(row.getCell(1)));
            
            // 获奖名次
            participant.setRankName(getCellStringValue(row.getCell(2)));
            
            // 所属班级
            participant.setClassName(getCellStringValue(row.getCell(3)));
            
            // 所属学院ID
            participant.setCollegeId(getCellLongValue(row.getCell(4)));
            
            participants.add(participant);
        }
        
        workbook.close();
        return participants;
    }

    /**
     * 解析学生Excel文件
     * @param inputStream Excel文件输入流
     * @return 学生列表
     * @throws IOException IO异常
     */
    public static List<Student> parseStudentExcel(InputStream inputStream) throws IOException {
        List<Student> students = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 从第二行开始读取（第一行为标题）
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Student student = new Student();
            
            // Excel实际列结构（7列，索引0-6）:
            // 列0: student_id (学号)
            // 列1: name (姓名)
            // 列2: major (专业)
            // 列3: class_name (班级)
            // 列4: class_id (班级ID，可选)
            // 列5: college_id (学院ID)
            // 列6: grade (年级，可选)
            
            // 列0: 学号
            Cell cell0 = row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            student.setStudentId(getCellStringValueStrict(cell0));
            
            // 列1: 姓名
            Cell cell1 = row.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            student.setName(getCellStringValueStrict(cell1));
            
            // 列2: 专业
            Cell cell2 = row.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            student.setMajor(getCellStringValueStrict(cell2));
            
            // 列3: 班级
            Cell cell3 = row.getCell(3, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            student.setClassName(getCellStringValueStrict(cell3));
            
            // 列4: class_id（可选，跳过，代码会自动从className提取）
            // 不设置到student对象中
            
            // 列5: 学院ID
            Cell cell5 = row.getCell(5, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            student.setCollegeId(getCellLongValueStrict(cell5));
            
            // 列6: 年级（可选）
            Cell cell6 = row.getCell(6, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            Long gradeLong = getCellLongValueStrict(cell6);
            if (gradeLong != null) {
                student.setGrade(gradeLong.intValue());
            }
            
            // status和total_credit不读取，使用默认值
            // status默认"1"，total_credit默认0.0（在saveStudentWithUser中处理）
            
            students.add(student);
        }
        
        workbook.close();
        return students;
    }

    /**
     * 严格读取单元格为字符串 - 确保不读取其他列的数据
     */
    private static String getCellStringValueStrict(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            switch (cell.getCellType()) {
                case STRING:
                    String strVal = cell.getStringCellValue();
                    return strVal != null ? strVal.trim() : null;
                case NUMERIC:
                    if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                        return null;
                    } else {
                        double num = cell.getNumericCellValue();
                        long longVal = (long) num;
                        if (longVal == num) {
                            return String.valueOf(longVal);
                        } else {
                            return String.valueOf(num);
                        }
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        double num = cell.getNumericCellValue();
                        long longVal = (long) num;
                        if (longVal == num) {
                            return String.valueOf(longVal);
                        } else {
                            return String.valueOf(num);
                        }
                    } catch (Exception e) {
                        try {
                            String formulaStrVal = cell.getStringCellValue();
                            return formulaStrVal != null ? formulaStrVal.trim() : null;
                        } catch (Exception e2) {
                            return null;
                        }
                    }
                case BLANK:
                case _NONE:
                case ERROR:
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 严格读取单元格为Long - 确保不读取其他列的数据
     */
    private static Long getCellLongValueStrict(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return (long) cell.getNumericCellValue();
                case STRING:
                    String str = cell.getStringCellValue();
                    if (str == null || str.trim().isEmpty()) {
                        return null;
                    }
                    try {
                        return Long.parseLong(str.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                case BOOLEAN:
                    return cell.getBooleanCellValue() ? 1L : 0L;
                case FORMULA:
                    try {
                        return (long) cell.getNumericCellValue();
                    } catch (Exception e) {
                        try {
                            String formulaStr = cell.getStringCellValue();
                            if (formulaStr != null && !formulaStr.trim().isEmpty()) {
                                return Long.parseLong(formulaStr.trim());
                            }
                        } catch (Exception e2) {
                            // 继续
                        }
                        return null;
                    }
                case BLANK:
                case _NONE:
                case ERROR:
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 严格读取单元格为Double - 确保不读取其他列的数据
     */
    private static Double getCellDoubleValueStrict(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    String str = cell.getStringCellValue();
                    if (str == null || str.trim().isEmpty()) {
                        return null;
                    }
                    try {
                        return Double.parseDouble(str.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                case BOOLEAN:
                    return cell.getBooleanCellValue() ? 1.0 : 0.0;
                case FORMULA:
                    try {
                        return cell.getNumericCellValue();
                    } catch (Exception e) {
                        try {
                            String formulaStr = cell.getStringCellValue();
                            if (formulaStr != null && !formulaStr.trim().isEmpty()) {
                                return Double.parseDouble(formulaStr.trim());
                            }
                        } catch (Exception e2) {
                            // 继续
                        }
                        return null;
                    }
                case BLANK:
                case _NONE:
                case ERROR:
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 解析学校内部活动参与者Excel文件（批量导入）
     * @param inputStream Excel文件输入流
     * @return 活动参与者映射，键为活动ID，值为参与者列表
     * @throws IOException IO异常
     */
    public static Map<Long, List<ActivityParticipant>> parseInternalActivityParticipantsExcel(InputStream inputStream) throws IOException {
        Map<Long, List<ActivityParticipant>> activityParticipantsMap = new HashMap<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // 从第二行开始读取（第一行为标题）
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            // 活动ID
            Long activityId = getCellLongValue(row.getCell(0));
            
            if (activityId == null) continue;

            ActivityParticipant participant = new ActivityParticipant();
            participant.setActivityId(activityId);
            
            // 学生学号
            participant.setStudentId(getCellStringValue(row.getCell(1)));
            
            // 学生姓名
            participant.setStudentName(getCellStringValue(row.getCell(2)));
            
            // 获奖名次
            participant.setRankName(getCellStringValue(row.getCell(3)));
            
            // 所属班级
            participant.setClassName(getCellStringValue(row.getCell(4)));
            
            // 所属学院ID
            participant.setCollegeId(getCellLongValue(row.getCell(5)));
            
            // 将参与者添加到对应的活动列表中
            activityParticipantsMap.computeIfAbsent(activityId, k -> new ArrayList<>()).add(participant);
        }
        
        workbook.close();
        return activityParticipantsMap;
    }
}