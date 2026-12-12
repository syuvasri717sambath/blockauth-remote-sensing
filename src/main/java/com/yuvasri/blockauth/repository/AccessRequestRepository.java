package com.yuvasri.blockauth.repository;

import com.yuvasri.blockauth.model.AccessRequestRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccessRequestRepository extends JpaRepository<AccessRequestRecord, Long> {
    List<AccessRequestRecord> findByRequesterUsernameOrderByIdDesc(String requesterUsername);
    List<AccessRequestRecord> findByOwnerNameOrderByIdDesc(String ownerName);
    List<AccessRequestRecord> findAllByOrderByIdDesc();
}