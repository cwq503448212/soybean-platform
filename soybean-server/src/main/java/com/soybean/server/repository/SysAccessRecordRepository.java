package com.soybean.server.repository;

import com.soybean.server.entity.SysAccessRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface SysAccessRecordRepository extends JpaRepository<SysAccessRecord, Long> {

    boolean existsByDeviceId(String deviceId);

    @Query("select r from SysAccessRecord r where "
            + "(:deviceId is null or :deviceId = '' or r.deviceId = :deviceId) "
            + "and (:keyword is null or :keyword = '' or r.employeeName like concat('%', :keyword, '%') "
            + "or r.employeeCode like concat('%', :keyword, '%') "
            + "or r.credential like concat('%', :keyword, '%')) "
            + "and (:result is null or :result = '' or r.result = :result) "
            + "and (:direction is null or :direction = '' or r.direction = :direction) "
            + "and (:startTime is null or r.recordTime >= :startTime) "
            + "and (:endTime is null or r.recordTime <= :endTime)")
    Page<SysAccessRecord> search(@Param("deviceId") String deviceId,
                                 @Param("keyword") String keyword,
                                 @Param("result") String result,
                                 @Param("direction") String direction,
                                 @Param("startTime") LocalDateTime startTime,
                                 @Param("endTime") LocalDateTime endTime,
                                 Pageable pageable);
}
