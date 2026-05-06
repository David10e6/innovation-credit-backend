package com.daiwenhao.innovationcreditbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 活动实体类
 * 对应数据库中的activity表，用于存储创新活动的信息
 */
@TableName("activity")
public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 活动ID，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 活动名称
     */
    @TableField("name")
    private String activityName;
    
    /**
     * 活动类型，如科技创新、社会实践等
     */
    @TableField("type")
    private String activityType;
    
    /**
     * 级别，如校级、省级、国家级等
     */
    private String level;
    
    /**
     * 主办方，活动的组织单位
     */
    private String organizer;
    
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.daiwenhao.innovationcreditbackend.utils.FlexibleDateDeserializer.class)
    @TableField("start_time")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.daiwenhao.innovationcreditbackend.utils.FlexibleDateDeserializer.class)
    @TableField("end_time")
    private Date endTime;
    
    /**
     * 所属学院ID，关联到college表的主键
     */
    @TableField("college_id")
    private Long collegeId;
    
    /**
     * 发布状态：0-草稿，1-已发布
     */
    @TableField("publish_status")
    private Integer publishStatus;
    
    /**
     * 报名状态：0-未开始，1-进行中，2-已结束
     */
    @TableField("entry_status")
    private Integer entryStatus;
    
    /**
     * 活动详情
     */
    private String details;
    
    /**
     * 报名方式
     */
    @TableField("application_method")
    private String applicationMethod;
    
    /**
     * 参与要求
     */
    @TableField("participation_requirements")
    private String participationRequirements;
    
    /**
     * 报名截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.daiwenhao.innovationcreditbackend.utils.FlexibleDateDeserializer.class)
    @TableField("application_deadline")
    private Date applicationDeadline;
    
    /**
     * 创建时间
     */
    @TableField("created_at")
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @TableField("updated_at")
    private Date updatedAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Long getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Long collegeId) {
        this.collegeId = collegeId;
    }

    public Integer getPublishStatus() {
        return publishStatus;
    }

    public void setPublishStatus(Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    public Integer getEntryStatus() {
        return entryStatus;
    }

    public void setEntryStatus(Integer entryStatus) {
        this.entryStatus = entryStatus;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getApplicationMethod() {
        return applicationMethod;
    }

    public void setApplicationMethod(String applicationMethod) {
        this.applicationMethod = applicationMethod;
    }

    public String getParticipationRequirements() {
        return participationRequirements;
    }

    public void setParticipationRequirements(String participationRequirements) {
        this.participationRequirements = participationRequirements;
    }

    public Date getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(Date applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 额外方法
    public String getName() {
        return activityName;
    }

    public void setName(String name) {
        this.activityName = name;
    }

    public String getType() {
        return activityType;
    }

    public void setType(String type) {
        this.activityType = type;
    }
}
