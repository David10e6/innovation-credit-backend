package com.daiwenhao.innovationcreditbackend.service;

import com.daiwenhao.innovationcreditbackend.entity.dto.*;
import java.util.List;

public interface CreditStatsService {

    StudentCreditStatsDTO getStudentCreditStats(String studentId);
    CollegeCreditStatsDTO getCollegeCreditStats(Long collegeId);
    SchoolCreditStatsDTO getSchoolCreditStats();
    void refreshStatsCache();

    List<CreditRecordDTO> getStudentCreditRecords(String studentId);

    boolean syncStudentCredit(String studentId);

    int syncAllStudentsCredit();

    List<CollegePassRateDTO> getAllCollegesPassRate();
    List<CollegePassRateDTO> getAllCollegesPassRate(String grade);

    List<CreditTypeDistributionDTO> getCollegeCreditTypeDistribution(Long collegeId);

    AdminStatsOverviewDTO getAdminStatsOverview();

    CounselorStatsOverviewDTO getCounselorStatsOverview(Long collegeId);

    ClassCreditStatsDTO getClassCreditStats(Long collegeId);

    AuditTrendDTO getAuditTrend(Long collegeId);

    List<StudentCreditListDTO> getStudentCreditList(Long collegeId, String grade, String className, String status);

    List<MajorCreditRankingDTO> getMajorCreditRanking(String grade, String major);
}
