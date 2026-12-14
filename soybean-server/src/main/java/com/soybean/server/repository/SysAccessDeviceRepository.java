package com.soybean.server.repository;

import com.soybean.server.entity.SysAccessDevice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SysAccessDeviceRepository extends JpaRepository<SysAccessDevice, Long> {

    Optional<SysAccessDevice> findByDeviceId(String deviceId);

    boolean existsByDeviceId(String deviceId);

    List<SysAccessDevice> findAllByOrderByIdAsc();

    @Query("select d from SysAccessDevice d where "
            + "(:keyword is null or :keyword = '' or d.name like concat('%', :keyword, '%') "
            + "or d.deviceId like concat('%', :keyword, '%') "
            + "or d.location like concat('%', :keyword, '%')) "
            + "and (:status is null or :status = '' or d.status = :status)")
    Page<SysAccessDevice> search(@Param("keyword") String keyword, @Param("status") String status, Pageable pageable);
}
