package com.daiwenhao.innovationcreditbackend.controller;

import com.daiwenhao.innovationcreditbackend.entity.CollegeNotice;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CollegeNoticeService;
import com.daiwenhao.innovationcreditbackend.utils.CurrentUserUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Date;

/**
 * 院级通知控制器
 * 负责处理院级创新活动通知的HTTP请求
 */
@RestController
@RequestMapping("/college/notice/college")
public class CollegeNoticeController {

    @Resource
    private CollegeNoticeService collegeNoticeService;

    /**
     * 发布院级通知
     * @param notice 通知信息
     * @return 响应结果
     */
    @PostMapping("/publish")
    @PreAuthorize("hasRole('COLLEGE')")
    public ResponseVO publish(@RequestBody CollegeNotice notice) {
        try {
            String publisher = CurrentUserUtil.getCurrentUsername();
            String publisherName = CurrentUserUtil.getCurrentUserName();
            Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
            if (collegeId == null) {
                return ResponseVO.error("当前用户未关联学院");
            }
            if (publisher == null || publisherName == null) {
                return ResponseVO.error("当前用户信息不完整");
            }
            CollegeNotice publishedNotice = collegeNoticeService.publish(notice, publisher, publisherName, collegeId);
            return ResponseVO.success(publishedNotice);
        } catch (IllegalArgumentException e) {
            return ResponseVO.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("发布通知失败：" + e.getMessage());
        }
    }

    /**
     * 编辑院级通知
     * @param id 通知ID
     * @param notice 通知信息
     * @return 响应结果
     */
    @PutMapping("/edit/{id}")
    @PreAuthorize("hasRole('COLLEGE')")
    public ResponseVO edit(@PathVariable Long id, @RequestBody CollegeNotice notice) {
        try {
            Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
            if (collegeId == null) {
                return ResponseVO.error("当前用户未关联学院");
            }
            if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
                return ResponseVO.error("通知标题不能为空");
            }
            if (notice.getContent() == null || notice.getContent().trim().isEmpty()) {
                return ResponseVO.error("通知内容不能为空");
            }
            CollegeNotice editedNotice = collegeNoticeService.edit(id, notice, collegeId);
            return ResponseVO.success(editedNotice);
        } catch (IllegalArgumentException e) {
            return ResponseVO.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("编辑通知失败：" + e.getMessage());
        }
    }

    /**
     * 删除院级通知
     * @param id 通知ID
     * @return 响应结果
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('COLLEGE')")
    public ResponseVO delete(@PathVariable Long id) {
        try {
            Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
            if (collegeId == null) {
                return ResponseVO.error("当前用户未关联学院");
            }
            boolean result = collegeNoticeService.delete(id, collegeId);
            if (result) {
                return ResponseVO.success();
            } else {
                return ResponseVO.error("通知不存在");
            }
        } catch (Exception e) {
            return ResponseVO.error(e.getMessage());
        }
    }

    /**
     * 分页查询本院通知列表
     * @param page 页码
     * @param size 每页大小
     * @param title 标题关键字
     * @param startTime 开始发布时间
     * @param endTime 结束发布时间
     * @return 响应结果
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('COLLEGE')")
    public ResponseVO list(@RequestParam(defaultValue = "1") int page, 
                         @RequestParam(defaultValue = "10") int size, 
                         @RequestParam(required = false) String title, 
                         @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date startTime, 
                         @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") Date endTime) {
        try {
            Long collegeId = CurrentUserUtil.getCurrentUserCollegeId();
            if (collegeId == null) {
                return ResponseVO.error("当前用户未关联学院");
            }
            return ResponseVO.success(collegeNoticeService.list(page, size, collegeId, title, startTime, endTime));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseVO.error("查询通知列表失败：" + e.getMessage());
        }
    }
}