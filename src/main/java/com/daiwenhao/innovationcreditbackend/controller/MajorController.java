package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.Major;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.MajorService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping({"/major", "/admin/major"})
public class MajorController {

    @Resource
    private MajorService majorService;

    @PostMapping
    public ResponseVO save(@RequestBody Major major) {
        boolean result = majorService.save(major);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("保存失败");
        }
    }

    @PutMapping
    public ResponseVO update(@RequestBody Major major) {
        boolean result = majorService.updateById(major);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseVO delete(@PathVariable Long id) {
        boolean result = majorService.removeById(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("删除失败");
        }
    }

    /**
     * 获取专业列表：支持查询参数 collegeId
     * @param collegeId 学院ID（可选）
     * @return 专业列表
     */
    @GetMapping("/list")
    public ResponseVO list(@RequestParam(required = false) Long collegeId) {
        if (collegeId != null) {
            List<Major> majors = majorService.getByCollegeId(collegeId);
            return ResponseVO.success(majors);
        } else {
            List<Major> majors = majorService.list();
            return ResponseVO.success(majors);
        }
    }

    @GetMapping("/list/{collegeId}")
    public ResponseVO listByCollegeId(@PathVariable Long collegeId) {
        List<Major> majors = majorService.getByCollegeId(collegeId);
        return ResponseVO.success(majors);
    }

    @GetMapping("/page")
    public ResponseVO getPage(@RequestParam Integer current, @RequestParam Integer size) {
        IPage<Major> page = majorService.page(new Page<>(current, size));
        return ResponseVO.success(page);
    }

    @GetMapping("/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        Major major = majorService.getById(id);
        if (major == null) {
            return ResponseVO.error("专业不存在");
        }
        return ResponseVO.success(major);
    }
}
