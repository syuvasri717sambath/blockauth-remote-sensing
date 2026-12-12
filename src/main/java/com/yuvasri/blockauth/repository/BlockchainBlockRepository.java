package com.yuvasri.blockauth.repository;

import com.yuvasri.blockauth.model.BlockchainBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlockchainBlockRepository extends JpaRepository<BlockchainBlock, Long> {
    List<BlockchainBlock> findByNetworkNameOrderByBlockIndexAsc(String networkName);
    Optional<BlockchainBlock> findTopByNetworkNameOrderByBlockIndexDesc(String networkName);
    long countByNetworkName(String networkName);
}