package com.daiwenhao.innovationcreditbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.daiwenhao.innovationcreditbackend.entity.College;
import com.daiwenhao.innovationcreditbackend.entity.vo.ResponseVO;
import com.daiwenhao.innovationcreditbackend.service.CollegeService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping({"/college", "/admin/college"})
public class CollegeController {

    @Resource
    private CollegeService collegeService;

    @PostMapping
    public ResponseVO save(@RequestBody College college) {
        boolean result = collegeService.save(college);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("保存失败");
        }
    }

    @PutMapping
    public ResponseVO update(@RequestBody College college) {
        boolean result = collegeService.updateById(college);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseVO delete(@PathVariable Long id) {
        boolean result = collegeService.removeById(id);
        if (result) {
            return ResponseVO.success();
        } else {
            return ResponseVO.error("删除失败");
        }
    }

    @GetMapping("/list")
    public ResponseVO list() {
        List<College> colleges = collegeService.list();
        return ResponseVO.success(colleges);
    }

    @GetMapping("/page")
    public ResponseVO getPage(@RequestParam Integer current, @RequestParam Integer size) {
        IPage<College> page = collegeService.page(new Page<>(current, size));
        return ResponseVO.success(page);
    }

    @GetMapping("/{id}")
    public ResponseVO getById(@PathVariable Long id) {
        College college = collegeService.getById(id);
        if (college == null) {
            return ResponseVO.error("学院不存在");
        }
        return ResponseVO.success(college);
    }
}
