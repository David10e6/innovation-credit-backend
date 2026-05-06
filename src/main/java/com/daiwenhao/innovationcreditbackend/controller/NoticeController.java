package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import com.daiwenhao.innovationcreditbackend.entity.SchoolNotice;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CollegeNoticeService;
import com.daiwenhao.innovationcreditbackend.service.SchoolNoticeService;
import com.daiwenhao.innovationcreditbackend.utils.CurrentUserUtil;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 通知控制器
 * 负责处理通知相关的HTTP请求，包括学生通知、辅导员通知和管理员通知
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    private SchoolNoticeService schoolNoticeService;

    @Resource
    private CollegeNoticeService collegeNoticeService;

    /**
     * 获取学生通知列表
     * @param collegeId 学院ID
     * @return 响应结果，包含通知列表
     */
    @GetMapping("/student/{collegeId}")
    public ResponseVO getStudentNotices(@PathVariable Long collegeId) {
        try {
            // 获取校级通知
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<SchoolNotice> schoolNoticePage = schoolNoticeService.list(1, 100, null, null, null);
            List<SchoolNotice> schoolNotices = schoolNoticePage.getRecords();
            
            // 获取院级通知
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<CollegeNotice> collegeNoticePage = collegeNoticeService.list(1, 100, collegeId, null, null, null);
            List<CollegeNotice> collegeNotices = collegeNoticePage.getRecords();
            
            // 构建响应数据
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("schoolNotices", schoolNotices);
            data.put("collegeNotices", collegeNotices);
            
            return ResponseVO.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 获取辅导员通知列表
     * @param collegeId 学院ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 响应结果，包含通知列表
     */
    @GetMapping("/counselor/{collegeId}")
    public ResponseVO getCounselorNotices(@PathVariable Long collegeId, 
                                         @RequestParam(defaultValue = "1") Integer pageNum, 
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 获取院级通知
            return ResponseVO.success(collegeNoticeService.list(pageNum, pageSize, collegeId, null, null, null));
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 获取管理员通知列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 响应结果，包含通知列表
     */
    @GetMapping("/admin")
    public ResponseVO getAdminNotices(@RequestParam(defaultValue = "1") Integer pageNum, 
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 获取校级通知
            return ResponseVO.success(schoolNoticeService.list(pageNum, pageSize, null, null, null));
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 发布通知
     * @param notice 通知信息
     * @return 响应结果，包含发布的通知
     */
    @PostMapping("/publish")
    public ResponseVO publishNotice(@RequestBody java.util.Map<String, Object> notice) {
        try {
            String publisher = CurrentUserUtil.getCurrentUsername();
            String publisherName = CurrentUserUtil.getCurrentUserName();
            
            // 判断通知类型
            String type = (String) notice.get("type");
            
            if ("school".equals(type)) {
                // 发布校级通知
                SchoolNotice schoolNotice = new SchoolNotice();
                schoolNotice.setTitle((String) notice.get("title"));
                schoolNotice.setContent((String) notice.get("content"));
                schoolNotice.setPublishTime(new Date());
                schoolNotice.setPublisher(publisher);
                schoolNotice.setPublisherName(publisherName);
                schoolNotice.setStatus("published"); // 已发布
                
                SchoolNotice publishedNotice = schoolNoticeService.publish(schoolNotice, publisher, publisherName);
                return ResponseVO.success(publishedNotice);
            } else if ("college".equals(type)) {
                // 发布院级通知
                Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
                if (collegeId == null) {
                    return ResponseVO.error("当前用户未关联学院");
                }
                
                CollegeNotice collegeNotice = new CollegeNotice();
                collegeNotice.setTitle((String) notice.get("title"));
                collegeNotice.setContent((String) notice.get("content"));
                collegeNotice.setPublishTime(new Date());
                collegeNotice.setPublisher(publisher);
                collegeNotice.setPublisherName(publisherName);
                collegeNotice.setCollegeId(collegeId);
                collegeNotice.setStatus("published"); // 已发布
                
                CollegeNotice publishedNotice = collegeNoticeService.publish(collegeNotice, publisher, publisherName, collegeId);
                return ResponseVO.success(publishedNotice);
            } else {
                return ResponseVO.error("通知类型错误，只能是school或college");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 编辑通知
     * @param notice 通知信息
     * @return 响应结果
     */
    @PutMapping("/update")
    public ResponseVO updateNotice(@RequestBody java.util.Map<String, Object> notice) {
        try {
            // 判断通知类型
            String type = (String) notice.get("type");
            Long id = Long.parseLong(notice.get("id").toString());
            
            if ("school".equals(type)) {
                // 编辑校级通知
                SchoolNotice schoolNotice = schoolNoticeService.getById(id);
                if (schoolNotice == null) {
                    return ResponseVO.error("通知不存在");
                }
                schoolNotice.setTitle((String) notice.get("title"));
                schoolNotice.setContent((String) notice.get("content"));
                SchoolNotice result = schoolNoticeService.edit(id, schoolNotice);
                return ResponseVO.success(result != null);
            } else if ("college".equals(type)) {
                // 编辑院级通知
                Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
                if (collegeId == null) {
                    return ResponseVO.error("当前用户未关联学院");
                }
                CollegeNotice collegeNotice = collegeNoticeService.getById(id, collegeId);
                if (collegeNotice == null) {
                    return ResponseVO.error("通知不存在");
                }
                collegeNotice.setTitle((String) notice.get("title"));
                collegeNotice.setContent((String) notice.get("content"));
                CollegeNotice result = collegeNoticeService.edit(id, collegeNotice, collegeId);
                return ResponseVO.success(result != null);
            } else {
                return ResponseVO.error("通知类型错误，只能是school或college");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }
    
    /**
     * 删除通知
     * @param id 通知ID
     * @param type 通知类型
     * @return 响应结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseVO deleteNotice(@PathVariable Long id, @RequestParam String type) {
        try {
            if ("school".equals(type)) {
                // 删除校级通知
                boolean result = schoolNoticeService.delete(id);
                return ResponseVO.success(result);
            } else if ("college".equals(type)) {
                // 删除院级通知
                Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
                if (collegeId == null) {
                    return ResponseVO.error("当前用户未关联学院");
                }
                boolean result = collegeNoticeService.delete(id, collegeId);
                return ResponseVO.success(result);
            } else {
                return ResponseVO.error("通知类型错误，只能是school或college");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }
}
