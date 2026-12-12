package com.yuvasri.blockauth.repository;

import com.yuvasri.blockauth.model.RemoteFileRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RemoteFileRepository extends JpaRepository<RemoteFileRecord, Long> {
    List<RemoteFileRecord> findByOwnerNameOrderByIdDesc(String ownerName);
    List<RemoteFileRecord> findByOwnerNameAndNetworkNameOrderByIdDesc(String ownerName, String networkName);
    List<RemoteFileRecord> findByNetworkNameOrderByIdDesc(String networkName);
    List<RemoteFileRecord> findAllByOrderByIdDesc();
}